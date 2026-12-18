package com.blooddonor.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blooddonor.entity.Donor;

public interface DonorRepository
        extends JpaRepository<Donor, Integer> {

    List<Donor> findByBloodGroupAndCityAndAvailabilityTrue(
            String bloodGroup,
            String city
    );

    List<Donor> findByUserId(Integer userId);
}