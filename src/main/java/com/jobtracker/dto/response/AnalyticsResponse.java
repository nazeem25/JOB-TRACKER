package com.jobtracker.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class AnalyticsResponse {

    private Long totalApplications;
    private Long appliedThisMonth;
    private Long totalInterviews;

    // Status breakdown: e.g. {"APPLIED": 5, "REJECTED": 3, "OFFER_RECEIVED": 2}
    private Map<String, Long> statusBreakdown;

    // Domain analytics
    private List<DomainStat> domainStats;

    // Upcoming interviews
    private List<InterviewResponse> upcomingInterviews;

    // Pending reminders
    private List<JobApplicationResponse> pendingReminders;

    // Computed
    private double overallOfferRate; // (offers / total) * 100

    @Data
    @Builder
    public static class DomainStat {
        private String domain;
        private Long totalApplications;
        private Long totalOffers;
        private double successRate; // offers / total * 100
    }
}
