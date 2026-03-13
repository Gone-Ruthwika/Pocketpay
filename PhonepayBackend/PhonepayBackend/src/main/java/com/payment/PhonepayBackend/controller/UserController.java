package com.payment.PhonepayBackend.controller;

import com.payment.PhonepayBackend.dto.*;
import com.payment.PhonepayBackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = {"http://localhost:3000","http://localhost:3001"})   // ADD THIS LINE
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String registerUser(@RequestBody UserRegistrationRequest request) {
        return userService.registerUser(request);
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/profile/{upiId}")
    public UserProfileResponse getProfile(@PathVariable String upiId) {
        return userService.getUserProfile(upiId);
    }
}