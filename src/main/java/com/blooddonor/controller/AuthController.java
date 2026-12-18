package com.blooddonor.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blooddonor.entity.Donor;
import com.blooddonor.entity.User;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UserRepository userRepository,
            DonorRepository donorRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.donorRepository = donorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTER USER AND DONOR
    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> register(
            @RequestBody Map<String, Object> body) {

        String fullName = getText(body, "fullName");
        String email = getText(body, "email");
        String password = getText(body, "password");
        String phone = getText(body, "phone");

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Name, email and password are required"));
        }

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Email already registered"));
        }

        // Save user account
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setRole("DONOR");

        User savedUser = userRepository.save(user);

        // Save donor profile
        Donor donor = new Donor();

        donor.setUserId(savedUser.getUserId());
        donor.setName(fullName);
        donor.setEmail(email);
        donor.setPhone(phone);
        donor.setBloodGroup(getText(body, "bloodGroup"));
        donor.setState(getText(body, "state"));
        donor.setCity(getText(body, "city"));
        donor.setAvailability(true);

        // Save location only with consent and valid coordinates
        boolean consent = Boolean.TRUE.equals(
                body.get("locationConsent"));

        Double latitude = getCoordinate(body, "latitude");
        Double longitude = getCoordinate(body, "longitude");

        boolean validLocation = latitude != null
                && longitude != null
                && latitude >= -90 && latitude <= 90
                && longitude >= -180 && longitude <= 180;

        if (consent && validLocation) {
            donor.setLocationConsent(true);
            donor.setLatitude(latitude);
            donor.setLongitude(longitude);
        } else {
            donor.setLocationConsent(false);
            donor.setLatitude(null);
            donor.setLongitude(null);
        }

        donorRepository.save(donor);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Registration successful",
                        "userId", savedUser.getUserId()
                ));
    }

    private String getText(Map<String, Object> body, String key) {
        Object value = body.get(key);
        return value == null ? null : value.toString().trim();
    }

    private Double getCoordinate(Map<String, Object> body, String key) {
    Object value = body.get(key);

    if (value instanceof Number) {
        Number coordinate = (Number) value;
        return coordinate.doubleValue();
    }

    return null;
}

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body,
            HttpSession session) {

        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Email and password are required"));
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null ||
                !passwordEncoder.matches(
                        password, user.getPassword())) {

            return ResponseEntity.status(401)
                    .body(Map.of("message",
                            "Invalid email or password"));
        }

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("userName", user.getFullName());
        session.setAttribute("userRole", user.getRole());

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful",
                        "userId", user.getUserId(),
                        "name", user.getFullName(),
                        "role", user.getRole()
                ));
    }

    // CHECK CURRENT USER
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Not logged in"));
        }

        return ResponseEntity.ok(
                Map.of(
                        "userId", userId,
                        "name", session.getAttribute("userName"),
                        "role", session.getAttribute("userRole")
                ));
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logout successful"));
    }
}