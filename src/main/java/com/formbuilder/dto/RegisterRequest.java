package com.formbuilder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// This is the data we EXPECT from the user when they want to register.
// They must send username and password (both cannot be blank).
@Data
public class RegisterRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    // Optional: if role is not given, we will default to "ROLE_USER"
    private String role;
}
