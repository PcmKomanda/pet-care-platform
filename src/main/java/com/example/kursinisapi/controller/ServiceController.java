package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.ServiceResponse;
import com.example.kursinisapi.model.Company;
import com.example.kursinisapi.repository.CompanyRepository;
import com.example.kursinisapi.repository.ServiceRepository;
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
@RequestMapping(path = "/services")
public class ServiceController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private ServiceRepository serviceRepo;
    @Autowired
    private CompanyRepository companyRepo;

    @GetMapping(value = {"", "/"})
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<ServiceResponse>> getAllServices(HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return ResponseEntity.ok(ServiceResponse.from(serviceRepo.findAllWithCompanyAndSpecies()));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<ServiceResponse> getServiceById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return serviceRepo.findByIdWithSpecies(id)
                .map(service -> ResponseEntity.ok(ServiceResponse.from(service)))
                .orElseGet(Res::notFound);
    }

    @GetMapping(value = "/company/{companyId}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<ServiceResponse>> getServicesByCompany(@PathVariable int companyId, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        Optional<Company> company = companyRepo.findById(companyId);
        if (company.isEmpty()) return Res.notFound();

        return ResponseEntity.ok(ServiceResponse.from(serviceRepo.findByCompanyWithSpecies(company.get())));
    }
}
