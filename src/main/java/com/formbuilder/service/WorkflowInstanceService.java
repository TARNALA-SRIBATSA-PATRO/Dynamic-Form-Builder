package com.formbuilder.service;

import com.formbuilder.dto.WorkflowActionRequest;
import com.formbuilder.enums.StepStatus;
import com.formbuilder.enums.SubmissionStatus;
import com.formbuilder.exception.BadRequestException;
import com.formbuilder.exception.ResourceNotFoundException;
import com.formbuilder.model.WorkflowInstance;
import com.formbuilder.model.WorkflowInstanceStep;
import com.formbuilder.repository.FormSubmissionRepository;
import com.formbuilder.repository.WorkflowInstanceRepository;
import com.formbuilder.repository.WorkflowInstanceStepRepository;
import com.formbuilder.repository.WorkflowStepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkflowInstanceService {

    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowInstanceStepRepository workflowInstanceStepRepository;
    private final WorkflowStepRepository workflowStepRepository;
    private final FormSubmissionRepository submissionRepository;

    @Transactional
    public WorkflowInstance processStepAction(Long instanceId, Long stepId, WorkflowActionRequest request) {
        String action = request.getAction().toUpperCase().trim();
        if (!action.equals("APPROVE") && !action.equals("REJECT")) {
            throw new BadRequestException(
                    "Invalid action: '" + request.getAction() + "'. Must be exactly 'APPROVE' or 'REJECT'."
            );
        }

        WorkflowInstance instance = workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));

        if (instance.getStatus() == SubmissionStatus.APPROVED
                || instance.getStatus() == SubmissionStatus.REJECTED) {
            throw new BadRequestException(
                    "This workflow is already " + instance.getStatus() + ". No further actions allowed."
            );
        }

        WorkflowInstanceStep step = workflowInstanceStepRepository.findById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstanceStep", "id", stepId));

        if (!step.getWorkflowInstance().getId().equals(instanceId)) {
            throw new BadRequestException(
                    "Step with id " + stepId + " does not belong to WorkflowInstance " + instanceId
            );
        }

        if (step.getStatus() != StepStatus.PENDING) {
            throw new BadRequestException(
                    "Step '" + step.getStepName() + "' is already " + step.getStatus() +
                    ". It cannot be actioned again."
            );
        }

        if (!step.getStepOrder().equals(instance.getCurrentStepOrder())) {
            throw new BadRequestException(
                    "Step '" + step.getStepName() + "' (order=" + step.getStepOrder() + ") is not the current step. " +
                    "Current step is order=" + instance.getCurrentStepOrder() +
                    ". Steps must be processed in order."
            );
        }

        step.setActionBy(request.getActionBy());
        step.setActionAt(LocalDateTime.now());
        step.setComments(request.getComments());

        if (action.equals("APPROVE")) {
            step.setStatus(StepStatus.APPROVED);
            workflowInstanceStepRepository.save(step);

            System.out.println("[WorkflowEngine] Step '" + step.getStepName()
                    + "' APPROVED by " + request.getActionBy());

            long totalSteps = workflowStepRepository.countByWorkflowId(
                    instance.getWorkflow().getId()
            );

            int nextStepOrder = instance.getCurrentStepOrder() + 1;

            if (nextStepOrder > totalSteps) {
                System.out.println("[WorkflowEngine] All " + totalSteps + " steps approved! Workflow COMPLETE.");
                instance.setStatus(SubmissionStatus.APPROVED);
                instance.setCompletedAt(LocalDateTime.now());

                var submission = instance.getSubmission();
                submission.setStatus(SubmissionStatus.APPROVED);
                submissionRepository.save(submission);

            } else {
                System.out.println("[WorkflowEngine] Moving to step " + nextStepOrder);
                instance.setCurrentStepOrder(nextStepOrder);
            }

        } else {
            step.setStatus(StepStatus.REJECTED);
            workflowInstanceStepRepository.save(step);

            System.out.println("[WorkflowEngine] Step '" + step.getStepName()
                    + "' REJECTED by " + request.getActionBy()
                    + ". Reason: " + request.getComments());

            instance.setStatus(SubmissionStatus.REJECTED);
            instance.setCompletedAt(LocalDateTime.now());

            var submission = instance.getSubmission();
            submission.setStatus(SubmissionStatus.REJECTED);
            submissionRepository.save(submission);

            System.out.println("[WorkflowEngine] Workflow REJECTED. Submission id="
                    + submission.getId() + " marked as REJECTED.");
        }

        return workflowInstanceRepository.save(instance);
    }

    @Transactional(readOnly = true)
    public WorkflowInstance getInstanceById(Long instanceId) {
        return workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", "id", instanceId));
    }

    @Transactional(readOnly = true)
    public WorkflowInstance getInstanceBySubmissionId(Long submissionId) {
        return workflowInstanceRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No workflow instance found for submission id: " + submissionId +
                        ". Either the form has no workflow, or the submission is still PENDING."
                ));
    }

    @Transactional(readOnly = true)
    public List<WorkflowInstanceStep> getInstanceSteps(Long instanceId) {
        if (!workflowInstanceRepository.existsById(instanceId)) {
            throw new ResourceNotFoundException("WorkflowInstance", "id", instanceId);
        }
        return workflowInstanceStepRepository.findByWorkflowInstanceIdOrderByStepOrderAsc(instanceId);
    }
}
