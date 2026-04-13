package com.jobtracker.controller;

import com.jobtracker.dto.request.InterviewRequest;
import com.jobtracker.dto.response.ApiResponse;
import com.jobtracker.dto.response.InterviewResponse;
import com.jobtracker.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications/{applicationId}/interviews")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Interviews", description = "Manage interview rounds for a job application")
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping
    @Operation(summary = "Add an interview round to an application")
    public ResponseEntity<ApiResponse<InterviewResponse>> addInterview(
            @PathVariable Long applicationId,
            @Valid @RequestBody InterviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        InterviewResponse response = interviewService.addInterview(
                applicationId, request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Interview added", response));
    }

    @GetMapping
    @Operation(summary = "Get all interview rounds for an application")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> getInterviews(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<InterviewResponse> interviews = interviewService.getInterviewsByApplication(
                applicationId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(interviews));
    }

    @PutMapping("/{interviewId}")
    @Operation(summary = "Update an interview round")
    public ResponseEntity<ApiResponse<InterviewResponse>> updateInterview(
            @PathVariable Long applicationId,
            @PathVariable Long interviewId,
            @Valid @RequestBody InterviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        InterviewResponse response = interviewService.updateInterview(
                applicationId, interviewId, request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Interview updated", response));
    }

    @DeleteMapping("/{interviewId}")
    @Operation(summary = "Delete an interview round")
    public ResponseEntity<ApiResponse<Void>> deleteInterview(
            @PathVariable Long applicationId,
            @PathVariable Long interviewId,
            @AuthenticationPrincipal UserDetails userDetails) {
        interviewService.deleteInterview(applicationId, interviewId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Interview deleted", null));
    }
}
