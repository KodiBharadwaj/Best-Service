package com.bestservice.apigateway.repository;

import com.bestservice.apigateway.domain.UserProfileModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfileModel, Long> {
}
