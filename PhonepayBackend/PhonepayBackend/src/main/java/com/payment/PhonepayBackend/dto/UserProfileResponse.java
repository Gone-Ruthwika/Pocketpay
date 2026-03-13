package com.payment.PhonepayBackend.dto;

import lombok.Data;

@Data
public class UserProfileResponse {

    private String name;
    private String phoneNumber;
    private String upiId;

}