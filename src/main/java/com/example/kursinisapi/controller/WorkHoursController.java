package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.WorkHoursResponse;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.repository.CompanyRepository;
import com.example.kursinisapi.repository.WorkHoursRepository;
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
@RequestMapping(path = "/work-hours")
public class WorkHoursController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private WorkHoursRepository workHoursRepo;
    @Autowired
    private CompanyRepository companyRepo;

    @GetMapping(value = {"", "/"})
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<WorkHoursResponse>> getAllWorkHours(HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return ResponseEntity.ok(WorkHoursResponse.from(workHoursRepo.findAll()));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<WorkHoursResponse> getWorkHoursById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return workHoursRepo.findById(id)
                .map(workHours -> ResponseEntity.ok(WorkHoursResponse.from(workHours)))
                .orElseGet(Res::notFound);
    }

    @GetMapping(value = "/company/{companyId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<WorkHoursResponse>> getWorkHoursByCompany(@PathVariable int companyId, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        Optional<Company> company = companyRepo.findById(companyId);
        if (company.isEmpty()) return Res.notFound();

        return ResponseEntity.ok(WorkHoursResponse.from(workHoursRepo.findByCompanyWithBreaks(company.get())));
    }
}
