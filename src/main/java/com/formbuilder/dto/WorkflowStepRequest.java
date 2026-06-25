package com.formbuilder.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowStepRequest {

    @NotBlank(message = "Step name is required")
    @Size(max = 255, message = "Step name cannot exceed 255 characters")
    private String stepName;

    @NotBlank(message = "Approver role is required (e.g., HR_MANAGER, TEAM_LEAD, DIRECTOR)")
    @Size(max = 100, message = "Approver role cannot exceed 100 characters")
    private String approverRole;

    @NotNull(message = "Step order is required")
    @Min(value = 1, message = "Step order must be at least 1")
    private Integer stepOrder;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
}
