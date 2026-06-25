package com.formbuilder.service;

import com.formbuilder.dto.WorkflowRequest;
import com.formbuilder.dto.WorkflowStepRequest;
import com.formbuilder.exception.BadRequestException;
import com.formbuilder.exception.ResourceNotFoundException;
import com.formbuilder.model.Form;
import com.formbuilder.model.Workflow;
import com.formbuilder.model.WorkflowStep;
import com.formbuilder.repository.FormRepository;
import com.formbuilder.repository.WorkflowRepository;
import com.formbuilder.repository.WorkflowStepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final WorkflowStepRepository workflowStepRepository;
    private final FormRepository formRepository;

    @Transactional
    public Workflow createWorkflow(WorkflowRequest request) {
        Form form = formRepository.findById(request.getFormId())
                .orElseThrow(() -> new ResourceNotFoundException("Form", "id", request.getFormId()));

        if (workflowRepository.existsByFormId(request.getFormId())) {
            throw new BadRequestException(
                    "A workflow already exists for form '" + form.getName() +
                    "'. Each form can have only one workflow. " +
                    "Delete the existing workflow first to create a new one."
            );
        }

        Workflow workflow = Workflow.builder()
                .name(request.getName())
                .description(request.getDescription())
                .form(form)
                .isActive(true)
                .build();

        Workflow savedWorkflow = workflowRepository.save(workflow);
        System.out.println("[WorkflowService] Created workflow '" + savedWorkflow.getName()
                + "' for form id=" + request.getFormId());
        return savedWorkflow;
    }

    @Transactional(readOnly = true)
    public Workflow getWorkflowById(Long id) {
        return workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", "id", id));
    }

    @Transactional(readOnly = true)
    public Workflow getWorkflowByFormId(Long formId) {
        return workflowRepository.findByFormId(formId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No workflow found for form with id: " + formId +
                        ". Please create a workflow for this form first."
                ));
    }

    @Transactional(readOnly = true)
    public List<Workflow> getAllWorkflows() {
        return workflowRepository.findAll();
    }

    @Transactional
    public WorkflowStep addStepToWorkflow(Long workflowId, WorkflowStepRequest request) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", "id", workflowId));

        List<WorkflowStep> existingSteps = workflowStepRepository
                .findByWorkflowIdOrderByStepOrderAsc(workflowId);

        boolean orderExists = existingSteps.stream()
                .anyMatch(step -> step.getStepOrder().equals(request.getStepOrder()));

        if (orderExists) {
            throw new BadRequestException(
                    "A step with order " + request.getStepOrder() +
                    " already exists in this workflow. " +
                    "Each step must have a unique order number."
            );
        }

        WorkflowStep step = WorkflowStep.builder()
                .workflow(workflow)
                .stepName(request.getStepName())
                .approverRole(request.getApproverRole())
                .stepOrder(request.getStepOrder())
                .description(request.getDescription())
                .build();

        WorkflowStep savedStep = workflowStepRepository.save(step);
        System.out.println("[WorkflowService] Added step '" + savedStep.getStepName()
                + "' (order=" + savedStep.getStepOrder() + ") to workflow id=" + workflowId);
        return savedStep;
    }

    @Transactional(readOnly = true)
    public List<WorkflowStep> getWorkflowSteps(Long workflowId) {
        if (!workflowRepository.existsById(workflowId)) {
            throw new ResourceNotFoundException("Workflow", "id", workflowId);
        }
        return workflowStepRepository.findByWorkflowIdOrderByStepOrderAsc(workflowId);
    }

    @Transactional
    public void deleteStep(Long workflowId, Long stepId) {
        if (!workflowRepository.existsById(workflowId)) {
            throw new ResourceNotFoundException("Workflow", "id", workflowId);
        }

        WorkflowStep step = workflowStepRepository.findById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkflowStep", "id", stepId));

        if (!step.getWorkflow().getId().equals(workflowId)) {
            throw new BadRequestException(
                    "Step with id " + stepId + " does not belong to workflow with id " + workflowId
            );
        }

        workflowStepRepository.deleteById(stepId);
    }
}
