package com.jobtracker.dto.request;

import com.jobtracker.entity.JobApplication.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class JobApplicationRequest {

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String jobDescription;

    private String jobUrl;

    @NotBlank(message = "Domain is required (e.g. FinTech, Healthcare)")
    private String domain;

    private ApplicationStatus status;

    @NotNull(message = "Applied date is required")
    private LocalDate appliedDate;

    private LocalDate followUpDate;

    private String notes;

    private String location;

    private Integer salaryMin;

    private Integer salaryMax;
}
