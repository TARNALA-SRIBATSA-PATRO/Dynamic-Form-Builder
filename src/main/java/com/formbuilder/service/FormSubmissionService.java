package com.formbuilder.service;

import com.formbuilder.dto.SubmissionRequest;
import com.formbuilder.enums.SubmissionStatus;
import com.formbuilder.exception.BadRequestException;
import com.formbuilder.exception.ResourceNotFoundException;
import com.formbuilder.model.*;
import com.formbuilder.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FormSubmissionService {

    private final FormSubmissionRepository submissionRepository;
    private final FormRepository formRepository;
    private final FormFieldRepository formFieldRepository;
    private final SubmissionFieldValueRepository fieldValueRepository;
    private final WorkflowRepository workflowRepository;
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowInstanceStepRepository workflowInstanceStepRepository;
    private final WorkflowStepRepository workflowStepRepository;

    @Transactional
    public FormSubmission submitForm(SubmissionRequest request) {
        Form form = formRepository.findById(request.getFormId())
                .orElseThrow(() -> new ResourceNotFoundException("Form", "id", request.getFormId()));

        if (!form.getIsActive()) {
            throw new BadRequestException("Form '" + form.getName() + "' is no longer active and cannot accept submissions.");
        }

        List<FormField> allFields = formFieldRepository.findByFormIdOrderByFieldOrderAsc(form.getId());

        for (FormField field : allFields) {
            if (field.getIsRequired()) {
                String fieldIdKey = String.valueOf(field.getId());
                String value = request.getFieldValues().get(fieldIdKey);

                if (value == null || value.isBlank()) {
                    throw new BadRequestException(
                            "Required field '" + field.getFieldLabel() + "' (id=" + field.getId() +
                            ") is missing. Please provide a value for all required fields."
                    );
                }
            }
        }

        FormSubmission submission = FormSubmission.builder()
                .form(form)
                .submittedBy(request.getSubmittedBy())
                .status(SubmissionStatus.PENDING)
                .remarks(request.getRemarks())
                .build();

        FormSubmission savedSubmission = submissionRepository.save(submission);
        System.out.println("[SubmissionService] Saved submission id=" + savedSubmission.getId()
                + " for form '" + form.getName() + "' by " + request.getSubmittedBy());

        for (Map.Entry<String, String> entry : request.getFieldValues().entrySet()) {
            try {
                Long fieldId = Long.parseLong(entry.getKey());
                String value = entry.getValue();

                Optional<FormField> fieldOpt = allFields.stream()
                        .filter(f -> f.getId().equals(fieldId))
                        .findFirst();

                if (fieldOpt.isEmpty()) {
                    System.out.println("[SubmissionService] Skipping unknown field id=" + fieldId);
                    continue;
                }

                SubmissionFieldValue fieldValue = SubmissionFieldValue.builder()
                        .submission(savedSubmission)
                        .field(fieldOpt.get())
                        .fieldValue(value != null ? value.trim() : "")
                        .build();

                fieldValueRepository.save(fieldValue);

            } catch (NumberFormatException e) {
                System.out.println("[SubmissionService] Invalid field key '" + entry.getKey() + "', skipping.");
            }
        }

        Optional<Workflow> workflowOpt = workflowRepository.findByFormId(form.getId());

        if (workflowOpt.isPresent()) {
            Workflow workflow = workflowOpt.get();
            System.out.println("[SubmissionService] Found workflow '" + workflow.getName()
                    + "'. Triggering workflow engine...");

            WorkflowInstance instance = WorkflowInstance.builder()
                    .workflow(workflow)
                    .submission(savedSubmission)
                    .currentStepOrder(1)
                    .status(SubmissionStatus.IN_REVIEW)
                    .build();

            WorkflowInstance savedInstance = workflowInstanceRepository.save(instance);

            List<WorkflowStep> workflowSteps = workflowStepRepository
                    .findByWorkflowIdOrderByStepOrderAsc(workflow.getId());

            if (workflowSteps.isEmpty()) {
                System.out.println("[SubmissionService] Warning: Workflow has no steps. Auto-approving submission.");
                savedSubmission.setStatus(SubmissionStatus.APPROVED);
                submissionRepository.save(savedSubmission);
                savedInstance.setStatus(SubmissionStatus.APPROVED);
                savedInstance.setCompletedAt(LocalDateTime.now());
                workflowInstanceRepository.save(savedInstance);
            } else {
                for (WorkflowStep step : workflowSteps) {
                    WorkflowInstanceStep instanceStep = WorkflowInstanceStep.builder()
                            .workflowInstance(savedInstance)
                            .workflowStep(step)
                            .stepOrder(step.getStepOrder())
                            .stepName(step.getStepName())
                            .status(com.formbuilder.enums.StepStatus.PENDING)
                            .build();

                    workflowInstanceStepRepository.save(instanceStep);
                }

                savedSubmission.setStatus(SubmissionStatus.IN_REVIEW);
                submissionRepository.save(savedSubmission);

                System.out.println("[SubmissionService] WorkflowInstance created. "
                        + workflowSteps.size() + " steps initialized as PENDING.");
            }
        } else {
            System.out.println("[SubmissionService] No workflow found for this form. "
                    + "Submission stays PENDING until workflow is configured.");
        }

        return savedSubmission;
    }

    @Transactional(readOnly = true)
    public FormSubmission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FormSubmission", "id", id));
    }

    @Transactional(readOnly = true)
    public List<FormSubmission> getAllSubmissions() {
        return submissionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<FormSubmission> getSubmissionsByForm(Long formId) {
        if (!formRepository.existsById(formId)) {
            throw new ResourceNotFoundException("Form", "id", formId);
        }
        return submissionRepository.findByFormId(formId);
    }

    @Transactional(readOnly = true)
    public List<FormSubmission> getSubmissionsByUser(String submittedBy) {
        return submissionRepository.findBySubmittedBy(submittedBy);
    }

    @Transactional(readOnly = true)
    public List<SubmissionFieldValue> getSubmissionFieldValues(Long submissionId) {
        if (!submissionRepository.existsById(submissionId)) {
            throw new ResourceNotFoundException("FormSubmission", "id", submissionId);
        }
        return fieldValueRepository.findBySubmissionId(submissionId);
    }
}
