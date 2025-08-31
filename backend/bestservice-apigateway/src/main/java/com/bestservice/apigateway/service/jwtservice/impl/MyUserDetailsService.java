package com.bestservice.apigateway.service.jwtservice.impl;

import com.bestservice.apigateway.domain.UserAuthModel;
import com.bestservice.apigateway.domain.UserPrincipal;
import com.bestservice.apigateway.repository.UserAuthRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MyUserDetailsService implements UserDetailsService {

    private final UserAuthRepository userAuthRepository;

    public MyUserDetailsService(UserAuthRepository userAuthRepository){
        this.userAuthRepository = userAuthRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAuthModel userAuthModel = userAuthRepository.getUserDetailsByUsername(username);
        if (userAuthModel == null) {
            throw new UsernameNotFoundException("User not found");
        } else {
            return new UserPrincipal(userAuthModel);
        }
    }
}
