package com.jobtracker.dto.response;

import com.jobtracker.entity.JobApplication.ApplicationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class JobApplicationResponse {

    private Long id;
    private String companyName;
    private String jobTitle;
    private String jobDescription;
    private String jobUrl;
    private String domain;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private LocalDate followUpDate;
    private String notes;
    private String location;
    private Integer salaryMin;
    private Integer salaryMax;
    private int totalInterviews;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<InterviewResponse> interviews;
}
