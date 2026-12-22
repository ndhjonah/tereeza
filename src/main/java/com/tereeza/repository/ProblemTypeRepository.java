package com.tereeza.repository;

import com.tereeza.model.ProblemType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemTypeRepository extends JpaRepository<ProblemType, Long> {

    Optional<ProblemType> findByCodeAndActiveTrue(String code);

    List<ProblemType> findByActiveTrueOrderByLabel();
}
