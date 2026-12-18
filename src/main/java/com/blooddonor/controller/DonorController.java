package com.blooddonor.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blooddonor.dto.DonorSearchResponse;
import com.blooddonor.entity.Donor;
import com.blooddonor.service.DonorService;

@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @PostMapping
    public Donor registerDonor(@RequestBody Donor donor) {
        donor.setUserId(1);
        return donorService.registerDonor(donor);
    }

    @GetMapping
    public List<DonorSearchResponse> getAllDonors() {

        return donorService.getAllDonors()
                .stream()
                .map(d -> {

                    boolean canShareLocation =
                            Boolean.TRUE.equals(d.getLocationConsent())
                            && d.getLatitude() != null
                            && d.getLongitude() != null;

                    return new DonorSearchResponse(
                            d.getDonorId(),
                            d.getName(),
                            d.getBloodGroup(),
                            d.getCity(),
                            d.getState(),
                            d.getAvailability(),
                            canShareLocation,
                            canShareLocation ? d.getLatitude() : null,
                            canShareLocation ? d.getLongitude() : null
                    );
                })
                .toList();
    }
}