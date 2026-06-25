package com.formbuilder.service;

import com.formbuilder.dto.FormFieldRequest;
import com.formbuilder.dto.FormRequest;
import com.formbuilder.exception.BadRequestException;
import com.formbuilder.exception.ResourceNotFoundException;
import com.formbuilder.model.Form;
import com.formbuilder.model.FormField;
import com.formbuilder.repository.FormFieldRepository;
import com.formbuilder.repository.FormRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FormService {

    private final FormRepository formRepository;
    private final FormFieldRepository formFieldRepository;

    @Transactional
    public Form createForm(FormRequest request) {
        if (formRepository.existsByName(request.getName())) {
            throw new BadRequestException(
                    "A form with name '" + request.getName() + "' already exists. Please use a different name."
            );
        }

        Form form = Form.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isActive(true)
                .build();

        Form savedForm = formRepository.save(form);
        System.out.println("[FormService] Created new form: id=" + savedForm.getId() + ", name=" + savedForm.getName());
        return savedForm;
    }

    @Transactional(readOnly = true)
    public List<Form> getAllForms() {
        return formRepository.findByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public Form getFormById(Long id) {
        return formRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Form", "id", id));
    }

    @Transactional
    public Form updateForm(Long id, FormRequest request) {
        Form existingForm = formRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Form", "id", id));

        if (!existingForm.getName().equals(request.getName())
                && formRepository.existsByName(request.getName())) {
            throw new BadRequestException(
                    "A form with name '" + request.getName() + "' already exists."
            );
        }

        existingForm.setName(request.getName());
        existingForm.setDescription(request.getDescription());

        return formRepository.save(existingForm);
    }

    @Transactional
    public void deleteForm(Long id) {
        Form form = formRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Form", "id", id));

        form.setIsActive(false);
        formRepository.save(form);
        System.out.println("[FormService] Soft-deleted form id=" + id);
    }

    @Transactional
    public FormField addFieldToForm(Long formId, FormFieldRequest request) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("Form", "id", formId));

        if ((request.getFieldType().name().equals("DROPDOWN") || request.getFieldType().name().equals("RADIO"))
                && (request.getOptions() == null || request.getOptions().isBlank())) {
            throw new BadRequestException(
                    "DROPDOWN and RADIO field types require 'options'. " +
                    "Provide options as comma-separated values. Example: 'Option1,Option2,Option3'"
            );
        }

        FormField field = FormField.builder()
                .form(form)
                .fieldLabel(request.getFieldLabel())
                .fieldType(request.getFieldType())
                .isRequired(request.getIsRequired() != null ? request.getIsRequired() : false)
                .options(request.getOptions())
                .fieldOrder(request.getFieldOrder() != null ? request.getFieldOrder() : 0)
                .placeholder(request.getPlaceholder())
                .build();

        FormField savedField = formFieldRepository.save(field);
        System.out.println("[FormService] Added field '" + savedField.getFieldLabel()
                + "' to form id=" + formId);
        return savedField;
    }

    @Transactional(readOnly = true)
    public List<FormField> getFormFields(Long formId) {
        if (!formRepository.existsById(formId)) {
            throw new ResourceNotFoundException("Form", "id", formId);
        }
        return formFieldRepository.findByFormIdOrderByFieldOrderAsc(formId);
    }

    @Transactional
    public void deleteField(Long formId, Long fieldId) {
        if (!formRepository.existsById(formId)) {
            throw new ResourceNotFoundException("Form", "id", formId);
        }

        FormField field = formFieldRepository.findById(fieldId)
                .orElseThrow(() -> new ResourceNotFoundException("FormField", "id", fieldId));

        if (!field.getForm().getId().equals(formId)) {
            throw new BadRequestException(
                    "Field with id " + fieldId + " does not belong to form with id " + formId
            );
        }

        formFieldRepository.deleteById(fieldId);
        System.out.println("[FormService] Deleted field id=" + fieldId + " from form id=" + formId);
    }
}
