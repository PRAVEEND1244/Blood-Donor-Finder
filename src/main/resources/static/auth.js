async function checkLogin() {
    try {
        const response = await fetch("/api/auth/me", {
            credentials: "same-origin"
        });

        if (!response.ok) {
            window.location.href = "login.html";
            return;
        }

        const user = await response.json();

        console.log("Logged in user:", user.name);

    } catch (error) {
        window.location.href = "login.html";
    }
}

checkLogin();
async function logout() {
    try {
        const response = await fetch("/api/auth/logout", {
            method: "POST",
            credentials: "same-origin"
        });

        if (response.ok) {
            window.location.href = "login.html";
        }
    } catch (error) {
        alert("Unable to logout. Please try again.");
    }
}