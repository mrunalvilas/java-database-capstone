/*
 * header.js
 *
 * Dynamically renders the header based on:
 * - Current page
 * - User role
 * - Authentication token
 * - Available user actions
 */

/**
 * Renders the header based on the current user's role and session.
 */
function renderHeader() {

    // Get the header container
    const headerDiv = document.getElementById("header");

    // Make sure the header element exists
    if (!headerDiv) {
        return;
    }

    /*
     * Check whether the current page is the root page.
     * If it is, clear any existing user role.
     */
    if (window.location.pathname.endsWith("/")) {

        localStorage.removeItem("userRole");

        headerDiv.innerHTML = `
            <header class="header">

                <div class="logo-section">
                    <img
                        src="../assets/images/logo/logo.png"
                        alt="Hospital CRM Logo"
                        class="logo-img">

                    <span class="logo-title">
                        Hospital CMS
                    </span>
                </div>

            </header>
        `;

        return;
    }

    // Retrieve session information
    const role = localStorage.getItem("userRole");
    const token = localStorage.getItem("token");

    /*
     * Start building the common header.
     */
    let headerContent = `
        <header class="header">

            <div class="logo-section">
                <img
                    src="../assets/images/logo/logo.png"
                    alt="Hospital CRM Logo"
                    class="logo-img">

                <span class="logo-title">
                    Hospital CMS
                </span>
            </div>

            <nav>
    `;

    /*
     * Check whether a logged-in user has a valid token.
     */
    if (
        (role === "loggedPatient" ||
         role === "admin" ||
         role === "doctor") &&
        !token
    ) {

        localStorage.removeItem("userRole");

        alert(
            "Session expired or invalid login. Please log in again."
        );

        window.location.href = "/";

        return;
    }

    /*
     * Admin Header
     */
    if (role === "admin") {

        headerContent += `
            <button
                id="addDocBtn"
                class="adminBtn"
                onclick="openModal('addDoctor')">
                Add Doctor
            </button>

            <a href="#" onclick="logout()">
                Logout
            </a>
        `;
    }

    /*
     * Doctor Header
     */
    else if (role === "doctor") {

        headerContent += `
            <button
                class="adminBtn"
                onclick="selectRole('doctor')">
                Home
            </button>

            <a href="#" onclick="logout()">
                Logout
            </a>
        `;
    }

    /*
     * Patient Header - Not Logged In
     */
    else if (role === "patient") {

        headerContent += `
            <button
                id="patientLogin"
                class="adminBtn">
                Login
            </button>

            <button
                id="patientSignup"
                class="adminBtn">
                Sign Up
            </button>
        `;
    }

    /*
     * Patient Header - Logged In
     */
    else if (role === "loggedPatient") {

        headerContent += `
            <button
                id="home"
                class="adminBtn"
                onclick="window.location.href='/pages/loggedPatientDashboard.html'">
                Home
            </button>

            <button
                id="patientAppointments"
                class="adminBtn"
                onclick="window.location.href='/pages/patientAppointments.html'">
                Appointments
            </button>

            <a href="#" onclick="logoutPatient()">
                Logout
            </a>
        `;
    }

    /*
     * Close navigation and header.
     */
    headerContent += `
            </nav>
        </header>
    `;

    /*
     * Insert the generated header into the page.
     */
    headerDiv.innerHTML = headerContent;

    /*
     * Attach event listeners to dynamically
     * generated buttons.
     */
    attachHeaderButtonListeners();
}


/**
 * Adds event listeners to buttons created dynamically
 * inside the header.
 */
function attachHeaderButtonListeners() {

    /*
     * Patient Login Button
     */
    const patientLogin =
        document.getElementById("patientLogin");

    if (patientLogin) {

        patientLogin.addEventListener("click", () => {
            openModal("patientLogin");
        });
    }

    /*
     * Patient Signup Button
     */
    const patientSignup =
        document.getElementById("patientSignup");

    if (patientSignup) {

        patientSignup.addEventListener("click", () => {
            openModal("patientSignup");
        });
    }
}


/**
 * Logs out an admin or doctor.
 */
function logout() {

    localStorage.removeItem("userRole");
    localStorage.removeItem("token");

    window.location.href = "/";
}


/**
 * Logs out a patient.
 */
function logoutPatient() {

    localStorage.removeItem("userRole");
    localStorage.removeItem("token");

    window.location.href =
        "/pages/loggedPatientDashboard.html";
}


/*
 * Initialize the header when the page loads.
 */
renderHeader();