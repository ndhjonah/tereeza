package com.tereeza.repository;

import com.tereeza.model.CaseStatus;
import com.tereeza.model.IssueCase;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IssueCaseRepository extends JpaRepository<IssueCase, Long> {
    @Query(value = """
            select c.* from issue_case c
            where c.problem_type_id = :typeId
              and c.status not in ('FIXED', 'NOT_ACCEPTED')
              and c.created_at >= :since
              and c.latitude  between :minLat and :maxLat
              and c.longitude between :minLng and :maxLng
              and 2 * 6371000 * asin(least(1.0, sqrt(
                    power(sin(radians(c.latitude - :lat) / 2), 2)
                  + cos(radians(:lat)) * cos(radians(c.latitude))
                    * power(sin(radians(c.longitude - :lng) / 2), 2)))) <= :radius
            order by c.created_at
            limit 1
            """, nativeQuery = true)
    Optional<IssueCase> findOpenNear(@Param("typeId") long typeId,
                                     @Param("since") Instant since,
                                     @Param("lat") double lat,
                                     @Param("lng") double lng,
                                     @Param("minLat") double minLat,
                                     @Param("maxLat") double maxLat,
                                     @Param("minLng") double minLng,
                                     @Param("maxLng") double maxLng,
                                     @Param("radius") double radius);

    @Modifying
    @Query("update IssueCase c set c.reportCount = c.reportCount + 1, c.updatedAt = :now where c.id = :id")
    void registerRepeat(@Param("id") long id, @Param("now") Instant now);

    @Query("""
            select c from IssueCase c
            join fetch c.problemType join fetch c.district
            where c.agencyId = :agencyId and c.id < :beforeId
            order by c.id desc
            """)
    List<IssueCase> pageForAgency(@Param("agencyId") long agencyId,
                                  @Param("beforeId") long beforeId,
                                  Pageable pageable);

    @Query("""
            select c from IssueCase c
            join fetch c.problemType join fetch c.district
            where c.agencyId = :agencyId and c.status = :status and c.id < :beforeId
            order by c.id desc
            """)
    List<IssueCase> pageForAgencyByStatus(@Param("agencyId") long agencyId,
                                          @Param("status") CaseStatus status,
                                          @Param("beforeId") long beforeId,
                                          Pageable pageable);

    Optional<IssueCase> findByIdAndAgencyId(Long id, Long agencyId);

    @Query("""
            select c from IssueCase c
            join fetch c.problemType join fetch c.district
            where c.agencyId = :agencyId and c.assigneeId = :assigneeId and c.id < :beforeId
            order by c.id desc
            """)
    List<IssueCase> pageForAssignee(@Param("agencyId") long agencyId,
                                    @Param("assigneeId") long assigneeId,
                                    @Param("beforeId") long beforeId,
                                    Pageable pageable);

    @Query("""
            select c from IssueCase c
            join fetch c.problemType join fetch c.district
            where c.agencyId = :agencyId and c.assigneeId = :assigneeId
              and c.status = :status and c.id < :beforeId
            order by c.id desc
            """)
    List<IssueCase> pageForAssigneeByStatus(@Param("agencyId") long agencyId,
                                            @Param("assigneeId") long assigneeId,
                                            @Param("status") CaseStatus status,
                                            @Param("beforeId") long beforeId,
                                            Pageable pageable);
}
