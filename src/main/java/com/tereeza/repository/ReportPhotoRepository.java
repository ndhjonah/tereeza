package com.tereeza.repository;

import com.tereeza.model.ReportPhoto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportPhotoRepository extends JpaRepository<ReportPhoto, Long> {

    @Query("""
            select p.id from ReportPhoto p
            where p.reportId in (select r.id from Report r where r.issueCase.id = :caseId)
            order by p.id
            """)
    List<Long> idsForCase(@Param("caseId") long caseId);

    @Query("""
            select p from ReportPhoto p
            where p.id = :photoId
              and p.reportId in (select r.id from Report r where r.issueCase.id = :caseId)
            """)
    Optional<ReportPhoto> findForCase(@Param("caseId") long caseId, @Param("photoId") long photoId);
}