// doctorCard.js

/*
 * Import the booking overlay function.
 */
import { openBookingOverlay } from "./loggedPatient.js";

/*
 * Import the deleteDoctor API function.
 */
import { deleteDoctor } from "./doctorServices.js";

/*
 * Import the function used to fetch patient details.
 */
import { getPatientDetails } from "./patientServices.js";


/**
 * Creates and returns a DOM element representing one doctor card.
 *
 * @param {Object} doctor - Doctor information.
 * @returns {HTMLElement} Doctor card element.
 */
export function createDoctorCard(doctor) {

    // Create the main doctor card
    const card = document.createElement("div");
    card.classList.add("doctor-card");

    // Get the current user's role
    const role = localStorage.getItem("userRole");

    /*
     * Doctor Information Container
     */
    const doctorInfo = document.createElement("div");
    doctorInfo.classList.add("doctor-info");

    /*
     * Doctor Name
     */
    const doctorName = document.createElement("h3");
    doctorName.textContent = `Dr. ${doctor.name}`;

    /*
     * Doctor Specialization
     */
    const specialization = document.createElement("p");
    specialization.textContent =
        `Specialization: ${doctor.specialization}`;

    /*
     * Doctor Email
     */
    const email = document.createElement("p");
    email.textContent =
        `Email: ${doctor.email}`;

    /*
     * Available Appointment Times
     */
    const appointmentTimes = document.createElement("p");

    appointmentTimes.textContent =
        `Available Times: ${
            doctor.availableTimes?.join(", ") || "Not available"
        }`;

    /*
     * Add doctor information to the info container.
     */
    doctorInfo.appendChild(doctorName);
    doctorInfo.appendChild(specialization);
    doctorInfo.appendChild(email);
    doctorInfo.appendChild(appointmentTimes);


    /*
     * Card Action Buttons
     */
    const actions = document.createElement("div");
    actions.classList.add("card-actions");


    /*
     * =====================================================
     * ADMIN ROLE ACTIONS
     * =====================================================
     */
    if (role === "admin") {

        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete Doctor";
        deleteButton.classList.add("delete-btn");

        /*
         * Delete doctor when the admin clicks the button.
         */
        deleteButton.addEventListener("click", async () => {

            const token = localStorage.getItem("token");

            if (!token) {

                alert(
                    "Session expired. Please log in again."
                );

                window.location.href = "/";

                return;
            }

            /*
             * Ask for confirmation before deleting.
             */
            const confirmed = confirm(
                `Are you sure you want to delete Dr. ${doctor.name}?`
            );

            if (!confirmed) {
                return;
            }

            try {

                /*
                 * Call the delete doctor API.
                 */
                const result = await deleteDoctor(
                    doctor.id,
                    token
                );

                /*
                 * If deletion is successful,
                 * remove the card from the page.
                 */
                if (result) {

                    alert("Doctor deleted successfully.");

                    card.remove();

                } else {

                    alert("Unable to delete doctor.");

                }

            } catch (error) {

                console.error(
                    "Error deleting doctor:",
                    error
                );

                alert(
                    "An error occurred while deleting the doctor."
                );
            }
        });

        actions.appendChild(deleteButton);
    }


    /*
     * =====================================================
     * PATIENT - NOT LOGGED IN
     * =====================================================
     */
    else if (role === "patient") {

        const bookButton = document.createElement("button");

        bookButton.textContent = "Book Now";
        bookButton.classList.add("book-btn");

        /*
         * Ask the patient to log in before booking.
         */
        bookButton.addEventListener("click", () => {

            alert(
                "Please log in before booking an appointment."
            );

        });

        actions.appendChild(bookButton);
    }


    /*
     * =====================================================
     * LOGGED-IN PATIENT
     * =====================================================
     */
    else if (role === "loggedPatient") {

        const bookButton = document.createElement("button");

        bookButton.textContent = "Book Now";
        bookButton.classList.add("book-btn");

        /*
         * Handle appointment booking.
         */
        bookButton.addEventListener("click", async () => {

            /*
             * Retrieve authentication token.
             */
            const token = localStorage.getItem("token");

            /*
             * Redirect if token is missing.
             */
            if (!token) {

                alert(
                    "Session expired. Please log in again."
                );

                window.location.href = "/";

                return;
            }

            try {

                /*
                 * Fetch the logged-in patient's details.
                 */
                const patient =
                    await getPatientDetails(token);

                /*
                 * Open the booking overlay with
                 * doctor and patient information.
                 */
                openBookingOverlay(
                    doctor,
                    patient
                );

            } catch (error) {

                console.error(
                    "Error fetching patient details:",
                    error
                );

                alert(
                    "Unable to load patient details."
                );
            }
        });

        actions.appendChild(bookButton);
    }


    /*
     * Append information and actions
     * to the doctor card.
     */
    card.appendChild(doctorInfo);
    card.appendChild(actions);

    /*
     * Return the completed card.
     */
    return card;
}