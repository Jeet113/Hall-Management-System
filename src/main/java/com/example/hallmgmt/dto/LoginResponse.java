package com.example.hallmgmt.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String role;
    private String email;
    private String studentId;
    private String name;
}
