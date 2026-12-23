package com.tereeza.service;

import com.tereeza.dto.response.LookupResponse;
import com.tereeza.dto.response.LookupResponse.DistrictOption;
import com.tereeza.dto.response.LookupResponse.ProblemTypeOption;
import com.tereeza.repository.DistrictRepository;
import com.tereeza.repository.ProblemTypeRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LookupService {

    private final ProblemTypeRepository problemTypes;
    private final DistrictRepository districts;

    LookupService(ProblemTypeRepository problemTypes, DistrictRepository districts) {
        this.problemTypes = problemTypes;
        this.districts = districts;
    }

    @Cacheable("lookups")
    @Transactional(readOnly = true)
    public LookupResponse load() {
        return new LookupResponse(
                problemTypes.findByActiveTrueOrderByLabel().stream()
                        .map(p -> new ProblemTypeOption(p.getCode(), p.getLabel(), p.isUrgent()))
                        .toList(),
                districts.findByActiveTrueOrderByName().stream()
                        .map(d -> new DistrictOption(d.getId(), d.getName(), d.getLatitude(), d.getLongitude()))
                        .toList());
    }
}
