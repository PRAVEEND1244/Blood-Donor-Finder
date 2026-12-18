package com.blooddonor.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blooddonor.entity.Donor;
import com.blooddonor.entity.DonorResponse;
import com.blooddonor.repository.BloodRequestRepository;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.repository.DonorResponseRepository;
import com.blooddonor.request.BloodRequest;

@Service
public class BloodRequestService {

    private final BloodRequestRepository repository;
    private final DonorRepository donorRepository;
    private final DonorResponseRepository responseRepository;
    private final NotificationService notificationService;

    public BloodRequestService(
            BloodRequestRepository repository,
            DonorRepository donorRepository,
            DonorResponseRepository responseRepository,
            NotificationService notificationService) {

        this.repository = repository;
        this.donorRepository = donorRepository;
        this.responseRepository = responseRepository;
        this.notificationService = notificationService;
    }

    // CREATE BLOOD REQUEST

    @Transactional
    public BloodRequest createRequest(BloodRequest request) {

        request.setStatus("PENDING");
        request.setDate(LocalDate.now());

        BloodRequest savedRequest = repository.save(request);

        List<Donor> donors =
            donorRepository.findByBloodGroupAndCityAndAvailabilityTrue(
                savedRequest.getBloodGroup(),
                savedRequest.getCity()
            );

        for (Donor donor : donors) {

            if (donor.getUserId().equals(savedRequest.getRequesterId())) {
                continue;
            }

            boolean exists = responseRepository
                .findByRequestIdAndDonorUserId(
                    savedRequest.getRequestId(),
                    donor.getUserId()
                )
                .isPresent();

            if (!exists) {

                DonorResponse donorResponse = new DonorResponse();

                donorResponse.setRequestId(savedRequest.getRequestId());
                donorResponse.setDonorUserId(donor.getUserId());
                donorResponse.setStatus("PENDING");

                // NEW: Set 2-hour expiry
                LocalDateTime createdTime = LocalDateTime.now();

                donorResponse.setCreatedAt(createdTime);
                donorResponse.setExpiresAt(createdTime.plusHours(2));

                responseRepository.save(donorResponse);
            }

            notificationService.sendNotification(
                donor.getUserId(),
                savedRequest.getRequestId(),
                savedRequest.getBloodGroup(),
                savedRequest.getCity()
            );
        }

        System.out.println("Matching donors found: " + donors.size());

        return savedRequest;
    }

    // GET ALL REQUESTS

    public List<BloodRequest> getAllRequests() {
        return repository.findAll();
    }

    // GET REQUEST HISTORY

    public List<BloodRequest> getRequesterHistory(Integer requesterId) {
        return repository.findByRequesterIdOrderByDateDesc(requesterId);
    }

    // GET REQUEST BY ID

    public BloodRequest getRequestById(Integer id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Blood request not found")
            );
    }

    // FIND MATCHING DONORS

    public List<Donor> findMatchingDonors(Integer requestId) {

        BloodRequest request = getRequestById(requestId);

        return donorRepository.findByBloodGroupAndCityAndAvailabilityTrue(
            request.getBloodGroup(),
            request.getCity()
        );
    }

    // GET DONOR RESPONSES

    public List<DonorResponse> getDonorResponses(Integer requestId) {

        getRequestById(requestId);

        return responseRepository.findByRequestId(requestId);
    }

    // UPDATE DONOR RESPONSE

    @Transactional
    public DonorResponse updateDonorResponse(
            Integer requestId,
            Integer donorUserId,
            String status) {

        if (!"ACCEPTED".equals(status) &&
            !"REJECTED".equals(status)) {

            throw new IllegalArgumentException(
                "Status must be ACCEPTED or REJECTED"
            );
        }

        getRequestById(requestId);

        DonorResponse donorResponse = responseRepository
            .findByRequestIdAndDonorUserId(requestId, donorUserId)
            .orElseThrow(() ->
                new RuntimeException("Donor response not found")
            );

        if (!"PENDING".equals(donorResponse.getStatus())) {
            throw new IllegalStateException(
                "You have already responded to this request."
            );
        }

        // NEW: Do not allow responding after expiry
        if (donorResponse.getExpiresAt() != null &&
            !donorResponse.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new IllegalStateException(
                "This blood request has expired."
            );
        }

        donorResponse.setStatus(status);
        donorResponse.setRespondedAt(LocalDateTime.now());

        DonorResponse savedResponse =
            responseRepository.save(donorResponse);

        if ("ACCEPTED".equals(status)) {

            BloodRequest request = getRequestById(requestId);

            request.setStatus("ACCEPTED");

            repository.save(request);
        }

        return savedResponse;
    }

    // UPDATE REQUEST STATUS

    @Transactional
    public BloodRequest updateRequestStatus(
            Integer requestId,
            String status) {

        if (!"ACCEPTED".equals(status) &&
            !"REJECTED".equals(status)) {

            throw new IllegalArgumentException(
                "Invalid request status"
            );
        }

        BloodRequest request = getRequestById(requestId);

        request.setStatus(status);

        return repository.save(request);
    }

    // DELETE REQUEST AND ITS DONOR RESPONSES

    @Transactional
    public void deleteRequest(Integer requestId, Integer requesterId) {

        BloodRequest request = getRequestById(requestId);

        if (!request.getRequesterId().equals(requesterId)) {
            throw new IllegalArgumentException(
                "You cannot delete another user's request."
            );
        }

        responseRepository.deleteByRequestId(requestId);

        repository.delete(request);
    }
}