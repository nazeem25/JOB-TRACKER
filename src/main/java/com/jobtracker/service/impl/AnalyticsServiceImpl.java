package com.jobtracker.service.impl;

import com.jobtracker.dto.response.AnalyticsResponse;
import com.jobtracker.dto.response.AnalyticsResponse.DomainStat;
import com.jobtracker.dto.response.InterviewResponse;
import com.jobtracker.dto.response.JobApplicationResponse;
import com.jobtracker.entity.User;
import com.jobtracker.exception.AppExceptions;
import com.jobtracker.repository.InterviewRepository;
import com.jobtracker.repository.JobApplicationRepository;
import com.jobtracker.repository.UserRepository;
import com.jobtracker.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final JobApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public AnalyticsResponse getDashboard(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("User: " + email));

        Long userId = user.getId();

        // ── Status Breakdown ───────────────────────────────────────────────────
        List<Object[]> statusRows = applicationRepository.countByStatusForUser(userId);
        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        long totalApplications = 0;
        for (Object[] row : statusRows) {
            String status = row[0].toString();
            Long count = (Long) row[1];
            statusBreakdown.put(status, count);
            totalApplications += count;
        }

        // ── Domain Analytics ───────────────────────────────────────────────────
        List<Object[]> domainRows = applicationRepository.getDomainAnalyticsForUser(userId);
        List<DomainStat> domainStats = new ArrayList<>();
        long totalOffers = 0;

        for (Object[] row : domainRows) {
            String domain = (String) row[0];
            Long total = (Long) row[1];
            Long offers = (Long) row[2];
            double rate = total > 0 ? (double) offers / total * 100 : 0.0;

            domainStats.add(DomainStat.builder()
                    .domain(domain)
                    .totalApplications(total)
                    .totalOffers(offers)
                    .successRate(Math.round(rate * 10.0) / 10.0)
                    .build());
            totalOffers += offers;
        }

        // Sort domain stats by success rate descending
        domainStats.sort((a, b) -> Double.compare(b.getSuccessRate(), a.getSuccessRate()));

        // ── Upcoming Interviews ────────────────────────────────────────────────
        List<InterviewResponse> upcomingInterviews = interviewRepository
                .findUpcomingInterviews(userId, LocalDateTime.now())
                .stream()
                .limit(5)
                .map(i -> InterviewResponse.builder()
                        .id(i.getId())
                        .round(i.getRound())
                        .scheduledAt(i.getScheduledAt())
                        .mode(i.getMode())
                        .result(i.getResult())
                        .applicationId(i.getJobApplication().getId())
                        .build())
                .collect(Collectors.toList());

        // ── Pending Reminders ──────────────────────────────────────────────────
        List<JobApplicationResponse> pendingReminders = applicationRepository
                .findPendingReminders(userId, LocalDate.now())
                .stream()
                .map(a -> JobApplicationResponse.builder()
                        .id(a.getId())
                        .companyName(a.getCompanyName())
                        .jobTitle(a.getJobTitle())
                        .status(a.getStatus())
                        .followUpDate(a.getFollowUpDate())
                        .domain(a.getDomain())
                        .build())
                .collect(Collectors.toList());

        // ── Other Metrics ──────────────────────────────────────────────────────
        Long appliedThisMonth = applicationRepository.countAppliedThisMonth(userId);
        Long totalInterviews = interviewRepository.countAllInterviewsByUser(userId);

        double overallOfferRate = totalApplications > 0
                ? Math.round((double) totalOffers / totalApplications * 1000.0) / 10.0
                : 0.0;

        return AnalyticsResponse.builder()
                .totalApplications(totalApplications)
                .appliedThisMonth(appliedThisMonth)
                .totalInterviews(totalInterviews)
                .statusBreakdown(statusBreakdown)
                .domainStats(domainStats)
                .upcomingInterviews(upcomingInterviews)
                .pendingReminders(pendingReminders)
                .overallOfferRate(overallOfferRate)
                .build();
    }
}
