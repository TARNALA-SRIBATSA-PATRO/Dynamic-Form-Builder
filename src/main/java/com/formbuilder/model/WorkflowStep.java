package com.formbuilder.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "workflow_steps")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;

    @Column(name = "step_name", nullable = false, length = 255)
    private String stepName;

    @Column(name = "approver_role", nullable = false, length = 100)
    private String approverRole;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Column(length = 500)
    private String description;
}
