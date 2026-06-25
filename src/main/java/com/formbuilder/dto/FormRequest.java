package com.formbuilder.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormRequest {

    @NotBlank(message = "Form name is required and cannot be blank")
    @Size(min = 2, max = 200, message = "Form name must be between 2 and 200 characters")
    private String name;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
}
