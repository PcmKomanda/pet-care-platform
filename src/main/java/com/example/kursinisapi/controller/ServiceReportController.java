package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.ServicePhotoRequest;
import com.example.kursinisapi.dto.ServicePhotoResponse;
import com.example.kursinisapi.dto.ServiceReportRequest;
import com.example.kursinisapi.dto.ServiceReportResponse;
import com.example.kursinisapi.enums.ReservationStatus;
import com.example.kursinisapi.model.Reservation;
import com.example.kursinisapi.model.ServicePhoto;
import com.example.kursinisapi.model.ServiceReport;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.ReservationRepository;
import com.example.kursinisapi.repository.ServicePhotoRepository;
import com.example.kursinisapi.repository.ServiceReportRepository;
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

import java.util.Optional;

@Controller
@RequestMapping(path = "/reports")
public class ServiceReportController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private ServiceReportRepository reportRepo;
    @Autowired
    private ServicePhotoRepository photoRepo;
    @Autowired
    private ReservationRepository reservationRepo;

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<ServiceReportResponse> getReportById(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<ServiceReport> found = reportRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        ServiceReport report = found.get();
        if (report.getReservation() != null && !isVisibleTo(user, report.getReservation())) return Res.forbidden();

        return ResponseEntity.ok(ServiceReportResponse.from(report));
    }

    @GetMapping(value = "/reservation/{reservationId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<ServiceReportResponse> getReportByReservation(@PathVariable int reservationId, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(reservationId);
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isVisibleTo(user, reservation)) return Res.forbidden();

        return reportRepo.findByReservationId(reservationId)
                .map(report -> ResponseEntity.ok(ServiceReportResponse.from(report)))
                .orElseGet(Res::notFound);
    }

    @PostMapping(value = {"", "/"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> createReport(@RequestBody ServiceReportRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();
        if (request.getReservationId() == null) return Res.badRequest("Reservation id is required.");

        Optional<Reservation> found = reservationRepo.findByIdWithDetails(request.getReservationId());
        if (found.isEmpty()) return Res.notFound();

        Reservation reservation = found.get();
        if (!isAssignedCaretaker(user, reservation)) return Res.forbidden();
        if (reservation.getServiceReport() != null) {
            return Res.conflict("This reservation already has a service report.");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED
                || reservation.getStatus() == ReservationStatus.REJECTED) {
            return Res.conflict("A service report cannot be created for a cancelled or rejected reservation.");
        }
        if (request.getActualStartTime() == null || request.getActualEndTime() == null) {
            return Res.badRequest("Actual start and end times are required.");
        }

        ServiceReport report;

        try {
            report = new ServiceReport(
                    request.getActualStartTime(),
                    request.getActualEndTime(),
                    request.getActivityDescription(),
                    request.getDistanceWalked(),
                    request.getIsPetFed(),
                    request.getIncidentReport(),
                    request.getPetBehaviorNotes(),
                    reservation
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(ServiceReportResponse.from(reportRepo.save(report)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> updateReport(@PathVariable int id, @RequestBody ServiceReportRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        Optional<ServiceReport> found = reportRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        ServiceReport report = found.get();
        if (report.getReservation() != null && !isAssignedCaretaker(user, report.getReservation())) {
            return Res.forbidden();
        }

        try {
            if (request.getActivityDescription() != null) {
                report.addActivityDescription(request.getActivityDescription());
            }
            if (request.getDistanceWalked() != null) {
                report.addDistanceWalked(request.getDistanceWalked());
            }
            if (Boolean.TRUE.equals(request.getIsPetFed())) {
                report.markPetFed();
            }
            if (request.getIncidentReport() != null) {
                report.addIncident(request.getIncidentReport());
            }
            if (request.getPetBehaviorNotes() != null) {
                report.addPetBehaviorNotes(request.getPetBehaviorNotes());
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.ok(ServiceReportResponse.from(reportRepo.save(report)));
    }

    @PostMapping(value = "/{id}/photos", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public @ResponseBody ResponseEntity<Object> addPhoto(@PathVariable int id, @RequestBody ServicePhotoRequest request, HttpServletRequest httpRequest) {
        User user = currentUser.from(httpRequest);
        if (user == null) return Res.unauthorized();

        Optional<ServiceReport> found = reportRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        ServiceReport report = found.get();
        if (report.getReservation() != null && !isAssignedCaretaker(user, report.getReservation())) {
            return Res.forbidden();
        }

        ServicePhoto photo;

        try {
            photo = new ServicePhoto(request.getFileUrl(), request.getDescription(), report);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Res.badRequest(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(ServicePhotoResponse.from(photoRepo.save(photo)));
    }

    @DeleteMapping(value = "/{id}")
    @Transactional
    public @ResponseBody ResponseEntity<Object> deleteReport(@PathVariable int id, HttpServletRequest request) {
        User user = currentUser.from(request);
        if (user == null) return Res.unauthorized();

        Optional<ServiceReport> found = reportRepo.findById(id);
        if (found.isEmpty()) return Res.notFound();

        ServiceReport report = found.get();
        Reservation reservation = report.getReservation();

        if (reservation != null && !isAssignedCaretaker(user, reservation)) return Res.forbidden();
        if (reservation != null && reservation.getStatus() == ReservationStatus.COMPLETED) {
            return Res.conflict("A service report of a completed reservation cannot be deleted.");
        }

        reportRepo.delete(report);

        return Res.noContent();
    }

    private static boolean isAssignedCaretaker(User user, Reservation reservation) {
        return reservation.getCaretaker() != null && reservation.getCaretaker().getId() == user.getId();
    }

    private static boolean isVisibleTo(User user, Reservation reservation) {
        if (reservation.getCustomer() != null && reservation.getCustomer().getId() == user.getId()) return true;

        return isAssignedCaretaker(user, reservation);
    }
}
