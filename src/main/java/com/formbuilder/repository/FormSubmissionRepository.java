package com.formbuilder.repository;

import com.formbuilder.enums.SubmissionStatus;
import com.formbuilder.model.FormSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormSubmissionRepository extends JpaRepository<FormSubmission, Long> {

    List<FormSubmission> findByFormId(Long formId);

    List<FormSubmission> findBySubmittedBy(String submittedBy);

    List<FormSubmission> findByStatus(SubmissionStatus status);

    List<FormSubmission> findByFormIdAndStatus(Long formId, SubmissionStatus status);
}
