package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.CompanyResponse;
import com.example.kursinisapi.repository.CompanyRepository;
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

@Controller
@RequestMapping(path = "/companies")
public class CompanyController {
    @Autowired
    private CurrentUser currentUser;
    @Autowired
    private CompanyRepository companyRepo;

    @GetMapping(value = {"", "/"})
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<List<CompanyResponse>> getAllCompanies(HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return ResponseEntity.ok(CompanyResponse.from(companyRepo.findAll()));
    }

    @GetMapping(value = "/{id}")
    @Transactional(readOnly = true)
    public @ResponseBody ResponseEntity<CompanyResponse> getCompanyById(@PathVariable int id, HttpServletRequest request) {
        if (currentUser.from(request) == null) return Res.unauthorized();

        return companyRepo.findById(id)
                .map(company -> ResponseEntity.ok(CompanyResponse.from(company)))
                .orElseGet(Res::notFound);
    }
}
