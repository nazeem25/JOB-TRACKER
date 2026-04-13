package com.jobtracker.dto.response;

import com.jobtracker.entity.Interview.InterviewMode;
import com.jobtracker.entity.Interview.InterviewResult;
import com.jobtracker.entity.Interview.InterviewRound;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InterviewResponse {
    private Long id;
    private InterviewRound round;
    private LocalDateTime scheduledAt;
    private InterviewMode mode;
    private String notes;
    private InterviewResult result;
    private String feedback;
    private Long applicationId;
    private LocalDateTime createdAt;
}
