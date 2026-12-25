package com.tereeza.repository;

import com.tereeza.model.CaseEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseEventRepository extends JpaRepository<CaseEvent, Long> {
    List<CaseEvent> findByCaseIdOrderByIdAsc(Long caseId);
}
