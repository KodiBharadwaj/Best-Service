package com.bestservice.apigateway.service.userauth.impl;

import com.bestservice.apigateway.domain.UserAuthModel;
import com.bestservice.apigateway.domain.UserProfileModel;
import com.bestservice.apigateway.repository.UserAuthRepository;
import com.bestservice.apigateway.repository.UserProfileRepository;
import com.bestservice.apigateway.service.jwtservice.JwtService;
import com.bestservice.apigateway.service.jwtservice.dto.JwtToken;
import com.bestservice.apigateway.service.userauth.UserAuthService;
import com.bestservice.apigateway.service.userauth.dto.request.UserProfile;
import com.bestservice.apigateway.utils.enums.UserRoles;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static com.bestservice.apigateway.utils.StringUtils.userRoleAssociation;

@Service
@Slf4j
public class UserAuthServiceImpl implements UserAuthService {

    private final UserAuthRepository userAuthRepository;
    private final UserProfileRepository userProfileRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public static final String ERROR = "error";
    public static final String USERNAME_PASSWORD_REQUIRED = "Username and password are required";
    public static final String USER_NOT_FOUND = "User not found. Please sign up";
    public static final String ACCOUNT_BLOCKED = "Account Blocked! Please contact admin";
    public static final String ACCOUNT_DELETED = "Account Deleted! Please contact admin";
    public static final String INCORRECT_PASSWORD = "Incorrect password. Please try again";
    public static final String INVALID_CREDENTIALS = "Invalid Credentials Entered";
    public static final String LOGIN_ERROR = "An error occurred during login";

    public UserAuthServiceImpl(UserAuthRepository userAuthRepository,
                               UserProfileRepository userProfileRepository,
                               JwtService jwtService,
                               AuthenticationManager authenticationManager){
        this.userAuthRepository = userAuthRepository;
        this.userProfileRepository = userProfileRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @Transactional
    public JwtToken registerUser(UserProfile userProfile) {
        UserAuthModel getUser = userAuthRepository.getUserDetailsByUsername(userProfile.getUsername());
        if(getUser != null){
            return null;
        }

        UserAuthModel userAuthModel = new UserAuthModel();
        userAuthModel.setUsername(userProfile.getUsername());
        userAuthModel.setPassword(encoder.encode(userProfile.getPassword()));
        userAuthModel.setOtpCount(0);
        userAuthModel.setDeleted(false);
        userAuthModel.setBlocked(false);

        int roleId = 0;
        for(Map.Entry<Integer, String> it: userRoleAssociation.entrySet()){
            if(it.getValue().equalsIgnoreCase(userProfile.getRole())){
                roleId = it.getKey();
            }
        }
        userAuthModel.setRoleId(roleId);
        UserAuthModel user = userAuthRepository.save(userAuthModel);

        if(!userRoleAssociation.get(roleId).equalsIgnoreCase(UserRoles.ADMIN.name())) {
            saveUserProfileDetails(user.getId(), userProfile);
        }
        return jwtService.generateToken(user);
    }

    @Override
    @Transactional
    public ResponseEntity<Map<String, String>> loginUser(UserAuthModel user) {
        Map<String,String> userRoleToken = new HashMap<>();
        try {
            if (user.getUsername() == null || user.getUsername().isEmpty() ||
                    user.getPassword() == null || user.getPassword().isEmpty()) {
                userRoleToken.put(ERROR, USERNAME_PASSWORD_REQUIRED);
                return ResponseEntity.badRequest().body(userRoleToken);
            }

            UserAuthModel existingUser = userAuthRepository.getUserDetailsByUsername(user.getUsername());
            if (existingUser == null) {
                userRoleToken.put(ERROR, USER_NOT_FOUND);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(userRoleToken);
            } else if(existingUser.isBlocked()){
                userRoleToken.put(ERROR, ACCOUNT_BLOCKED);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(userRoleToken);
            } else if(existingUser.isDeleted()){
                userRoleToken.put(ERROR, ACCOUNT_DELETED);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(userRoleToken);
            }

            try {
                Authentication authentication = authenticationManager
                        .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));

                if (authentication.isAuthenticated()) {
                    JwtToken token = jwtService.generateToken(user);
                    userRoleToken.put(userRoleAssociation.get(existingUser.getRoleId()), token.getJwtToken());
                    return ResponseEntity.ok(userRoleToken);
                }
            } catch (BadCredentialsException ex) {
                ex.printStackTrace();
                userRoleToken.put(ERROR, INCORRECT_PASSWORD);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(userRoleToken);
            }

            userRoleToken.put(ERROR, INVALID_CREDENTIALS);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(userRoleToken);
        } catch (Exception e) {
            e.printStackTrace();
            userRoleToken.put(ERROR, LOGIN_ERROR);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(userRoleToken);
        }
    }

    private void saveUserProfileDetails(Long userId, UserProfile userProfile){
        UserProfileModel profile = new UserProfileModel();
        profile.setUserId(userId);
        profile.setName(userProfile.getName());
        profile.setCreatedDate(LocalDateTime.now());
        userProfileRepository.save(profile);
    }
}
