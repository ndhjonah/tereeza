package com.tereeza.service;

import com.tereeza.dto.response.AgencyInfo;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
public class AgencyDirectory {

    private final JdbcClient jdbc;

    AgencyDirectory(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<AgencyInfo> find(Long agencyId) {
        if (agencyId == null) {
            return Optional.empty();
        }
        return jdbc.sql("select code, name from agency where id = :id")
                .param("id", agencyId)
                .query((rs, row) -> new AgencyInfo(rs.getString("code"), rs.getString("name")))
                .optional();
    }
}
