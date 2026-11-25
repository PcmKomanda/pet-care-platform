package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.ReservationRequest;
import com.example.kursinisapi.dto.ReservationResponse;
import com.example.kursinisapi.dto.StatusReasonRequest;
import com.example.kursinisapi.enums.ReservationStatus;
import com.example.kursinisapi.enums.UserRole;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.model.Pet;
import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.ServiceTimeSlot;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.PetRepository;
import com.example.kursinisapi.repository.ReservationRepository;
import com.example.kursinisapi.repository.ServiceTimeSlotRepository;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping(path = "/reservations")
public class ReservationController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private ReservationRepository reservationRepo;
    @Autowired
    private PetRepository petRepo;
    @Autowired
    private ServiceTimeSlotRepository timeSlotRepo;
    @Autowired
    private UserRepository userRepo;

    @GetMapping(value = "/me")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<ReservationResponse>> getMyReservations(HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.findByCustomerWithDetails(user)));
    }

    @GetMapping(value = "/assigned")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<ReservationResponse>> getAssignedReservations(HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.findByCaretakerWithDetails(user)));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<ReservationResponse> getReservationById(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(id);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isCustomer(user, reservation) && !isAssignedCaretaker(user, reservation)) {
            return Res.forbidden();
        }

        return ResponseEntity.ok(ReservationResponse.from(reservation));
    }

    @PostMapping(value = {"", "/"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> createReservation(@RequestBody ReservationRequest request, HttpServletRequest httpRequest) {
        User customer = currentUser.from(httpRequest);
        if (customer == null) return Res.unauthorized();
        if (customer.getRole() != UserRole.PET_OWNER) {
            return Res.forbidden("Only PET_OWNER accounts can create reservations.");
        }
        if (request.getPetId() == null) return Res.badRequest("Pet id is required.");
        if (request.getServiceTimeSlotId() == null) return Res.badRequest("Time slot id is required.");

        Optional<Pet> foundPet = petRepo.findById(request.getPetId());
        if (foundPet.isEmpty()) return Res.notFound();

        Pet pet = foundPet.get();
        if (pet.getOwner() == null || pet.getOwner().getId() != customer.getId()) {
            return Res.forbidden("You can only book services for your own pets.");
        }

        Optional<ServiceTimeSlot> foundTimeSlot = timeSlotRepo.findById(request.getServiceTimeSlotId());
        if (foundTimeSlot.isEmpty()) return Res.notFound();

        ServiceTimeSlot timeSlot = foundTimeSlot.get();
        Company company = timeSlot.getService() == null ? null : timeSlot.getService().getCompany();

        if (timeSlot.getService() != null && !timeSlot.isAvailable()) {
            return Res.conflict("Selected time slot is not bookable.");
        }

        User caretaker = null;

        if (request.getCaretakerId() != null) {
            Optional<User> foundCaretaker = userRepo.findByIdWithEmployerCompany(request.getCaretakerId());
            if (foundCaretaker.isEmpty()) return Res.notFound();

            caretaker = foundCaretaker.get();
            if (caretaker.getRole() != UserRole.CARETAKER) {
                return Res.badRequest("Assigned user must have the CARETAKER role.");
            }
            if (company == null || caretaker.getEmployerCompany() == null
                    || caretaker.getEmployerCompany().getId() != company.getId()) {
                return Res.badRequest("Caretaker is not employed by the company that offers this service.");
            }
        }

        if (request.getStatus() != null && request.getStatus() != ReservationStatus.PENDING) {
            return Res.badRequest("A new reservation must start in PENDING status.");
        }

        BigDecimal bookedPrice = request.getBookedPrice() != null ? request.getBookedPrice() : timeSlot.getPrice();

        Reservation reservation;

        try {
            reservation = new Reservation(
                    bookedPrice,
                    ReservationStatus.PENDING,
                    pet,
                    timeSlot,
                    customer,
                    caretaker
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(ReservationResponse.from(reservationRepo.save(reservation)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> updateReservation(@PathVariable int id, @RequestBody ReservationRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(id);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isCustomer(user, reservation)) return Res.forbidden();

        try {
            if (request.getPetId() != null) {
                Optional<Pet> pet = petRepo.findById(request.getPetId());
                if (pet.isEmpty()) return Res.notFound();
                if (pet.get().getOwner() == null
                        || pet.get().getOwner().getId() != reservation.getCustomer().getId()) {
                    return Res.forbidden("The pet does not belong to the customer of this reservation.");
                }
                reservation.setPet(pet.get());
            }

            if (request.getServiceTimeSlotId() != null) {
                Optional<ServiceTimeSlot> timeSlot = timeSlotRepo.findById(request.getServiceTimeSlotId());
                if (timeSlot.isEmpty()) return Res.notFound();
                reservation.setServiceTimeSlot(timeSlot.get());
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.save(reservation)));
    }

    @PutMapping(value = "/{id}/confirm", produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> confirmReservation(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(id);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isAssignedCaretaker(user, reservation)) return Res.forbidden();

        try {
            reservation.confirm();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.save(reservation)));
    }

    @PutMapping(value = "/{id}/reject", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> rejectReservation(@PathVariable int id, @RequestBody(required = false) StatusReasonRequest body, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(id);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isAssignedCaretaker(user, reservation)) return Res.forbidden();

        try {
            reservation.reject(body == null ? null : body.getReason());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.save(reservation)));
    }

    @PutMapping(value = "/{id}/cancel", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> cancelReservation(@PathVariable int id, @RequestBody(required = false) StatusReasonRequest body, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(id);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isCustomer(user, reservation) && !isAssignedCaretaker(user, reservation)) {
            return Res.forbidden();
        }

        try {
            reservation.cancel(body == null ? null : body.getReason());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.save(reservation)));
    }

    @PutMapping(value = "/{id}/start", produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> startReservation(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(id);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isAssignedCaretaker(user, reservation)) return Res.forbidden();

        try {
            reservation.start();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.save(reservation)));
    }

    @PutMapping(value = "/{id}/complete", produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> completeReservation(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(id);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isAssignedCaretaker(user, reservation)) return Res.forbidden();

        try {
            reservation.complete();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ReservationResponse.from(reservationRepo.save(reservation)));
    }

    private static boolean isCustomer(User user, Reservation reservation) {
        return reservation.getCustomer() != null && reservation.getCustomer().getId() == user.getId();
    }

    private static boolean isAssignedCaretaker(User user, Reservation reservation) {
        return reservation.getCaretaker() != null && reservation.getCaretaker().getId() == user.getId();
    }
}
