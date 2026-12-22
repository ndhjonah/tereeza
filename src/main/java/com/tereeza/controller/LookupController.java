package com.tereeza.controller;

import com.tereeza.dto.response.LookupResponse;
import com.tereeza.service.LookupService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/lookups")
class LookupController {

    private final LookupService lookups;

    LookupController(LookupService lookups) {
        this.lookups = lookups;
    }

    @GetMapping
    LookupResponse lookups() {
        return lookups.load();
    }
}
