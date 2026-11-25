package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.TimeSlotResponse;
import com.example.kursinisapi.model.Service;
import com.example.kursinisapi.repository.ServiceRepository;
import com.example.kursinisapi.repository.ServiceTimeSlotRepository;
import com.example.kursinisapi.util.CurrentUser;
import com.example.kursinisapi.util.Res;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping(path = "/time-slots")
public class TimeSlotController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private ServiceTimeSlotRepository timeSlotRepo;
    @Autowired
    private ServiceRepository serviceRepo;

    @GetMapping(value = {"", "/"})
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<TimeSlotResponse>> getAllTimeSlots(HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return ResponseEntity.ok(TimeSlotResponse.from(timeSlotRepo.findAll()));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<TimeSlotResponse> getTimeSlotById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return timeSlotRepo.findById(id)
                .map(timeSlot -> ResponseEntity.ok(TimeSlotResponse.from(timeSlot)))
                .orElseGet(Res::notFound);
    }

    @GetMapping(value = "/service/{serviceId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<TimeSlotResponse>> getTimeSlotsByService(@PathVariable int serviceId, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        Optional<Service> service = serviceRepo.findById(serviceId);
        if (service.isEmpty()) return Res.notFound();

        return ResponseEntity.ok(TimeSlotResponse.from(timeSlotRepo.findByService(service.get())));
    }
}
