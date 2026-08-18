// adminDashboard.js

import {
    getDoctors,
    filterDoctors,
    saveDoctor
} from "./doctorServices.js";

import {
    createDoctorCard
} from "./doctorCard.js";

import {
    openModal,
    closeModal
} from "./util.js";


/*
 * =========================================================
 * ADD DOCTOR BUTTON
 * =========================================================
 */

document.addEventListener("DOMContentLoaded", () => {

    const addDoctorButton =
        document.getElementById("addDocBtn");

    if (addDoctorButton) {

        addDoctorButton.addEventListener("click", () => {
            openModal("addDoctor");
        });
    }
});


/*
 * =========================================================
 * INITIAL LOAD
 * =========================================================
 */

document.addEventListener("DOMContentLoaded", () => {

    loadDoctorCards();

});


/*
 * =========================================================
 * LOAD DOCTOR CARDS
 * =========================================================
 *
 * Fetches all doctors and displays them as cards.
 */

async function loadDoctorCards() {

    try {

        const doctors = await getDoctors();

        renderDoctorCards(doctors);

    } catch (error) {

        console.error(
            "Error loading doctors:",
            error
        );
    }
}


/*
 * =========================================================
 * RENDER DOCTOR CARDS
 * =========================================================
 *
 * Displays a list of doctors inside #content.
 */

function renderDoctorCards(doctors) {

    const content =
        document.getElementById("content");

    if (!content) {
        return;
    }

    /*
     * Clear existing cards.
     */
    content.innerHTML = "";

    /*
     * Display message if there are no doctors.
     */
    if (!doctors || doctors.length === 0) {

        content.innerHTML = `
            <p class="noPatientRecord">
                No doctors found.
            </p>
        `;

        return;
    }

    /*
     * Create and append a card for every doctor.
     */
    doctors.forEach(doctor => {

        const doctorCard =
            createDoctorCard(doctor);

        content.appendChild(doctorCard);

    });
}


/*
 * =========================================================
 * SEARCH AND FILTER LISTENERS
 * =========================================================
 */

document.addEventListener("DOMContentLoaded", () => {

    const searchBar =
        document.getElementById("searchBar");

    const timeFilter =
        document.getElementById("timeFilter");

    const specialtyFilter =
        document.getElementById("specialtyFilter");


    /*
     * Search by doctor name.
     */
    if (searchBar) {

        searchBar.addEventListener(
            "input",
            filterDoctorsOnChange
        );
    }


    /*
     * Filter by available time.
     */
    if (timeFilter) {

        timeFilter.addEventListener(
            "change",
            filterDoctorsOnChange
        );
    }


    /*
     * Filter by specialty.
     */
    if (specialtyFilter) {

        specialtyFilter.addEventListener(
            "change",
            filterDoctorsOnChange
        );
    }

});


/*
 * =========================================================
 * FILTER DOCTORS
 * =========================================================
 */

async function filterDoctorsOnChange() {

    /*
     * Get search and filter values.
     */
    const searchBar =
        document.getElementById("searchBar");

    const timeFilter =
        document.getElementById("timeFilter");

    const specialtyFilter =
        document.getElementById("specialtyFilter");


    const name =
        searchBar?.value.trim() || null;

    const time =
        timeFilter?.value || null;

    const specialty =
        specialtyFilter?.value || null;


    try {

        /*
         * Fetch filtered doctors from the service layer.
         */
        const result = await filterDoctors(
            name,
            time,
            specialty
        );


        /*
         * Extract doctor list.
         */
        const doctors =
            result?.doctors || [];


        /*
         * Render matching doctors.
         */
        if (doctors.length > 0) {

            renderDoctorCards(doctors);

        } else {

            const content =
                document.getElementById("content");

            if (content) {

                content.innerHTML = `
                    <p class="noPatientRecord">
                        No doctors found with the given filters.
                    </p>
                `;
            }
        }

    } catch (error) {

        console.error(
            "Error filtering doctors:",
            error
        );

        alert(
            "Unable to filter doctors. Please try again."
        );
    }
}


/*
 * =========================================================
 * ADD NEW DOCTOR
 * =========================================================
 *
 * This function is called when the Add Doctor
 * form is submitted.
 */

window.adminAddDoctor = async function () {

    /*
     * Collect form values.
     */
    const name =
        document.getElementById("doctorName")?.value.trim();

    const email =
        document.getElementById("doctorEmail")?.value.trim();

    const phone =
        document.getElementById("doctorPhone")?.value.trim();

    const password =
        document.getElementById("doctorPassword")?.value;

    const specialty =
        document.getElementById("doctorSpecialty")?.value.trim();

    const availableTimes =
        document.getElementById("doctorAvailableTimes")?.value
            .split(",")
            .map(time => time.trim())
            .filter(Boolean);


    /*
     * Get authentication token.
     */
    const token =
        localStorage.getItem("token");


    /*
     * Stop if the admin is not authenticated.
     */
    if (!token) {

        alert(
            "Session expired. Please log in again."
        );

        window.location.href = "/";

        return;
    }


    /*
     * Build doctor object.
     */
    const doctor = {

        name: name,
        email: email,
        phone: phone,
        password: password,
        specialization: specialty,
        availableTimes: availableTimes

    };


    try {

        /*
         * Save doctor using the service layer.
         */
        const result =
            await saveDoctor(
                doctor,
                token
            );


        /*
         * Handle successful save.
         */
        if (result.success) {

            alert(
                result.message ||
                "Doctor added successfully."
            );

            /*
             * Close the modal.
             */
            closeModal();

            /*
             * Reload doctor list.
             */
            await loadDoctorCards();

        } else {

            alert(
                result.message ||
                "Unable to add doctor."
            );
        }

    } catch (error) {

        console.error(
            "Error adding doctor:",
            error
        );

        alert(
            "An error occurred while adding the doctor."
        );
    }
};