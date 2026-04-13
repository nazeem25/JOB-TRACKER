package com.jobtracker.controller;

import com.jobtracker.dto.response.AnalyticsResponse;
import com.jobtracker.dto.response.ApiResponse;
import com.jobtracker.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Analytics", description = "Dashboard metrics, domain success rates, reminders")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(
            summary = "Get full analytics dashboard",
            description = """
                    Returns:
                    - Total & monthly application counts
                    - Status breakdown (Applied, Rejected, Offer, etc.)
                    - Domain-wise success rates
                    - Upcoming interviews
                    - Pending follow-up reminders
                    - Overall offer rate (%)
                    """
    )
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        AnalyticsResponse response = analyticsService.getDashboard(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
