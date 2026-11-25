package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.ReviewRequest;
import com.example.kursinisapi.dto.ReviewResponse;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.Review;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.CompanyRepository;
import com.example.kursinisapi.repository.ReservationRepository;
import com.example.kursinisapi.repository.ReviewRepository;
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
@RequestMapping(path = "/reviews")
public class ReviewController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private ReviewRepository reviewRepo;
    @Autowired
    private ReservationRepository reservationRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private CompanyRepository companyRepo;

    @GetMapping(value = "/me")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<ReviewResponse>> getMyReviews(HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        return ResponseEntity.ok(ReviewResponse.from(reviewRepo.findByAuthorWithDetails(user)));
    }

    @GetMapping(value = "/company/{companyId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<ReviewResponse>> getReviewsByCompany(@PathVariable int companyId, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        Optional<Company> company = companyRepo.findById(companyId);
        if (company.isEmpty()) return Res.notFound();

        return ResponseEntity.ok(ReviewResponse.from(reviewRepo.findByCompanyWithDetails(company.get())));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<ReviewResponse> getReviewById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return reviewRepo.findById(id)
                .map(review -> ResponseEntity.ok(ReviewResponse.from(review)))
                .orElseGet(Res::notFound);
    }

    @PostMapping(value = {"", "/"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> createReview(@RequestBody ReviewRequest request, HttpServletRequest httpRequest) {
        User author = currentUser.from(httpRequest);
        if (author == null) return Res.unauthorized();
        if (request.getReservationId() == null) return Res.badRequest("Reservation id is required.");
        if ((request.getReviewedUserId() == null) == (request.getReviewedCompanyId() == null)) {
            return Res.badRequest("A review must target either a user or a company, but not both.");
        }

        Optional<Reservation> foundReservation = reservationRepo.findByIdWithDetails(request.getReservationId());
        if (foundReservation.isEmpty()) return Res.notFound();

        Reservation reservation = foundReservation.get();
        boolean authorIsCustomer = reservation.getCustomer() != null
                && reservation.getCustomer().getId() == author.getId();
        boolean authorIsCaretaker = reservation.getCaretaker() != null
                && reservation.getCaretaker().getId() == author.getId();

        if (!authorIsCustomer && !authorIsCaretaker) {
            return Res.forbidden("Only reservation participants can review it.");
        }

        User reviewedUser = null;
        Company reviewedCompany = null;

        if (request.getReviewedUserId() != null) {
            Optional<User> foundUser = userRepo.findById(request.getReviewedUserId());
            if (foundUser.isEmpty()) return Res.notFound();

            reviewedUser = foundUser.get();
            User counterpart = authorIsCustomer ? reservation.getCaretaker() : reservation.getCustomer();

            if (counterpart == null || counterpart.getId() != reviewedUser.getId()) {
                return Res.badRequest("The reviewed user is not the other participant of this reservation.");
            }
        } else {
            Optional<Company> foundCompany = companyRepo.findById(request.getReviewedCompanyId());
            if (foundCompany.isEmpty()) return Res.notFound();

            reviewedCompany = foundCompany.get();
            Company serviceCompany = companyOf(reservation);

            if (serviceCompany == null || serviceCompany.getId() != reviewedCompany.getId()) {
                return Res.badRequest("The reviewed company does not provide the booked service.");
            }
        }

        Review review;

        try {
            review = new Review(
                    request.getRating(),
                    request.getComment(),
                    true,
                    author,
                    reservation,
                    reviewedUser,
                    reviewedCompany
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponse.from(reviewRepo.save(review)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> updateReview(@PathVariable int id, @RequestBody ReviewRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        Optional<Review> found = reviewRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Review review = found.get();
        if (review.getAuthor() == null || review.getAuthor().getId() != user.getId()) {
            return Res.forbidden();
        }

        try {
            review.updateReview(request.getRating(), request.getComment());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ReviewResponse.from(reviewRepo.save(review)));
    }

    private static Company companyOf(Reservation reservation) {
        if (reservation.getServiceTimeSlot() == null || reservation.getServiceTimeSlot().getService() == null) {
            return null;
        }

        return reservation.getServiceTimeSlot().getService().getCompany();
    }
}
