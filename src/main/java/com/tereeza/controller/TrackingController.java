package com.tereeza.controller;

import com.tereeza.dto.request.TrackingRequest;
import com.tereeza.dto.response.TrackingView;
import com.tereeza.config.TereezaProperties;
import com.tereeza.service.RateLimiter;
import com.tereeza.service.TrackingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/track")
class TrackingController {
    private final TrackingService trackingService;
    private final RateLimiter rateLimiter;
    private final TereezaProperties.Limits limits;

    TrackingController(TrackingService trackingService, RateLimiter rateLimiter, TereezaProperties properties) {
        this.trackingService = trackingService;
        this.rateLimiter = rateLimiter;
        this.limits = properties.limits();
    }

    @PostMapping
    TrackingView track(@Valid @RequestBody TrackingRequest request, HttpServletRequest http) {
        rateLimiter.hit("track-ip", http.getRemoteAddr(), limits.lookupsPerIpPerHour(), Duration.ofHours(1));
        return trackingService.lookup(request.code());
    }
}
