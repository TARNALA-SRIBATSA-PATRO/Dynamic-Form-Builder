package com.formbuilder.controller;

import com.formbuilder.dto.*;
import com.formbuilder.model.*;
import com.formbuilder.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowService workflowService;

    @PostMapping
    public ResponseEntity<Workflow> createWorkflow(@Valid @RequestBody WorkflowRequest request) {
        Workflow workflow = workflowService.createWorkflow(request);
        return new ResponseEntity<>(workflow, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Workflow>> getAllWorkflows() {
        return ResponseEntity.ok(workflowService.getAllWorkflows());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Workflow> getWorkflowById(@PathVariable Long id) {
        return ResponseEntity.ok(workflowService.getWorkflowById(id));
    }

    @GetMapping("/form/{formId}")
    public ResponseEntity<Workflow> getWorkflowByFormId(@PathVariable Long formId) {
        return ResponseEntity.ok(workflowService.getWorkflowByFormId(formId));
    }

    @PostMapping("/{workflowId}/steps")
    public ResponseEntity<WorkflowStep> addStep(
            @PathVariable Long workflowId,
            @Valid @RequestBody WorkflowStepRequest request) {
        WorkflowStep step = workflowService.addStepToWorkflow(workflowId, request);
        return new ResponseEntity<>(step, HttpStatus.CREATED);
    }

    @GetMapping("/{workflowId}/steps")
    public ResponseEntity<List<WorkflowStep>> getSteps(@PathVariable Long workflowId) {
        return ResponseEntity.ok(workflowService.getWorkflowSteps(workflowId));
    }

    @DeleteMapping("/{workflowId}/steps/{stepId}")
    public ResponseEntity<Map<String, String>> deleteStep(
            @PathVariable Long workflowId,
            @PathVariable Long stepId) {
        workflowService.deleteStep(workflowId, stepId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Step " + stepId + " removed from workflow " + workflowId);
        return ResponseEntity.ok(response);
    }
}
