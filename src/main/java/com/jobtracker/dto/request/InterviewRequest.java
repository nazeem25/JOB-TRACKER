package com.jobtracker.dto.request;

import com.jobtracker.entity.Interview.InterviewMode;
import com.jobtracker.entity.Interview.InterviewResult;
import com.jobtracker.entity.Interview.InterviewRound;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewRequest {

    @NotNull(message = "Interview round is required")
    private InterviewRound round;

    @NotNull(message = "Scheduled time is required")
    private LocalDateTime scheduledAt;

    private InterviewMode mode;

    private String notes;

    private InterviewResult result;

    private String feedback;
}
