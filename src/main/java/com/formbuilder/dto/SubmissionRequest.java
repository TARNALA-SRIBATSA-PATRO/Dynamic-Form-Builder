package com.formbuilder.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionRequest {

    @NotNull(message = "Form ID is required")
    private Long formId;

    @NotBlank(message = "Submitter name/ID is required")
    @Size(max = 255, message = "Submitter name cannot exceed 255 characters")
    private String submittedBy;

    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks;

    @NotNull(message = "Field values map is required (can be empty for forms with no required fields)")
    private Map<String, String> fieldValues;
}
