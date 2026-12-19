package com.example.kursinisapi.controller;

import com.example.kursinisapi.dto.LoginRequest;
import com.example.kursinisapi.dto.RegisterRequest;
import com.example.kursinisapi.enums.AccountStatus;
import com.example.kursinisapi.enums.UserRole;
import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.UserRepository;
import com.example.kursinisapi.util.JwtUtil;
import com.example.kursinisapi.util.PasswordHasher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Optional;

@Controller
@RequestMapping(path = "/auth")
public class AuthController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepo;

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        if(username.isEmpty() || password.isEmpty()) return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Username and password cannot be empty.");


        Optional<User> user = userRepo.findByUsername(username);

        if (user.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login failed");

        if(user.get().getStatus() == AccountStatus.BLOCKED) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User blocked");

        if(!PasswordHasher.verify(password, user.get().getPasswordHash())) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login failed");

        String token = jwtUtil.generateToken(user.get().getId());
        return ResponseEntity.ok(token);
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        String username = trimToNull(request.getUsername());
        String password = request.getPassword();
        String email = trimToNull(request.getEmail());
        String fullName = trimToNull(request.getFullName());

        if (username == null || password == null || password.isEmpty()
                || email == null || fullName == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("All fields are required.");
        }

        if (userRepo.findByUsername(username).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already exists.");
        }

        if(userRepo.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists.");
        }

        User user = new User(
                username,
                fullName,
                email,
                PasswordHasher.hash(password),
                UserRole.PET_OWNER
        );

        User savedUser = userRepo.save(user);

        String token = jwtUtil.generateToken(savedUser.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(token);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
