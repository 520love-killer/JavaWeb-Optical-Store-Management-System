package com.example.optical.dto;

import lombok.Data;

@Data
public class RegisterDTO {

    private String employeeName;
    private String username;
    private String password;
    private String confirmPassword;
    private String phone;
}
