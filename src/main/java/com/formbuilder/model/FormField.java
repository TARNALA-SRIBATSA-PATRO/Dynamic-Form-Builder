package com.formbuilder.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.formbuilder.enums.FieldType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "form_fields")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id", nullable = false)
    private Form form;

    @Column(name = "field_label", nullable = false, length = 255)
    private String fieldLabel;

    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false)
    private FieldType fieldType;

    @Column(name = "is_required", nullable = false)
    @Builder.Default
    private Boolean isRequired = false;

    @Column(name = "options", length = 1000)
    private String options;

    @Column(name = "field_order")
    @Builder.Default
    private Integer fieldOrder = 0;

    @Column(name = "placeholder", length = 255)
    private String placeholder;
}
