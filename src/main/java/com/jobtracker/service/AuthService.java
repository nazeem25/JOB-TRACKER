package com.jobtracker.service;

import com.jobtracker.dto.request.AuthRequest;
import com.jobtracker.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(AuthRequest.Register request);
    AuthResponse login(AuthRequest.Login request);
}
