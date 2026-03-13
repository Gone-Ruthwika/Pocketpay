package com.payment.PhonepayBackend.service;

import com.payment.PhonepayBackend.dto.LoginRequest;
import com.payment.PhonepayBackend.dto.UserProfileResponse;
import com.payment.PhonepayBackend.dto.UserRegistrationRequest;
import com.payment.PhonepayBackend.model.User;
import com.payment.PhonepayBackend.model.Wallet;
import com.payment.PhonepayBackend.repository.UserRepository;
import com.payment.PhonepayBackend.repository.WalletRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;


    // Register User
    public String registerUser(UserRegistrationRequest request) {

        if (userRepository.findByUpiId(request.getUpiId()).isPresent()) {
            throw new RuntimeException("UPI already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .phoneNumber(request.getPhoneNumber())
                .upiId(request.getUpiId())
                .pin(request.getPin())
                .build();

        userRepository.save(user);

        Wallet wallet = Wallet.builder()
                .balance(0.0)
                .user(user)
                .build();

        walletRepository.save(wallet);

        return "User registered successfully";
    }


    // Login
    public String login(LoginRequest request) {

        User user = userRepository.findByUpiId(request.getUpiId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getPin().equals(request.getPin())) {
            throw new RuntimeException("Invalid PIN");
        }

        return "Login successful";
    }


    // Get Profile
    public UserProfileResponse getUserProfile(String upiId) {

        User user = userRepository.findByUpiId(upiId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserProfileResponse response = new UserProfileResponse();

        response.setName(user.getName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setUpiId(user.getUpiId());

        return response;
    }
}