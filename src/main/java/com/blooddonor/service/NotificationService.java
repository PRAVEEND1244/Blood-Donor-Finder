package com.blooddonor.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.blooddonor.entity.FcmToken;
import com.blooddonor.repository.FcmTokenRepository;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;

@Service
public class NotificationService {

    private final FcmTokenRepository tokenRepository;

    public NotificationService(FcmTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    public void sendNotification(
            Integer userId,
            Integer requestId,
            String bloodGroup,
            String city) {

        List<FcmToken> tokens =
                tokenRepository.findByUserId(userId);

        for (FcmToken token : tokens) {

            try {

                String fcmToken = token.getFcmToken().trim();

                Message.Builder builder = Message.builder();

                builder.setToken(fcmToken);

                builder.putData("title", "Emergency Blood Request");
                builder.putData(
                        "body",
                        "Blood group " + bloodGroup
                                + " required in " + city
                );
                builder.putData(
                        "requestId",
                        String.valueOf(requestId)
                );

                Message message = builder.build();

                String response =
                        FirebaseMessaging.getInstance().send(message);

                System.out.println(
                        "Notification sent: " + response
                );

            } catch (FirebaseMessagingException e) {

                System.out.println(
                        "Firebase notification failed: "
                                + e.getMessage()
                );
            }
        }
    }
}