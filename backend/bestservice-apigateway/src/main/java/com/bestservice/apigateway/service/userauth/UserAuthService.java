package com.bestservice.apigateway.service.userauth;

import com.bestservice.apigateway.domain.UserAuthModel;
import com.bestservice.apigateway.service.jwtservice.dto.JwtToken;
import com.bestservice.apigateway.service.userauth.dto.request.UserProfile;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface UserAuthService {
    JwtToken registerUser(UserProfile userProfile);

    ResponseEntity<Map<String, String>> loginUser(UserAuthModel user);
}
