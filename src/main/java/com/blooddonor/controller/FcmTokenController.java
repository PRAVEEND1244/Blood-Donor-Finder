package com.blooddonor.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blooddonor.entity.FcmToken;
import com.blooddonor.repository.FcmTokenRepository;

@RestController
@RequestMapping("/api/notifications")
public class FcmTokenController {

    private final FcmTokenRepository repository;

    public FcmTokenController(FcmTokenRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerToken(
            @RequestBody Map<String, String> body) {

        String token = body.get("token");

        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("FCM token is required");
        }

        FcmToken fcmToken = repository.findByFcmToken(token)
                .orElseGet(FcmToken::new);

        fcmToken.setUserId(1); // Temporary testing user ID
        fcmToken.setFcmToken(token);

        repository.save(fcmToken);

        return ResponseEntity.ok(
                Map.of("message", "Notification token saved successfully")
        );
    }
}