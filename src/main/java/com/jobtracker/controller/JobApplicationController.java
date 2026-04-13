package com.jobtracker.controller;

import com.jobtracker.dto.request.JobApplicationRequest;
import com.jobtracker.dto.response.ApiResponse;
import com.jobtracker.dto.response.JobApplicationResponse;
import com.jobtracker.entity.JobApplication.ApplicationStatus;
import com.jobtracker.service.JobApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Job Applications", description = "CRUD operations for job applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    @PostMapping
    @Operation(summary = "Add a new job application")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> create(
            @Valid @RequestBody JobApplicationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        JobApplicationResponse response = applicationService.create(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application created", response));
    }

    @GetMapping
    @Operation(summary = "Get all applications (paginated, with filters)")
    public ResponseEntity<ApiResponse<Page<JobApplicationResponse>>> getAll(
            @Parameter(description = "Filter by status") @RequestParam(required = false) ApplicationStatus status,
            @Parameter(description = "Filter by domain (e.g. FinTech)") @RequestParam(required = false) String domain,
            @Parameter(description = "Search by company or job title") @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, sort = "appliedDate", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {

        Page<JobApplicationResponse> page = applicationService.getAll(
                userDetails.getUsername(), status, domain, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single application by ID (includes interviews)")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.getById(id, userDetails.getUsername())));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an application")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Application updated",
                applicationService.update(id, request, userDetails.getUsername())));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update only the status of an application")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                applicationService.updateStatus(id, status, userDetails.getUsername())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an application")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        applicationService.delete(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Application deleted", null));
    }
}
