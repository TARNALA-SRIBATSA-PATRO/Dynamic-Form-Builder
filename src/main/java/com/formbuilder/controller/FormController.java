package com.formbuilder.controller;

import com.formbuilder.dto.FormFieldRequest;
import com.formbuilder.dto.FormRequest;
import com.formbuilder.model.Form;
import com.formbuilder.model.FormField;
import com.formbuilder.service.FormService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/forms")
@RequiredArgsConstructor
public class FormController {

    private final FormService formService;

    @PostMapping
    public ResponseEntity<Form> createForm(@Valid @RequestBody FormRequest request) {
        Form createdForm = formService.createForm(request);
        return new ResponseEntity<>(createdForm, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Form>> getAllForms() {
        List<Form> forms = formService.getAllForms();
        return ResponseEntity.ok(forms);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Form> getFormById(@PathVariable Long id) {
        Form form = formService.getFormById(id);
        return ResponseEntity.ok(form);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Form> updateForm(
            @PathVariable Long id,
            @Valid @RequestBody FormRequest request) {
        Form updatedForm = formService.updateForm(id, request);
        return ResponseEntity.ok(updatedForm);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteForm(@PathVariable Long id) {
        formService.deleteForm(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Form with id " + id + " has been successfully deactivated.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{formId}/fields")
    public ResponseEntity<FormField> addFieldToForm(
            @PathVariable Long formId,
            @Valid @RequestBody FormFieldRequest request) {
        FormField field = formService.addFieldToForm(formId, request);
        return new ResponseEntity<>(field, HttpStatus.CREATED);
    }

    @GetMapping("/{formId}/fields")
    public ResponseEntity<List<FormField>> getFormFields(@PathVariable Long formId) {
        List<FormField> fields = formService.getFormFields(formId);
        return ResponseEntity.ok(fields);
    }

    @DeleteMapping("/{formId}/fields/{fieldId}")
    public ResponseEntity<Map<String, String>> deleteField(
            @PathVariable Long formId,
            @PathVariable Long fieldId) {
        formService.deleteField(formId, fieldId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Field with id " + fieldId + " removed from form " + formId);
        return ResponseEntity.ok(response);
    }
}
