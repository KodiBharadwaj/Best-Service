package com.bestservice.apigateway.controller;

import com.bestservice.apigateway.domain.UserAuthModel;
import com.bestservice.apigateway.service.jwtservice.dto.JwtToken;
import com.bestservice.apigateway.service.userauth.UserAuthService;
import com.bestservice.apigateway.service.userauth.dto.request.UserProfile;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(value = {"http://localhost:3000"})
@RequestMapping("/api/auth/user")
public class UserAuthController {

    private final UserAuthService userAuthService;

    public UserAuthController(UserAuthService userAuthService){
        this.userAuthService = userAuthService;
    }

    @Operation(summary = "Api end point to test")
    @GetMapping("/test")
    public String testFunction(){
        return "method entered";
    }

    @Operation(summary = "Api end point for the user registration for all the roles")
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid UserProfile userProfile) {

        JwtToken token = userAuthService.registerUser(userProfile);
        if(token == null){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("User already exists");
        } else {
            return ResponseEntity.ok(token);
        }
    }

    @Operation(summary = "Api to login")
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@RequestBody UserAuthModel user) {
        return userAuthService.loginUser(user);
    }
}
