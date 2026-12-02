package com.bragboard.controller;

import com.bragboard.dto.AnalyticsResponse;
import com.bragboard.service.AnalyticsService;
import com.bragboard.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AuthService auth;
    private final AnalyticsService analytics;

    public AnalyticsController(AuthService auth, AnalyticsService analytics) {
        this.auth = auth;
        this.analytics = analytics;
    }

    @GetMapping
    public AnalyticsResponse get(@RequestHeader(value = "Authorization", required = false) String authorization) {
        auth.requireProfile(authorization);
        return analytics.getAnalytics();
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public String export(@RequestHeader(value = "Authorization", required = false) String authorization) {
        auth.requireProfile(authorization);
        return analytics.exportCsv();
    }
}
