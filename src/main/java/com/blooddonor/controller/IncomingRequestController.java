package com.blooddonor.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blooddonor.entity.DonorResponse;
import com.blooddonor.repository.BloodRequestRepository;
import com.blooddonor.repository.DonorResponseRepository;
import com.blooddonor.service.BloodRequestService;
import com.blooddonor.request.BloodRequest;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/incoming-requests")
public class IncomingRequestController {

    private final DonorResponseRepository responseRepository;
    private final BloodRequestRepository requestRepository;
    private final BloodRequestService requestService;

    public IncomingRequestController(
            DonorResponseRepository responseRepository,
            BloodRequestRepository requestRepository,
            BloodRequestService requestService) {

        this.responseRepository = responseRepository;
        this.requestRepository = requestRepository;
        this.requestService = requestService;
    }

    // GET ACTIVE INCOMING REQUESTS

    @GetMapping
    public ResponseEntity<?> getIncomingRequests(HttpSession session) {

        Integer donorUserId =
            (Integer) session.getAttribute("userId");

        if (donorUserId == null) {
            return ResponseEntity.status(401)
                .body(Map.of("message", "Please login first"));
        }

        List<DonorResponse> responses =
            responseRepository
                .findByDonorUserIdAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
                    donorUserId,
                    "PENDING",
                    LocalDateTime.now()
                );

        List<Map<String, Object>> result = new ArrayList<>();

        for (DonorResponse response : responses) {

            BloodRequest request = requestRepository
                .findById(response.getRequestId())
                .orElse(null);

            if (request == null) {
                continue;
            }

            Map<String, Object> details = new LinkedHashMap<>();

            details.put("requestId", request.getRequestId());
            details.put("responseId", response.getResponseId());
            details.put("bloodGroup", request.getBloodGroup());
            details.put("city", request.getCity());
            details.put("hospitalName", request.getHospitalName());
            details.put("unitsRequired", request.getUnitsRequired());
            details.put("urgency", request.getUrgency());
            details.put("date", request.getDate());
            details.put("createdAt", response.getCreatedAt());
            details.put("expiresAt", response.getExpiresAt());

            result.add(details);
        }

        return ResponseEntity.ok(result);
    }

    // ACCEPT OR REJECT INCOMING REQUEST

    @PutMapping("/{requestId}/respond")
    public ResponseEntity<?> respondToRequest(
            @PathVariable Integer requestId,
            @RequestBody Map<String, String> body,
            HttpSession session) {

        Integer donorUserId =
            (Integer) session.getAttribute("userId");

        if (donorUserId == null) {
            return ResponseEntity.status(401)
                .body(Map.of("message", "Please login first"));
        }

        String status = body.get("status");

        try {
            DonorResponse response =
                requestService.updateDonorResponse(
                    requestId,
                    donorUserId,
                    status
                );

            return ResponseEntity.ok(
                Map.of(
                    "message", "Response submitted successfully",
                    "status", response.getStatus()
                )
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        }
    }
}