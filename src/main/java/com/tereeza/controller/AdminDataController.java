package com.tereeza.controller;

import com.tereeza.dto.request.AgencyRequest;
import com.tereeza.dto.request.AgencyUpdateRequest;
import com.tereeza.dto.request.DistrictRequest;
import com.tereeza.dto.request.ProblemTypeRequest;
import com.tereeza.dto.request.ProblemTypeUpdateRequest;
import com.tereeza.dto.request.StatusRequest;
import com.tereeza.dto.response.AgencyResponse;
import com.tereeza.dto.response.DistrictResponse;
import com.tereeza.dto.response.ProblemTypeResponse;
import com.tereeza.service.ReferenceAdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
class AdminDataController {

    private final ReferenceAdminService service;

    AdminDataController(ReferenceAdminService service) {
        this.service = service;
    }

    @GetMapping("/agencies")
    List<AgencyResponse> agencies() {
        return service.listAgencies();
    }

    @PostMapping("/agencies")
    @ResponseStatus(HttpStatus.CREATED)
    AgencyResponse createAgency(@Valid @RequestBody AgencyRequest request) {
        return service.createAgency(request);
    }

    @PutMapping("/agencies/{id}")
    AgencyResponse updateAgency(@PathVariable long id, @Valid @RequestBody AgencyUpdateRequest request) {
        return service.updateAgency(id, request);
    }

    @PatchMapping("/agencies/{id}/status")
    AgencyResponse agencyStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        return service.setAgencyActive(id, request.active());
    }

    @GetMapping("/problem-types")
    List<ProblemTypeResponse> problemTypes() {
        return service.listProblemTypes();
    }

    @PostMapping("/problem-types")
    @ResponseStatus(HttpStatus.CREATED)
    ProblemTypeResponse createProblemType(@Valid @RequestBody ProblemTypeRequest request) {
        return service.createProblemType(request);
    }

    @PutMapping("/problem-types/{id}")
    ProblemTypeResponse updateProblemType(@PathVariable long id,
                                          @Valid @RequestBody ProblemTypeUpdateRequest request) {
        return service.updateProblemType(id, request);
    }

    @PatchMapping("/problem-types/{id}/status")
    ProblemTypeResponse problemTypeStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        return service.setProblemTypeActive(id, request.active());
    }

    @GetMapping("/districts")
    List<DistrictResponse> districts() {
        return service.listDistricts();
    }

    @PostMapping("/districts")
    @ResponseStatus(HttpStatus.CREATED)
    DistrictResponse createDistrict(@Valid @RequestBody DistrictRequest request) {
        return service.createDistrict(request);
    }

    @PutMapping("/districts/{id}")
    DistrictResponse updateDistrict(@PathVariable long id, @Valid @RequestBody DistrictRequest request) {
        return service.updateDistrict(id, request);
    }

    @PatchMapping("/districts/{id}/status")
    DistrictResponse districtStatus(@PathVariable long id, @RequestBody StatusRequest request) {
        return service.setDistrictActive(id, request.active());
    }
}
