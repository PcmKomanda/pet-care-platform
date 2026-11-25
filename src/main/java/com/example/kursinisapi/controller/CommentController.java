package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.CommentRequest;
import com.example.kursinisapi.dto.CommentResponse;
import com.example.kursinisapi.model.Comment;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.CommentRepository;
import com.example.kursinisapi.repository.CompanyRepository;
import com.example.kursinisapi.repository.UserRepository;
import com.example.kursinisapi.util.CurrentUser;
import com.example.kursinisapi.util.Res;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping(path = "/comments")
public class CommentController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private CommentRepository commentRepo;
    @Autowired
    private CompanyRepository companyRepo;
    @Autowired
    private UserRepository userRepo;

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<CommentResponse> getCommentById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return commentRepo.findByIdWithReplies(id)
                .map(comment -> ResponseEntity.ok(CommentResponse.from(comment)))
                .orElseGet(Res::notFound);
    }

    @GetMapping(value = "/company/{companyId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<CommentResponse>> getCommentsByCompany(@PathVariable int companyId, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        Optional<Company> company = companyRepo.findById(companyId);
        if (company.isEmpty()) return Res.notFound();

        return ResponseEntity.ok(CommentResponse.from(commentRepo.findByCompanyWithDetails(company.get())));
    }

    @GetMapping(value = "/profile/{userId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<CommentResponse>> getCommentsByProfile(@PathVariable int userId, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        Optional<User> profileOwner = userRepo.findById(userId);
        if (profileOwner.isEmpty()) return Res.notFound();

        return ResponseEntity.ok(CommentResponse.from(commentRepo.findByProfileOwnerWithDetails(profileOwner.get())));
    }

    @PostMapping(value = {"", "/"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> createComment(@RequestBody CommentRequest request, HttpServletRequest httpRequest) {
        User author = currentUser.from(httpRequest);
        if (author == null) return Res.unauthorized();
        if ((request.getCompanyId() == null) == (request.getProfileOwnerId() == null)) {
            return Res.badRequest("A comment must target either a user profile or a company profile, but not both.");
        }

        Company company = null;
        User profileOwner = null;

        if (request.getCompanyId() != null) {
            Optional<Company> foundCompany = companyRepo.findById(request.getCompanyId());
            if (foundCompany.isEmpty()) return Res.notFound();
            company = foundCompany.get();
        } else {
            Optional<User> foundOwner = userRepo.findById(request.getProfileOwnerId());
            if (foundOwner.isEmpty()) return Res.notFound();
            profileOwner = foundOwner.get();
        }

        Comment parentComment = null;

        if (request.getParentCommentId() != null) {
            Optional<Comment> foundParent = commentRepo.findById(request.getParentCommentId());
            if (foundParent.isEmpty()) return Res.notFound();

            parentComment = foundParent.get();

            if (Boolean.TRUE.equals(parentComment.getIsDeleted())) {
                return Res.conflict("A deleted comment cannot be replied to.");
            }
            if (!hasSameTarget(parentComment, company, profileOwner)) {
                return Res.badRequest("A reply must target the same profile as its parent comment.");
            }
        }

        Comment comment;

        try {
            comment = new Comment(request.getContent(), author, parentComment, company, profileOwner);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(CommentResponse.from(commentRepo.save(comment)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> updateComment(@PathVariable int id, @RequestBody CommentRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        Optional<Comment> found = commentRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Comment comment = found.get();
        if (!isAuthor(user, comment)) return Res.forbidden();
        if (Boolean.TRUE.equals(comment.getIsDeleted())) return Res.conflict("A deleted comment cannot be edited.");

        try {
            comment.editContent(request.getContent());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(CommentResponse.from(commentRepo.save(comment)));
    }

    @DeleteMapping(value = "/{id}")
    @Transactional
    public @ResponseBody ResponseEntity<Object> deleteComment(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Comment> found = commentRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Comment comment = found.get();
        if (!isAuthor(user, comment)) return Res.forbidden();
        if (Boolean.TRUE.equals(comment.getIsDeleted())) return Res.noContent();

        comment.delete();

        return Res.noContent();
    }

    private static boolean isAuthor(User user, Comment comment) {
        return comment.getAuthor() != null && comment.getAuthor().getId() == user.getId();
    }

    private static boolean hasSameTarget(Comment parentComment, Company company, User profileOwner) {
        boolean sameCompany = company != null
                && parentComment.getCompany() != null
                && parentComment.getCompany().getId() == company.getId();
        boolean sameProfile = profileOwner != null
                && parentComment.getProfileOwner() != null
                && parentComment.getProfileOwner().getId() == profileOwner.getId();

        return sameCompany || sameProfile;
    }
}
