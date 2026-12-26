package com.tereeza.service;

import com.tereeza.dto.request.AgencyRequest;
import com.tereeza.dto.request.AgencyUpdateRequest;
import com.tereeza.dto.request.DistrictRequest;
import com.tereeza.dto.request.ProblemTypeRequest;
import com.tereeza.dto.request.ProblemTypeUpdateRequest;
import com.tereeza.dto.response.AgencyResponse;
import com.tereeza.dto.response.DistrictResponse;
import com.tereeza.dto.response.ProblemTypeResponse;
import com.tereeza.exception.ConflictException;
import com.tereeza.exception.FieldValidationException;
import com.tereeza.exception.NotFoundException;
import com.tereeza.model.Agency;
import com.tereeza.model.District;
import com.tereeza.model.ProblemType;
import com.tereeza.repository.AgencyRepository;
import com.tereeza.repository.DistrictRepository;
import com.tereeza.repository.ProblemTypeRepository;
import com.tereeza.util.TextCleaner;
import java.util.List;
import java.util.Locale;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferenceAdminService {

    private final AgencyRepository agencies;
    private final ProblemTypeRepository problemTypes;
    private final DistrictRepository districts;

    ReferenceAdminService(AgencyRepository agencies, ProblemTypeRepository problemTypes,
                          DistrictRepository districts) {
        this.agencies = agencies;
        this.problemTypes = problemTypes;
        this.districts = districts;
    }

    @Transactional(readOnly = true)
    public List<AgencyResponse> listAgencies() {
        return agencies.findAllByOrderByName().stream().map(AgencyResponse::of).toList();
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public AgencyResponse createAgency(AgencyRequest request) {
        String code = request.code().strip().toUpperCase(Locale.ROOT);
        requireCodeFormat(code);
        if (agencies.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("An agency with that code already exists.");
        }
        Agency agency = new Agency();
        agency.setCode(code);
        agency.setName(TextCleaner.clean(request.name()));
        agency.setRewardAmountUgx(request.rewardAmountUgx());
        return AgencyResponse.of(agencies.save(agency));
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public AgencyResponse updateAgency(long id, AgencyUpdateRequest request) {
        Agency agency = requireAgency(id);
        agency.setName(TextCleaner.clean(request.name()));
        agency.setRewardAmountUgx(request.rewardAmountUgx());
        return AgencyResponse.of(agency);
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public AgencyResponse setAgencyActive(long id, boolean active) {
        Agency agency = requireAgency(id);
        agency.setActive(active);
        return AgencyResponse.of(agency);
    }

    @Transactional(readOnly = true)
    public List<ProblemTypeResponse> listProblemTypes() {
        return problemTypes.findAllByOrderByLabel().stream().map(ProblemTypeResponse::of).toList();
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public ProblemTypeResponse createProblemType(ProblemTypeRequest request) {
        String code = request.code().strip().toUpperCase(Locale.ROOT);
        requireCodeFormat(code);
        if (problemTypes.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("A problem type with that code already exists.");
        }
        if (!agencies.existsById(request.agencyId())) {
            throw new FieldValidationException("agencyId", "Choose an existing agency");
        }
        ProblemType type = new ProblemType();
        type.setCode(code);
        type.setLabel(TextCleaner.clean(request.label()));
        type.setUrgent(request.urgent());
        type.setAgencyId(request.agencyId());
        return ProblemTypeResponse.of(problemTypes.save(type));
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public ProblemTypeResponse updateProblemType(long id, ProblemTypeUpdateRequest request) {
        ProblemType type = requireProblemType(id);
        type.setLabel(TextCleaner.clean(request.label()));
        type.setUrgent(request.urgent());
        return ProblemTypeResponse.of(type);
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public ProblemTypeResponse setProblemTypeActive(long id, boolean active) {
        ProblemType type = requireProblemType(id);
        type.setActive(active);
        return ProblemTypeResponse.of(type);
    }

    @Transactional(readOnly = true)
    public List<DistrictResponse> listDistricts() {
        return districts.findAllByOrderByName().stream().map(DistrictResponse::of).toList();
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public DistrictResponse createDistrict(DistrictRequest request) {
        String name = TextCleaner.clean(request.name());
        if (name == null) {
            throw new FieldValidationException("name", "Enter a district name");
        }
        if (districts.existsByNameIgnoreCase(name)) {
            throw new ConflictException("A district with that name already exists.");
        }
        District district = new District();
        district.setName(name);
        district.setLatitude(request.latitude());
        district.setLongitude(request.longitude());
        return DistrictResponse.of(districts.save(district));
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public DistrictResponse updateDistrict(long id, DistrictRequest request) {
        District district = requireDistrict(id);
        String name = TextCleaner.clean(request.name());
        if (name == null) {
            throw new FieldValidationException("name", "Enter a district name");
        }
        if (districts.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("A district with that name already exists.");
        }
        district.setName(name);
        district.setLatitude(request.latitude());
        district.setLongitude(request.longitude());
        return DistrictResponse.of(district);
    }

    @CacheEvict(value = "lookups", allEntries = true)
    @Transactional
    public DistrictResponse setDistrictActive(long id, boolean active) {
        District district = requireDistrict(id);
        district.setActive(active);
        return DistrictResponse.of(district);
    }

    private static void requireCodeFormat(String code) {
        for (char c : code.toCharArray()) {
            boolean allowed = (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
            if (!allowed) {
                throw new FieldValidationException("code", "Use only capital letters, digits and underscores");
            }
        }
    }

    private Agency requireAgency(long id) {
        return agencies.findById(id).orElseThrow(() -> new NotFoundException("Agency not found."));
    }

    private ProblemType requireProblemType(long id) {
        return problemTypes.findById(id).orElseThrow(() -> new NotFoundException("Problem type not found."));
    }

    private District requireDistrict(long id) {
        return districts.findById(id).orElseThrow(() -> new NotFoundException("District not found."));
    }
}
