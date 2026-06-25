package com.formbuilder.repository;

import com.formbuilder.model.FormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormFieldRepository extends JpaRepository<FormField, Long> {

    List<FormField> findByFormIdOrderByFieldOrderAsc(Long formId);

    void deleteByFormId(Long formId);

    long countByFormId(Long formId);
}
