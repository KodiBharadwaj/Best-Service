package com.bestservice.apigateway.service.jwtservice;

import com.bestservice.apigateway.domain.UserAuthModel;
import com.bestservice.apigateway.service.jwtservice.dto.JwtToken;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {

    JwtToken generateToken(UserAuthModel user);

    String extractUserName(String token);

    boolean validateToken(String token, UserDetails userDetails);
}
