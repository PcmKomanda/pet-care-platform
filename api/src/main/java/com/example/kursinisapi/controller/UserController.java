package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.PasswordChangeRequest;
import com.example.kursinisapi.dto.PetResponse;
import com.example.kursinisapi.dto.UserRequest;
import com.example.kursinisapi.dto.UserResponse;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.PetRepository;
import com.example.kursinisapi.repository.UserRepository;
import com.example.kursinisapi.util.CurrentUser;
import com.example.kursinisapi.util.PasswordHasher;
import com.example.kursinisapi.util.Res;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.print.attribute.standard.Media;
import java.util.List;

@Controller
@RequestMapping(path = "/users")
public class UserController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private PetRepository petRepo;

    @GetMapping(value = "/me")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<UserResponse> getCurrentUser(HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping(value = "/me/pets")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<PetResponse>> getCurrentUserPets(HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        return ResponseEntity.ok(PetResponse.from(petRepo.findByOwner(user)));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<UserResponse> getUserById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return userRepo.findById(id)
                .map(user -> ResponseEntity.ok(UserResponse.from(user)))
                .orElseGet(Res::notFound);
    }

    @PutMapping(value = "/me", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> updateCurrentUser(@RequestBody UserRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        try {
            user.updateProfile(request.getFullName(), request.getEmail());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(UserResponse.from(userRepo.save(user)));
    }

    @PutMapping(value = "/me/password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> changeCurrentUserPassword(@RequestBody PasswordChangeRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        boolean passwordMatches = PasswordHasher.verify(request.getCurrentPassword(), user.getPasswordHash());
        if (!passwordMatches) return Res.badRequest("Current password is incorrect.");

        try {
            user.changePassword(PasswordHasher.hash(request.getNewPassword()));
        } catch (IllegalArgumentException e) {
            return Res.badRequest(e.getMessage());
        }

        return Res.noContent();
    }

    @DeleteMapping(value="/me")
    @Transactional
    public @ResponseBody ResponseEntity<Object> deleteUser(HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if(user==null) return Res.unauthorized();

        try {
            userRepo.delete(user);
        } catch (IllegalArgumentException e) {
            return Res.badRequest(e.getMessage());
        }

        return Res.noContent();
    }
}
