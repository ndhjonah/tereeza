package com.tereeza.repository;

import com.tereeza.model.Agency;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgencyRepository extends JpaRepository<Agency, Long> {

    List<Agency> findAllByOrderByName();

    boolean existsByCodeIgnoreCase(String code);
}
