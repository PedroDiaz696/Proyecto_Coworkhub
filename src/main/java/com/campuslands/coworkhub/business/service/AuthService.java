package com.campuslands.coworkhub.business.service;

import com.campuslands.coworkhub.presentation.dto.request.LoginRequest;
import com.campuslands.coworkhub.presentation.dto.response.LoginResponse;
import com.campuslands.coworkhub.presentation.dto.response.ProfileResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    ProfileResponse profile(String username);
}
