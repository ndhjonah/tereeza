package com.tereeza.repository;

import com.tereeza.model.CaseAfterPhoto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseAfterPhotoRepository extends JpaRepository<CaseAfterPhoto, Long>{
    Optional<CaseAfterPhoto> findFirstByCaseIdOrderByIdDesc(Long caseId);

    boolean existsByCaseId(Long caseId);
}
