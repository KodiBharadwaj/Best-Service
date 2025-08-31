package com.bestservice.apigateway.repository;

import com.bestservice.apigateway.domain.UserAuthModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface UserAuthRepository extends JpaRepository<UserAuthModel, Long> {
    @Query("select u from UserAuthModel u where u.username = :email")
    UserAuthModel getUserDetailsByUsername(String email);
}
