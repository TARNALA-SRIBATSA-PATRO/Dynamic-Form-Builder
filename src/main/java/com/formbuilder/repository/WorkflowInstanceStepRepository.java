package com.formbuilder.repository;

import com.formbuilder.enums.StepStatus;
import com.formbuilder.model.WorkflowInstanceStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowInstanceStepRepository extends JpaRepository<WorkflowInstanceStep, Long> {

    List<WorkflowInstanceStep> findByWorkflowInstanceIdOrderByStepOrderAsc(Long workflowInstanceId);

    Optional<WorkflowInstanceStep> findByWorkflowInstanceIdAndStepOrder(Long workflowInstanceId, Integer stepOrder);

    List<WorkflowInstanceStep> findByWorkflowInstanceIdAndStatus(Long workflowInstanceId, StepStatus status);
}
