package com.formbuilder.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.formbuilder.enums.StepStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_instance_steps")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowInstanceStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_instance_id", nullable = false)
    private WorkflowInstance workflowInstance;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_step_id", nullable = false)
    private WorkflowStep workflowStep;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Column(name = "step_name", nullable = false, length = 255)
    private String stepName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StepStatus status = StepStatus.PENDING;

    @Column(name = "action_by", length = 255)
    private String actionBy;

    @Column(name = "action_at")
    private LocalDateTime actionAt;

    @Column(length = 1000)
    private String comments;
}
