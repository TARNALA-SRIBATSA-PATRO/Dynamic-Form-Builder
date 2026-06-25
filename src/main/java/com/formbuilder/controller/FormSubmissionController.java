package com.formbuilder.controller;

import com.formbuilder.dto.SubmissionRequest;
import com.formbuilder.model.FormSubmission;
import com.formbuilder.model.SubmissionFieldValue;
import com.formbuilder.service.FormSubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class FormSubmissionController {

    private final FormSubmissionService submissionService;

    @PostMapping
    public ResponseEntity<FormSubmission> submitForm(@Valid @RequestBody SubmissionRequest request) {
        FormSubmission submission = submissionService.submitForm(request);
        return new ResponseEntity<>(submission, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<FormSubmission>> getAllSubmissions() {
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormSubmission> getSubmissionById(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmissionById(id));
    }

    @GetMapping("/{id}/values")
    public ResponseEntity<List<SubmissionFieldValue>> getSubmissionValues(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmissionFieldValues(id));
    }

    @GetMapping("/form/{formId}")
    public ResponseEntity<List<FormSubmission>> getSubmissionsByForm(@PathVariable Long formId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByForm(formId));
    }

    @GetMapping("/user/{submittedBy}")
    public ResponseEntity<List<FormSubmission>> getSubmissionsByUser(
            @PathVariable String submittedBy) {
        return ResponseEntity.ok(submissionService.getSubmissionsByUser(submittedBy));
    }
}
