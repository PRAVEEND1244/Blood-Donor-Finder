package com.blooddonor.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blooddonor.request.BloodRequest;
import com.blooddonor.entity.Donor;
import com.blooddonor.entity.DonorResponse;
import com.blooddonor.service.BloodRequestService;

@RestController
@RequestMapping("/api/requests")
public class BloodRequestController {

    private final BloodRequestService service;

    public BloodRequestController(BloodRequestService service) {
        this.service = service;
    }

    // CREATE REQUEST

    @PostMapping
    public BloodRequest createRequest(@RequestBody BloodRequest request) {
        request.setRequesterId(1); // Temporary testing user
        return service.createRequest(request);
    }

    // GET ALL REQUESTS

    @GetMapping
    public List<BloodRequest> getAllRequests() {
        return service.getAllRequests();
    }

    // GET REQUEST HISTORY

    @GetMapping("/my-history")
    public List<BloodRequest> getMyHistory() {
        return service.getRequesterHistory(1);
    }

    // GET REQUEST BY ID

    @GetMapping("/{id}")
    public BloodRequest getRequestById(@PathVariable Integer id) {
        return service.getRequestById(id);
    }

    // GET MATCHING DONORS

    @GetMapping("/{id}/donors")
    public List<Donor> getMatchingDonors(@PathVariable Integer id) {
        return service.findMatchingDonors(id);
    }

    // GET DONOR RESPONSES

    @GetMapping("/{id}/responses")
    public List<DonorResponse> getDonorResponses(
            @PathVariable Integer id) {
        return service.getDonorResponses(id);
    }

    // UPDATE DONOR RESPONSE

    @PutMapping("/{id}/donor-response")
    public ResponseEntity<?> updateDonorResponse(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> body) {

        try {
            Integer donorUserId =
                Integer.valueOf(body.get("donorUserId").toString());

            String status = body.get("status").toString();

            DonorResponse result =
                service.updateDonorResponse(id, donorUserId, status);

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // UPDATE REQUEST STATUS

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {

        String status = body.get("status");

        try {
            BloodRequest updated =
                service.updateRequestStatus(id, status);

            return ResponseEntity.ok(updated);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE REQUEST

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Integer id) {

        try {
            service.deleteRequest(id, 1); // Temporary testing user

            return ResponseEntity.ok(
                Map.of("message", "Blood request deleted successfully.")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}