package com.blooddonor.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blooddonor.entity.DonorResponse;

public interface DonorResponseRepository
        extends JpaRepository<DonorResponse, Integer> {

    List<DonorResponse> findByRequestId(Integer requestId);

    Optional<DonorResponse> findByRequestIdAndDonorUserId(
            Integer requestId,
            Integer donorUserId
    );

    void deleteByRequestId(Integer requestId);

    // Get only active incoming requests
    List<DonorResponse>
        findByDonorUserIdAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
            Integer donorUserId,
            String status,
            LocalDateTime currentTime
        );
}