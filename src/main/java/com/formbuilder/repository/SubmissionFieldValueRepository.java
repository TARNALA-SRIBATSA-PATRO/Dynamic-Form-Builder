package com.formbuilder.repository;

import com.formbuilder.model.SubmissionFieldValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SubmissionFieldValueRepository extends JpaRepository<SubmissionFieldValue, Long> {

    List<SubmissionFieldValue> findBySubmissionId(Long submissionId);

    List<SubmissionFieldValue> findBySubmissionIdAndFieldId(Long submissionId, Long fieldId);

    void deleteBySubmissionId(Long submissionId);
}
