package com.jobtracker.service;

import com.jobtracker.dto.request.JobApplicationRequest;
import com.jobtracker.dto.response.JobApplicationResponse;
import com.jobtracker.entity.JobApplication.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JobApplicationService {

    JobApplicationResponse create(JobApplicationRequest request, String email);

    JobApplicationResponse getById(Long id, String email);

    Page<JobApplicationResponse> getAll(String email, ApplicationStatus status,
                                        String domain, String keyword, Pageable pageable);

    JobApplicationResponse update(Long id, JobApplicationRequest request, String email);

    JobApplicationResponse updateStatus(Long id, ApplicationStatus status, String email);

    void delete(Long id, String email);
}
