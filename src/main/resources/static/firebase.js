import { initializeApp } from
  "https://www.gstatic.com/firebasejs/13.0.0/firebase-app.js";

import {
  getMessaging,
  getToken,
  onMessage,
  isSupported
} from "https://www.gstatic.com/firebasejs/13.0.0/firebase-messaging.js";

const firebaseConfig = {
  apiKey: "AIzaSyD2TglU4PcDNMvInnh_dEU_lgZHnVgOkCk",
  authDomain: "blood-donor-finder-9c2df.firebaseapp.com",
  projectId: "blood-donor-finder-9c2df",
  storageBucket: "blood-donor-finder-9c2df.firebasestorage.app",
  messagingSenderId: "587536666662",
  appId: "1:587536666662:web:6bb2f14c84a4899803d6e7",
  measurementId: "G-V5D0X0HLQQ"
};

const VAPID_KEY =
  "BKplI0W0yhgf7A9U3U8TzNzKJZyBz_6OcTpFC07sp_-d36v_XhbOyXAcfaie54InwbP6DuFCdJXM1iW1IDvLlE4";

const app = initializeApp(firebaseConfig);

let messaging;

export async function enableNotifications() {
  try {
    if (!("Notification" in window)) {
      throw new Error("This browser does not support notifications.");
    }

    if (!("serviceWorker" in navigator)) {
      throw new Error("Service workers are not supported.");
    }

    if (!(await isSupported())) {
      throw new Error("Firebase messaging is not supported in this browser.");
    }

    const permission = await Notification.requestPermission();

    if (permission !== "granted") {
      throw new Error("Notification permission was not granted.");
    }

    const registration = await navigator.serviceWorker.register(
      "/firebase-messaging-sw.js"
    );

    messaging = getMessaging(app);

    const token = await getToken(messaging, {
      vapidKey: VAPID_KEY,
      serviceWorkerRegistration: registration
    });

    if (!token) {
      throw new Error("Could not generate notification token.");
    }

    console.log("FCM token generated successfully.");

    return token;

  } catch (error) {
    console.error("Notification setup error:", error);
    throw error;
  }
}

export async function listenForNotifications() {
  if (!messaging) {
    messaging = getMessaging(app);
  }

  onMessage(messaging, (payload) => {
    console.log("New blood request received:", payload);

    window.dispatchEvent(
      new CustomEvent("bloodRequestReceived", {
        detail: payload
      })
    );
  });
}