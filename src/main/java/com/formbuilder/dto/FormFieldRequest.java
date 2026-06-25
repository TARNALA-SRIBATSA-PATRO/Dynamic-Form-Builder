package com.formbuilder.dto;

import com.formbuilder.enums.FieldType;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormFieldRequest {

    @NotBlank(message = "Field label is required")
    @Size(max = 255, message = "Field label cannot exceed 255 characters")
    private String fieldLabel;

    @NotNull(message = "Field type is required. Valid types: TEXT, TEXTAREA, NUMBER, DROPDOWN, CHECKBOX, DATE, EMAIL, RADIO")
    private FieldType fieldType;

    private Boolean isRequired = false;

    @Size(max = 1000, message = "Options cannot exceed 1000 characters")
    private String options;

    private Integer fieldOrder = 0;

    @Size(max = 255, message = "Placeholder cannot exceed 255 characters")
    private String placeholder;
}
