package com.tereeza.repository;

import com.tereeza.model.ProblemType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProblemTypeRepository extends JpaRepository<ProblemType, Long> {

    @Query("""
            select p from ProblemType p
            where p.code = :code and p.active = true
              and exists (select a.id from Agency a where a.id = p.agencyId and a.active = true)
            """)
    Optional<ProblemType> findByCodeAndActiveTrue(@Param("code") String code);

    @Query("""
            select p from ProblemType p
            where p.active = true
              and exists (select a.id from Agency a where a.id = p.agencyId and a.active = true)
            order by p.label
            """)
    List<ProblemType> findByActiveTrueOrderByLabel();

    List<ProblemType> findAllByOrderByLabel();

    boolean existsByCodeIgnoreCase(String code);
}
