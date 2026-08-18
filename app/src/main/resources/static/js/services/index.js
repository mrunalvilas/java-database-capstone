// login.js

/*
 * Import the modal function used to display login forms.
 */
import { openModal } from "./util.js";

/*
 * Import the base API URL from the configuration file.
 */
import { API_BASE_URL } from "./config.js";

/*
 * API endpoints
 */
const ADMIN_API = `${API_BASE_URL}/admin/login`;
const DOCTOR_API = `${API_BASE_URL}/doctor/login`;


/*
 * Attach event listeners after the page has loaded.
 */
window.onload = function () {

    /*
     * Get Admin Login button.
     */
    const adminLogin =
        document.getElementById("adminLogin");

    /*
     * Get Doctor Login button.
     */
    const doctorLogin =
        document.getElementById("doctorLogin");


    /*
     * Admin Login Button
     */
    if (adminLogin) {

        adminLogin.addEventListener("click", () => {

            openModal("adminLogin");

        });
    }


    /*
     * Doctor Login Button
     */
    if (doctorLogin) {

        doctorLogin.addEventListener("click", () => {

            openModal("doctorLogin");

        });
    }
};


/*
 * =========================================================
 * ADMIN LOGIN
 * =========================================================
 *
 * This function is attached to window because
 * it may be called directly from an HTML onclick attribute.
 */
window.adminLoginHandler = async function () {

    /*
     * Get username and password from the login form.
     */
    const username =
        document.getElementById("adminUsername").value;

    const password =
        document.getElementById("adminPassword").value;


    /*
     * Create Admin request object.
     */
    const admin = {
        username: username,
        password: password
    };


    try {

        /*
         * Send login request to the Admin API.
         */
        const response = await fetch(ADMIN_API, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(admin)
        });


        /*
         * Check whether login was successful.
         */
        if (response.ok) {

            /*
             * Parse response.
             */
            const data = await response.json();

            /*
             * Store authentication token.
             */
            localStorage.setItem(
                "token",
                data.token
            );

            /*
             * Store user role.
             */
            localStorage.setItem(
                "userRole",
                "admin"
            );

            /*
             * Continue with Admin role.
             */
            selectRole("admin");

        } else {

            /*
             * Invalid credentials.
             */
            alert(
                "Invalid admin username or password."
            );
        }

    } catch (error) {

        /*
         * Handle network/server errors.
         */
        console.error(
            "Admin login error:",
            error
        );

        alert(
            "Unable to login. Please try again later."
        );
    }
};


/*
 * =========================================================
 * DOCTOR LOGIN
 * =========================================================
 *
 * This function is attached to window so it can be
 * called from HTML if required.
 */
window.doctorLoginHandler = async function () {

    /*
     * Get email and password from the login form.
     */
    const email =
        document.getElementById("doctorEmail").value;

    const password =
        document.getElementById("doctorPassword").value;


    /*
     * Create Doctor request object.
     */
    const doctor = {
        email: email,
        password: password
    };


    try {

        /*
         * Send login request to the Doctor API.
         */
        const response = await fetch(DOCTOR_API, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(doctor)
        });


        /*
         * Check whether login was successful.
         */
        if (response.ok) {

            /*
             * Parse API response.
             */
            const data = await response.json();

            /*
             * Store authentication token.
             */
            localStorage.setItem(
                "token",
                data.token
            );

            /*
             * Store user role.
             */
            localStorage.setItem(
                "userRole",
                "doctor"
            );

            /*
             * Continue with Doctor role.
             */
            selectRole("doctor");

        } else {

            /*
             * Invalid credentials.
             */
            alert(
                "Invalid doctor email or password."
            );
        }

    } catch (error) {

        /*
         * Handle network/server errors.
         */
        console.error(
            "Doctor login error:",
            error
        );

        alert(
            "Unable to login. Please try again later."
        );
    }
};