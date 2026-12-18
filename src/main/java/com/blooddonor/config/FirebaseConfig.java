package com.blooddonor.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;

import java.io.IOException;

@Configuration
public class FirebaseConfig {

    @PostConstruct
    public void initializeFirebase() {

        if (FirebaseApp.getApps().isEmpty()) {

            try {
                GoogleCredentials credentials =
                        GoogleCredentials.getApplicationDefault();

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(credentials)
                        .setProjectId("blood-donor-finder-9c2df")
                        .build();

                FirebaseApp.initializeApp(options);

                System.out.println(
                        "Firebase Admin connected successfully!"
                );

            } catch (IOException e) {
                System.out.println(
                        "Firebase credentials not found. "
                        + "Continuing without Firebase for local development."
                );
            }
        }
    }
}