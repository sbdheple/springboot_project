package com.bragboard.service;

import com.bragboard.dto.AnalyticsResponse;
import com.bragboard.dto.DepartmentCount;
import com.bragboard.dto.RecognitionCount;
import com.bragboard.entity.Profile;
import com.bragboard.entity.Shoutout;
import com.bragboard.repository.ProfileRepository;
import com.bragboard.repository.ReactionRepository;
import com.bragboard.repository.ShoutoutRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsService {
    private final ProfileRepository profiles;
    private final ShoutoutRepository shoutouts;
    private final ReactionRepository reactions;
    private final ResponseMapper mapper;

    public AnalyticsService(ProfileRepository profiles, ShoutoutRepository shoutouts,
            ReactionRepository reactions, ResponseMapper mapper) {
        this.profiles = profiles;
        this.shoutouts = shoutouts;
        this.reactions = reactions;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics() {
        var posts = shoutouts.findAllByOrderByCreatedAtDesc();
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        Map<Profile, Long> recognition = new HashMap<>();
        Map<String, Long> byDepartment = new HashMap<>();
        Set<Profile> contributors = new HashSet<>();
        profiles.findAll().forEach(profile -> recognition.put(profile, 0L));
        long totalReactions = reactions.count();
        long recentShoutouts = posts.stream().filter(post -> post.getCreatedAt().isAfter(thirtyDaysAgo)).count();
        for (Shoutout post : posts) {
            contributors.add(post.getSender());
            byDepartment.merge(post.getSender().getDepartment(), 1L, Long::sum);
            if (post.getCreatedAt().isAfter(thirtyDaysAgo)) {
                post.getRecipients().forEach(person -> recognition.merge(person, 1L, Long::sum));
            }
        }
        var topRecognized = recognition.entrySet().stream()
                .sorted(Map.Entry.<Profile, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(entry -> entry.getKey().getName()))
                .map(entry -> new RecognitionCount(mapper.toProfile(entry.getKey()), entry.getValue())).toList();
        var departments = byDepartment.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(entry -> new DepartmentCount(entry.getKey(), entry.getValue())).toList();
        double average = posts.isEmpty() ? 0.0 : (double) totalReactions / posts.size();
        return new AnalyticsResponse(posts.size(), recentShoutouts, contributors.size(), average, topRecognized, departments);
    }

    @Transactional(readOnly = true)
    public String exportCsv() {
        AnalyticsResponse report = getAnalytics();
        StringBuilder csv = new StringBuilder("Metric,Value\n")
                .append("Total shout-outs,").append(report.totalShoutouts()).append('\n')
                .append("Active contributors,").append(report.activeContributors()).append('\n')
                .append("Average reactions per shout-out,")
                .append(String.format(java.util.Locale.ROOT, "%.2f", report.averageReactionsPerShoutout())).append('\n')
                .append("\nTop recognized employees,Shout-outs\n");
        report.topRecognized().forEach(item -> csv.append(csvValue(item.person().name())).append(',')
                .append(item.count()).append('\n'));
        csv.append("\nDepartment,Shout-outs\n");
        report.departmentCounts().forEach(item -> csv.append(csvValue(item.department())).append(',')
                .append(item.count()).append('\n'));
        return csv.toString();
    }

    private String csvValue(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
