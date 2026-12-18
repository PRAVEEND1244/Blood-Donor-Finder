package com.blooddonor.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blooddonor.entity.FcmToken;

public interface FcmTokenRepository
        extends JpaRepository<FcmToken, Integer> {

    Optional<FcmToken> findByFcmToken(String fcmToken);
    List<FcmToken> findByUserId(Integer userId);
}