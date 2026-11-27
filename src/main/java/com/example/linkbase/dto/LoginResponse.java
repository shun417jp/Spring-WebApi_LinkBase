package com.example.linkbase.dto;

import lombok.Data;

@Data
public class LoginResponse {

    private String token;
    private String tokenType;
    private Long expiresIn;
    private UserResponse user;

}