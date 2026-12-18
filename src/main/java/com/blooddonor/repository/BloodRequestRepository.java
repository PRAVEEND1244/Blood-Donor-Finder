package com.blooddonor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.blooddonor.request.BloodRequest;

public interface BloodRequestRepository
        extends JpaRepository<BloodRequest, Integer> {

    List<BloodRequest> findByRequesterIdOrderByDateDesc(Integer requesterId);
}