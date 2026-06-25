package com.formbuilder.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowRequest {

    @NotBlank(message = "Workflow name is required")
    @Size(min = 2, max = 255, message = "Workflow name must be between 2 and 255 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotNull(message = "Form ID is required to link this workflow to a form")
    private Long formId;
}
