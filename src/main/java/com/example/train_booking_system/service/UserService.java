package com.example.train_booking_system.service;

import com.example.train_booking_system.dto.LoginReq;
import com.example.train_booking_system.dto.RegisterReq;
import com.example.train_booking_system.entity.User;
import com.example.train_booking_system.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }


    public User register(RegisterReq req) {
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole(req.getRole() != null ? req.getRole() : "USER");

        return userRepo.save(user);
    }


    public User authenticate(LoginReq req) {
        User user = userRepo.findByEmail(req.getEmail()).orElseThrow();
        if (!encoder.matches(req.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials");
        return user;
    }

    public User getById(Long userId) {
       return userRepo.findById(userId).orElseThrow(()-> new RuntimeException("user id not found"));
    }
}
