import { API_BASE_URL } from "./config/config.js";

const modal = document.getElementById("loginModal");
const modalContent = document.getElementById("modalContent");
const closeModal = document.getElementById("closeModal");

function openLoginModal(role) {
    const isAdmin = role === "admin";
    modalContent.innerHTML = `
        <h2>${isAdmin ? "Admin" : "Doctor"} Login</h2>
        <input type="${isAdmin ? "text" : "email"}" id="loginUsername" placeholder="${isAdmin ? "Username" : "Email"}" class="input-field">
        <input type="password" id="loginPassword" placeholder="Password" class="input-field">
        <button class="dashboard-btn" id="loginSubmit">Login</button>
    `;
    modal.style.display = "block";

    document.getElementById("loginSubmit").addEventListener("click", () => {
        login(role);
    });
}

async function login(role) {
    const username = document.getElementById("loginUsername").value;
    const password = document.getElementById("loginPassword").value;
    const endpoint = role === "admin" ? "/admin" : "/doctor/login";
    const credentials = role === "admin"
        ? { username, password }
        : { email: username, password };

    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(credentials)
        });

        if (!response.ok) {
            throw new Error("Invalid credentials");
        }

        const data = await response.json();
        localStorage.setItem("token", data.token);
        window.selectRole(role);
    } catch (error) {
        alert(error.message === "Invalid credentials"
            ? error.message
            : "Unable to login. Please try again later.");
    }
}

document.getElementById("adminBtn").addEventListener("click", () => {
    if (localStorage.getItem("token")) {
        window.selectRole("admin");
    } else {
        openLoginModal("admin");
    }
});

document.getElementById("patientBtn").addEventListener("click", () => {
    window.selectRole("patient");
});

document.getElementById("doctorBtn").addEventListener("click", () => {
    if (localStorage.getItem("token")) {
        window.selectRole("doctor");
    } else {
        openLoginModal("doctor");
    }
});

closeModal.addEventListener("click", () => {
    modal.style.display = "none";
});
