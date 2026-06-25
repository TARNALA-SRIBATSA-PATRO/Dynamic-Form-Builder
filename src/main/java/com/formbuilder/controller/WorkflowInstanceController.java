package com.formbuilder.controller;

import com.formbuilder.dto.*;
import com.formbuilder.model.*;
import com.formbuilder.service.WorkflowInstanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/workflow-instances")
@RequiredArgsConstructor
public class WorkflowInstanceController {

    private final WorkflowInstanceService workflowInstanceService;

    @PutMapping("/{instanceId}/steps/{stepId}/action")
    public ResponseEntity<WorkflowInstance> processAction(
            @PathVariable Long instanceId,
            @PathVariable Long stepId,
            @Valid @RequestBody WorkflowActionRequest request) {
        WorkflowInstance updatedInstance = workflowInstanceService
                .processStepAction(instanceId, stepId, request);
        return ResponseEntity.ok(updatedInstance);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkflowInstance> getInstanceById(@PathVariable Long id) {
        return ResponseEntity.ok(workflowInstanceService.getInstanceById(id));
    }

    @GetMapping("/{id}/steps")
    public ResponseEntity<List<WorkflowInstanceStep>> getInstanceSteps(@PathVariable Long id) {
        return ResponseEntity.ok(workflowInstanceService.getInstanceSteps(id));
    }

    @GetMapping("/submission/{submissionId}")
    public ResponseEntity<WorkflowInstance> getInstanceBySubmission(
            @PathVariable Long submissionId) {
        return ResponseEntity.ok(workflowInstanceService.getInstanceBySubmissionId(submissionId));
    }
}
