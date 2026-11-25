package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.VacationPeriodResponse;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.repository.CompanyRepository;
import com.example.kursinisapi.repository.VacationPeriodRepository;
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
@RequestMapping(path = "/vacation-periods")
public class VacationPeriodController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private VacationPeriodRepository vacationRepo;
    @Autowired
    private CompanyRepository companyRepo;

    @GetMapping(value = {"", "/"})
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<VacationPeriodResponse>> getAllVacationPeriods(HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return ResponseEntity.ok(VacationPeriodResponse.from(vacationRepo.findAll()));
    }

    @GetMapping(value = "/company/{companyId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<VacationPeriodResponse>> getVacationPeriodsByCompany(@PathVariable int companyId, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        Optional<Company> company = companyRepo.findById(companyId);
        if (company.isEmpty()) return Res.notFound();

        return ResponseEntity.ok(VacationPeriodResponse.from(vacationRepo.findByCompany(company.get())));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<VacationPeriodResponse> getVacationPeriodById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return vacationRepo.findById(id)
                .map(vacationPeriod -> ResponseEntity.ok(VacationPeriodResponse.from(vacationPeriod)))
                .orElseGet(Res::notFound);
    }
}
