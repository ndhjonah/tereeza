package com.tereeza.repository;

import com.tereeza.model.Report;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findBySubmissionId(UUID submissionId);

    boolean existsByCodeHash(String codeHash);

    List<Report> findByIssueCaseIdOrderById(Long caseId);

    @Query("""
            select r from Report r
            join fetch r.issueCase c
            join fetch c.problemType
            join fetch c.district
            where r.codeHash = :hash
            """)
    Optional<Report> findForTracking(@Param("hash") String hash);
}