package com.jobtracker.service;

import com.jobtracker.dto.request.InterviewRequest;
import com.jobtracker.dto.response.InterviewResponse;

import java.util.List;

public interface InterviewService {

    InterviewResponse addInterview(Long applicationId, InterviewRequest request, String email);

    List<InterviewResponse> getInterviewsByApplication(Long applicationId, String email);

    InterviewResponse updateInterview(Long applicationId, Long interviewId,
                                      InterviewRequest request, String email);

    void deleteInterview(Long applicationId, Long interviewId, String email);
}
