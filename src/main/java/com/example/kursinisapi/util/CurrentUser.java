package com.example.kursinisapi.util;

import com.example.kursinisapi.model.User;
import com.example.kursinisapi.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepo;

    public User from(HttpServletRequest request) {
        String token = jwtUtil.getBearerToken(request);
        if (token == null) return null;

        Integer id = jwtUtil.validateToken(token);
        if (id == null) return null;

        return userRepo.findById(id).orElse(null);
    }
}
