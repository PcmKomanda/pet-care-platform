package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.MessageRequest;
import com.example.kursinisapi.dto.MessageResponse;
import com.example.kursinisapi.model.Message;
import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.MessageRepository;
import com.example.kursinisapi.repository.ReservationRepository;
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
@RequestMapping(path = "/messages")
public class MessageController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private MessageRepository messageRepo;
    @Autowired
    private ReservationRepository reservationRepo;
    @Autowired
    private UserRepository userRepo;

    @GetMapping(value = "/me")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<MessageResponse>> getMyMessages(HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        return ResponseEntity.ok(MessageResponse.from(messageRepo.findByParticipantWithDetails(user)));
    }

    @GetMapping(value = "/reservation/{reservationId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<MessageResponse>> getMessagesByReservation(@PathVariable int reservationId, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(reservationId);
        if (found.isEmpty()) return Res.notFound();

        if (!isParticipant(user, found.get())) return Res.forbidden();

        return ResponseEntity.ok(MessageResponse.from(messageRepo.findByReservationWithDetails(found.get())));
    }

    @PostMapping(value = {"", "/"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> createMessage(@RequestBody MessageRequest request, HttpServletRequest httpRequest) {
        User sender = currentUser.from(httpRequest);
        if (sender == null) return Res.unauthorized();
        if (request.getReservationId() == null) return Res.badRequest("Reservation id is required.");
        if (request.getReceiverId() == null) return Res.badRequest("Receiver id is required.");

        Optional<Reservation> foundReservation = reservationRepo.findByIdWithDetails(request.getReservationId());
        if (foundReservation.isEmpty()) return Res.notFound();

        Reservation reservation = foundReservation.get();
        if (!isParticipant(sender, reservation)) {
            return Res.forbidden("Only participants of the reservation can exchange messages.");
        }

        Optional<User> foundReceiver = userRepo.findById(request.getReceiverId());
        if (foundReceiver.isEmpty()) return Res.notFound();

        User receiver = foundReceiver.get();
        if (receiver.getId() == sender.getId()) return Res.badRequest("You cannot send a message to yourself.");
        if (!isParticipant(receiver, reservation)) {
            return Res.badRequest("The receiver is not a participant of this reservation.");
        }

        Message message;

        try {
            message = new Message(request.getContent(), sender, receiver, reservation);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(MessageResponse.from(messageRepo.save(message)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> updateMessage(@PathVariable int id, @RequestBody MessageRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        Optional<Message> found = messageRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Message message = found.get();
        if (message.getSender() == null || message.getSender().getId() != user.getId()) {
            return Res.forbidden();
        }

        try {
            message.editContent(request.getContent());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(MessageResponse.from(messageRepo.save(message)));
    }

    @PutMapping(value = "/{id}/read", produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> markMessageAsRead(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Message> found = messageRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        Message message = found.get();
        if (message.getReceiver() == null || message.getReceiver().getId() != user.getId()) {
            return Res.forbidden();
        }

        message.markAsRead();

        return ResponseEntity.ok(MessageResponse.from(messageRepo.save(message)));
    }

    private static boolean isParticipant(User user, Reservation reservation) {
        if (reservation.getCustomer() != null && reservation.getCustomer().getId() == user.getId()) return true;

        return reservation.getCaretaker() != null && reservation.getCaretaker().getId() == user.getId();
    }
}
