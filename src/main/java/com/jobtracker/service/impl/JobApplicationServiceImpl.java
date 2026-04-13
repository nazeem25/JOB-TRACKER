package com.jobtracker.service.impl;

import com.jobtracker.dto.request.JobApplicationRequest;
import com.jobtracker.dto.response.InterviewResponse;
import com.jobtracker.dto.response.JobApplicationResponse;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.entity.JobApplication.ApplicationStatus;
import com.jobtracker.entity.User;
import com.jobtracker.exception.AppExceptions;
import com.jobtracker.repository.JobApplicationRepository;
import com.jobtracker.repository.UserRepository;
import com.jobtracker.service.JobApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobApplicationServiceImpl implements JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public JobApplicationResponse create(JobApplicationRequest request, String email) {
        User user = getUser(email);

        JobApplication application = JobApplication.builder()
                .companyName(request.getCompanyName())
                .jobTitle(request.getJobTitle())
                .jobDescription(request.getJobDescription())
                .jobUrl(request.getJobUrl())
                .domain(request.getDomain())
                .status(request.getStatus() != null ? request.getStatus() : ApplicationStatus.APPLIED)
                .appliedDate(request.getAppliedDate())
                .followUpDate(request.getFollowUpDate())
                .notes(request.getNotes())
                .location(request.getLocation())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .user(user)
                .build();

        applicationRepository.save(application);
        log.info("Job application created: {} at {}", request.getJobTitle(), request.getCompanyName());
        return mapToResponse(application, false);
    }

    @Override
    @Transactional(readOnly = true)
    public JobApplicationResponse getById(Long id, String email) {
        User user = getUser(email);
        JobApplication application = applicationRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Job Application", id));
        return mapToResponse(application, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobApplicationResponse> getAll(String email, ApplicationStatus status,
                                                String domain, String keyword, Pageable pageable) {
        User user = getUser(email);

        // Keyword search takes priority
        if (StringUtils.hasText(keyword)) {
            return applicationRepository
                    .searchByKeyword(user.getId(), keyword.trim(), pageable)
                    .map(a -> mapToResponse(a, false));
        }

        // Dynamic filtering with Specifications
        Specification<JobApplication> spec = Specification
                .where(hasUser(user.getId()))
                .and(hasStatus(status))
                .and(hasDomain(domain));

        return applicationRepository.findAll(spec, pageable)
                .map(a -> mapToResponse(a, false));
    }

    @Override
    @Transactional
    public JobApplicationResponse update(Long id, JobApplicationRequest request, String email) {
        User user = getUser(email);
        JobApplication application = applicationRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Job Application", id));

        application.setCompanyName(request.getCompanyName());
        application.setJobTitle(request.getJobTitle());
        application.setJobDescription(request.getJobDescription());
        application.setJobUrl(request.getJobUrl());
        application.setDomain(request.getDomain());
        if (request.getStatus() != null) application.setStatus(request.getStatus());
        application.setAppliedDate(request.getAppliedDate());
        application.setFollowUpDate(request.getFollowUpDate());
        application.setNotes(request.getNotes());
        application.setLocation(request.getLocation());
        application.setSalaryMin(request.getSalaryMin());
        application.setSalaryMax(request.getSalaryMax());

        return mapToResponse(applicationRepository.save(application), false);
    }

    @Override
    @Transactional
    public JobApplicationResponse updateStatus(Long id, ApplicationStatus status, String email) {
        User user = getUser(email);
        JobApplication application = applicationRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Job Application", id));

        application.setStatus(status);
        log.info("Application {} status updated to {}", id, status);
        return mapToResponse(applicationRepository.save(application), false);
    }

    @Override
    @Transactional
    public void delete(Long id, String email) {
        User user = getUser(email);
        JobApplication application = applicationRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Job Application", id));
        applicationRepository.delete(application);
        log.info("Application {} deleted by {}", id, email);
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("User not found: " + email));
    }

    private JobApplicationResponse mapToResponse(JobApplication a, boolean includeInterviews) {
        var builder = JobApplicationResponse.builder()
                .id(a.getId())
                .companyName(a.getCompanyName())
                .jobTitle(a.getJobTitle())
                .jobDescription(a.getJobDescription())
                .jobUrl(a.getJobUrl())
                .domain(a.getDomain())
                .status(a.getStatus())
                .appliedDate(a.getAppliedDate())
                .followUpDate(a.getFollowUpDate())
                .notes(a.getNotes())
                .location(a.getLocation())
                .salaryMin(a.getSalaryMin())
                .salaryMax(a.getSalaryMax())
                .totalInterviews(a.getInterviews().size())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt());

        if (includeInterviews) {
            builder.interviews(a.getInterviews().stream()
                    .map(i -> InterviewResponse.builder()
                            .id(i.getId())
                            .round(i.getRound())
                            .scheduledAt(i.getScheduledAt())
                            .mode(i.getMode())
                            .notes(i.getNotes())
                            .result(i.getResult())
                            .feedback(i.getFeedback())
                            .applicationId(a.getId())
                            .createdAt(i.getCreatedAt())
                            .build())
                    .collect(Collectors.toList()));
        }

        return builder.build();
    }

    // ─── JPA Specifications (Dynamic Filters) ───────────────────────────────────

    private Specification<JobApplication> hasUser(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    private Specification<JobApplication> hasStatus(ApplicationStatus status) {
        return (root, query, cb) ->
                status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    private Specification<JobApplication> hasDomain(String domain) {
        return (root, query, cb) ->
                !StringUtils.hasText(domain) ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("domain")), domain.toLowerCase());
    }
}
