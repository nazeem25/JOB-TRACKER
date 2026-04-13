package com.jobtracker.service.impl;

import com.jobtracker.dto.request.InterviewRequest;
import com.jobtracker.dto.response.InterviewResponse;
import com.jobtracker.entity.Interview;
import com.jobtracker.entity.Interview.InterviewMode;
import com.jobtracker.entity.Interview.InterviewResult;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.entity.User;
import com.jobtracker.exception.AppExceptions;
import com.jobtracker.repository.InterviewRepository;
import com.jobtracker.repository.JobApplicationRepository;
import com.jobtracker.repository.UserRepository;
import com.jobtracker.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public InterviewResponse addInterview(Long applicationId, InterviewRequest request, String email) {
        JobApplication application = getApplicationForUser(applicationId, email);

        Interview interview = Interview.builder()
                .round(request.getRound())
                .scheduledAt(request.getScheduledAt())
                .mode(request.getMode() != null ? request.getMode() : InterviewMode.VIDEO_CALL)
                .notes(request.getNotes())
                .result(request.getResult() != null ? request.getResult() : InterviewResult.PENDING)
                .feedback(request.getFeedback())
                .jobApplication(application)
                .build();

        // Auto-update application status
        application.setStatus(JobApplication.ApplicationStatus.INTERVIEW_SCHEDULED);
        applicationRepository.save(application);

        return mapToResponse(interviewRepository.save(interview));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviewsByApplication(Long applicationId, String email) {
        getApplicationForUser(applicationId, email); // ownership check
        return interviewRepository.findByJobApplicationId(applicationId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public InterviewResponse updateInterview(Long applicationId, Long interviewId,
                                              InterviewRequest request, String email) {
        getApplicationForUser(applicationId, email); // ownership check

        Interview interview = interviewRepository
                .findByIdAndJobApplicationId(interviewId, applicationId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Interview", interviewId));

        interview.setRound(request.getRound());
        interview.setScheduledAt(request.getScheduledAt());
        if (request.getMode() != null) interview.setMode(request.getMode());
        interview.setNotes(request.getNotes());
        if (request.getResult() != null) interview.setResult(request.getResult());
        interview.setFeedback(request.getFeedback());

        return mapToResponse(interviewRepository.save(interview));
    }

    @Override
    @Transactional
    public void deleteInterview(Long applicationId, Long interviewId, String email) {
        getApplicationForUser(applicationId, email); // ownership check
        Interview interview = interviewRepository
                .findByIdAndJobApplicationId(interviewId, applicationId)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Interview", interviewId));
        interviewRepository.delete(interview);
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private JobApplication getApplicationForUser(Long applicationId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("User: " + email));
        return applicationRepository.findByIdAndUserId(applicationId, user.getId())
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Job Application", applicationId));
    }

    private InterviewResponse mapToResponse(Interview i) {
        return InterviewResponse.builder()
                .id(i.getId())
                .round(i.getRound())
                .scheduledAt(i.getScheduledAt())
                .mode(i.getMode())
                .notes(i.getNotes())
                .result(i.getResult())
                .feedback(i.getFeedback())
                .applicationId(i.getJobApplication().getId())
                .createdAt(i.getCreatedAt())
                .build();
    }
}
