package com.formbuilder.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowActionRequest {

    @NotBlank(message = "Action is required. Must be 'APPROVE' or 'REJECT'")
    private String action;

    @NotBlank(message = "Action by (person name/ID) is required")
    @Size(max = 255, message = "Action by cannot exceed 255 characters")
    private String actionBy;

    @Size(max = 1000, message = "Comments cannot exceed 1000 characters")
    private String comments;
}
