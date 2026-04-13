package com.jobtracker.service;

import com.jobtracker.dto.response.AnalyticsResponse;

public interface AnalyticsService {
    AnalyticsResponse getDashboard(String email);
}
