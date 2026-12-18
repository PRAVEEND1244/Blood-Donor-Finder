package com.blooddonor.dto;

public record DonorSearchResponse(
        Integer donorId,
        String name,
        String bloodGroup,
        String city,
        String state,
        Boolean availability,
        Boolean locationConsent,
        Double latitude,
        Double longitude
) {
}