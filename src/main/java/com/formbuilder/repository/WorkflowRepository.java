package com.formbuilder.repository;

import com.formbuilder.model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    Optional<Workflow> findByFormId(Long formId);

    boolean existsByFormId(Long formId);
}
