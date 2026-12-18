importScripts(
  "https://www.gstatic.com/firebasejs/13.0.0/firebase-app-compat.js"
);
importScripts(
  "https://www.gstatic.com/firebasejs/13.0.0/firebase-messaging-compat.js"
);

firebase.initializeApp({
  apiKey: "AIzaSyD2TglU4PcDNMvInnh_dEU_lgZHnVgOkCk",
  authDomain: "blood-donor-finder-9c2df.firebaseapp.com",
  projectId: "blood-donor-finder-9c2df",
  storageBucket: "blood-donor-finder-9c2df.firebasestorage.app",
  messagingSenderId: "587536666662",
  appId: "1:587536666662:web:6bb2f14c84a4899803d6e7",
  measurementId: "G-V5D0X0HLQQ"
});

const messaging = firebase.messaging();

messaging.onBackgroundMessage((payload) => {
  const title = payload.data?.title || "Blood Request";

  self.registration.showNotification(title, {
    body: payload.data?.body || "Someone needs your blood group.",
    icon: "/favicon.ico",
    data: {
      requestId: payload.data?.requestId || ""
    }
  });
});

self.addEventListener("notificationclick", (event) => {
  event.notification.close();

  const requestId = event.notification.data?.requestId || "";
  const targetUrl =
    "/incoming-call.html?requestId=" +
    encodeURIComponent(requestId);

  event.waitUntil(clients.openWindow(targetUrl));
});