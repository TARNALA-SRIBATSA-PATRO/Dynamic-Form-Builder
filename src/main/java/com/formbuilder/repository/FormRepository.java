package com.formbuilder.repository;

import com.formbuilder.model.Form;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormRepository extends JpaRepository<Form, Long> {

    List<Form> findByIsActiveTrue();

    List<Form> findByNameContainingIgnoreCase(String keyword);

    boolean existsByName(String name);
}
