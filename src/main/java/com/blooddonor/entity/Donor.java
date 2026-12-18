package com.blooddonor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "donors")
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "donor_id")
    private Integer donorId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "blood_group")
    private String bloodGroup;

    private String city;
    private String state;
    private String name;
    private String phone;
    private String email;

    private Double latitude;
    private Double longitude;

    @Column(name = "location_consent")
    private Boolean locationConsent;

    @Column(name = "availability")
    private Boolean availability = true;

    public Integer getDonorId() { return donorId; }
    public void setDonorId(Integer donorId) { this.donorId = donorId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Boolean getLocationConsent() { return locationConsent; }
    public void setLocationConsent(Boolean locationConsent) {
        this.locationConsent = locationConsent;
    }

    public Boolean getAvailability() { return availability; }
    public void setAvailability(Boolean availability) {
        this.availability = availability;
    }
}