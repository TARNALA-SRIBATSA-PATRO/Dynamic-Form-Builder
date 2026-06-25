package com.formbuilder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// This is the data we expect when a user wants to LOG IN.
@Data
public class LoginRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}
