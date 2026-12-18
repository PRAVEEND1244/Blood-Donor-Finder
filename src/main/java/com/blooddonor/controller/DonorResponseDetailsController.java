package com.blooddonor.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blooddonor.entity.Donor;
import com.blooddonor.entity.DonorResponse;
import com.blooddonor.repository.BloodRequestRepository;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.repository.DonorResponseRepository;

@RestController
@RequestMapping("/api/requests")
public class DonorResponseDetailsController {

    private final BloodRequestRepository requestRepository;
    private final DonorResponseRepository responseRepository;
    private final DonorRepository donorRepository;

    public DonorResponseDetailsController(
            BloodRequestRepository requestRepository,
            DonorResponseRepository responseRepository,
            DonorRepository donorRepository) {

        this.requestRepository = requestRepository;
        this.responseRepository = responseRepository;
        this.donorRepository = donorRepository;
    }

    @GetMapping("/{id}/responses/details")
    public ResponseEntity<?> getResponseDetails(
            @PathVariable Integer id) {

        if (!requestRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        List<DonorResponse> responses =
                responseRepository.findByRequestId(id);

        List<Map<String, Object>> result =
                new ArrayList<>();

        for (DonorResponse response : responses) {

            List<Donor> donorRecords =
                    donorRepository.findByUserId(
                            response.getDonorUserId()
                    );

            Donor donor = donorRecords.isEmpty()
                    ? null
                    : donorRecords.get(0);

            Map<String, Object> details =
                    new LinkedHashMap<>();

            details.put(
                    "responseId",
                    response.getResponseId()
            );

            details.put(
                    "donorUserId",
                    response.getDonorUserId()
            );

            details.put(
                    "donorName",
                    donor != null && donor.getName() != null
                            ? donor.getName()
                            : "Donor"
            );

            details.put(
                    "status",
                    response.getStatus()
            );

            details.put(
                    "respondedAt",
                    response.getRespondedAt()
            );

            // Show phone number only after donor accepts.
            details.put(
                    "contactPhone",
                    "ACCEPTED".equals(response.getStatus())
                            && donor != null
                            ? donor.getPhone()
                            : null
            );

            result.add(details);
        }

        return ResponseEntity.ok(result);
    }
}