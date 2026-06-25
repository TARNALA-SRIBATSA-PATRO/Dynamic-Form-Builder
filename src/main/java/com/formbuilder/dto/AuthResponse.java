package com.formbuilder.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// This is what we send BACK to the user after they log in.
// They will use this token to access protected endpoints.
@Data
@AllArgsConstructor   // Lombok creates a constructor with all fields
public class AuthResponse {

    private String token;     // The JWT token string
    private String username;  // So the frontend knows who is logged in
    private String role;      // So the frontend can show different menus
}
