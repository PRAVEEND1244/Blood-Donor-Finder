let map;
let donorMarkers = [];
let userPosition = null;
let userMarker = null;
let radiusCircle = null;

let allDonors = [];
let matchingDonors = [];

const defaultCenter = [13.0827, 80.2707];

// Start map
document.addEventListener("DOMContentLoaded", function() {

    if (!document.getElementById("donorMap") || typeof L === "undefined") {
        return;
    }

    map = L.map("donorMap").setView(defaultCenter, 12);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: "&copy; OpenStreetMap contributors"
    }).addTo(map);

    document.getElementById("useLocationBtn")
        .addEventListener("click", getUserLocation);

    document.getElementById("mapRadius")
        .addEventListener("change", function() {
            updateMapMarkers();
        });

    loadDonors();

});


// Get donors from Spring Boot and MySQL
async function loadDonors() {

    const status = document.getElementById("locationStatus");

    status.textContent = "Connecting to donor database...";

    try {

        const response = await fetch("/api/donors");

        if (!response.ok) {
            throw new Error("Unable to load donors.");
        }

        allDonors = await response.json();

        status.textContent =
            "Database connected. " + allDonors.length +
            " registered donor record(s) loaded.";

    } catch (error) {

        console.error(error);

        status.textContent =
            "Unable to connect to the donor database.";

    }

}


// Calculate distance between two locations
function calculateDistance(lat1, lon1, lat2, lon2) {

    const R = 6371;

    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;

    const a =
        Math.sin(dLat / 2) ** 2 +
        Math.cos(lat1 * Math.PI / 180) *
        Math.cos(lat2 * Math.PI / 180) *
        Math.sin(dLon / 2) ** 2;

    return R * 2 * Math.atan2(
        Math.sqrt(a),
        Math.sqrt(1 - a)
    );

}


// Search donors
async function filterDonors(group, state, city) {

    const results = document.getElementById("donorResults");

    results.textContent = "Searching registered donors...";

    try {

        // Fetch again if database data has not loaded yet
        if (allDonors.length === 0) {

            const response = await fetch("/api/donors");

            if (!response.ok) {
                throw new Error("Database request failed.");
            }

            allDonors = await response.json();

        }

        matchingDonors = allDonors.filter(donor => {

            const groupMatch =
                donor.bloodGroup === group;

            const stateMatch =
                donor.state === state;

            const cityMatch =
                donor.city === city;

            const available =
                donor.availability !== false;

            return groupMatch &&
                   stateMatch &&
                   cityMatch &&
                   available;

        });

        displayDonors(matchingDonors);

        updateMapMarkers();

    } catch (error) {

        console.error(error);

        results.textContent =
            "Unable to search donors. Please try again.";

    }

}


// Display donor search results
function displayDonors(donors) {

    const results = document.getElementById("donorResults");

    results.innerHTML = "";

    const heading = document.createElement("h2");

    heading.textContent =
        "Matching Registered Donors: " + donors.length;

    results.appendChild(heading);

    if (donors.length === 0) {

        const message = document.createElement("p");

        message.textContent =
            "No matching donors found. Try another location or blood group.";

        results.appendChild(message);

        return;

    }

    donors.forEach(donor => {

        const card = document.createElement("div");
        card.className = "donor-card";

        const name = document.createElement("h3");

        name.textContent =
            donor.name || "Registered Donor";

        const group = document.createElement("p");

        group.textContent =
            "Blood Group: " + (donor.bloodGroup || "Not provided");

        const city = document.createElement("p");

        city.textContent =
            "City: " + (donor.city || "Not provided");

        const state = document.createElement("p");

        state.textContent =
            "State: " + (donor.state || "Not provided");

        card.appendChild(name);
        card.appendChild(group);
        card.appendChild(city);
        card.appendChild(state);

        results.appendChild(card);

    });

}


// Check whether donor has shared valid coordinates
function hasConsentedLocation(donor) {

    return donor.locationConsent === true &&
           donor.latitude !== null &&
           donor.latitude !== undefined &&
           donor.longitude !== null &&
           donor.longitude !== undefined &&
           Number.isFinite(Number(donor.latitude)) &&
           Number.isFinite(Number(donor.longitude));

}


// Update real donor markers
function updateMapMarkers() {

    if (!map) return;

    donorMarkers.forEach(marker => {
        map.removeLayer(marker);
    });

    donorMarkers = [];

    const radius =
        Number(document.getElementById("mapRadius").value);

    const status =
        document.getElementById("locationStatus");

    const donorsWithLocation = matchingDonors.filter(donor => {

        if (!hasConsentedLocation(donor)) {
            return false;
        }

        if (userPosition) {

            const distance = calculateDistance(
                userPosition.lat,
                userPosition.lng,
                Number(donor.latitude),
                Number(donor.longitude)
            );

            return distance <= radius;

        }

        return true;

    });

    donorsWithLocation.forEach(donor => {

        const marker = L.marker([
            Number(donor.latitude),
            Number(donor.longitude)
        ]).addTo(map);

        const popup = document.createElement("div");

        const name = document.createElement("b");
        name.textContent = donor.name || "Registered Donor";

        const group = document.createElement("p");
        group.textContent = "Blood Group: " + donor.bloodGroup;

        const city = document.createElement("p");
        city.textContent = "City: " + donor.city;

        popup.appendChild(name);
        popup.appendChild(group);
        popup.appendChild(city);

        marker.bindPopup(popup);

        donorMarkers.push(marker);

    });

    if (donorsWithLocation.length > 0) {

        const locations = donorsWithLocation.map(donor => [
            Number(donor.latitude),
            Number(donor.longitude)
        ]);

        if (userPosition) {
            locations.push([
                userPosition.lat,
                userPosition.lng
            ]);
        }

        map.fitBounds(
            L.latLngBounds(locations),
            { padding: [30, 30], maxZoom: 14 }
        );

        status.textContent =
            donorsWithLocation.length +
            " consenting donor location(s) shown on the map.";

    } else {

        status.textContent =
            "No matching donors have shared map locations.";

        if (userPosition) {
            map.setView([
                userPosition.lat,
                userPosition.lng
            ], 12);
        }

    }

}


// Get user's current location
function getUserLocation() {

    const status =
        document.getElementById("locationStatus");

    if (!navigator.geolocation) {

        status.textContent =
            "Your browser does not support location.";

        return;

    }

    status.textContent =
        "Getting your current location...";

    navigator.geolocation.getCurrentPosition(

        function(position) {

            userPosition = {
                lat: position.coords.latitude,
                lng: position.coords.longitude
            };

            if (userMarker) {
                map.removeLayer(userMarker);
            }

            if (radiusCircle) {
                map.removeLayer(radiusCircle);
            }

            userMarker = L.marker([
                userPosition.lat,
                userPosition.lng
            ]).addTo(map);

            userMarker.bindPopup("Your Current Location");

            const radius =
                Number(document.getElementById("mapRadius").value);

            radiusCircle = L.circle(
                [userPosition.lat, userPosition.lng],
                {
                    radius: radius * 1000,
                    color: "#c4101f",
                    fillColor: "#ff9999",
                    fillOpacity: 0.15
                }
            ).addTo(map);

            updateMapMarkers();

        },

        function(error) {

            if (error.code === 1) {

                status.textContent =
                    "Location permission denied. Allow location access.";

            } else if (error.code === 2) {

                status.textContent =
                    "Your location is unavailable.";

            } else {

                status.textContent =
                    "Location request timed out. Try again.";

            }

        },

        {
            enableHighAccuracy: true,
            timeout: 15000,
            maximumAge: 0
        }

    );

}