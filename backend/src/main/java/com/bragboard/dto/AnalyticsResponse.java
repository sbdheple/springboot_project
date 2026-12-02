package com.bragboard.dto;

import java.util.List;

public record AnalyticsResponse(
        long totalShoutouts,
        long shoutoutsLast30Days,
        long activeContributors,
        double averageReactionsPerShoutout,
        List<RecognitionCount> topRecognized,
        List<DepartmentCount> departmentCounts) {
}
