// doctorDashboard.js

/*
 * Import the function used to fetch appointments
 * from the backend.
 */
import {
    getAllAppointments
} from "./appointmentServices.js";

/*
 * Import the function used to create a patient
 * table row.
 */
import {
    createPatientRow
} from "./patientRow.js";


/*
 * =========================================================
 * DOM ELEMENTS
 * =========================================================
 */

/*
 * Get the table body where patient rows
 * will be rendered.
 */
const tableBody =
    document.getElementById("patientTableBody");


/*
 * Search bar.
 */
const searchBar =
    document.getElementById("searchBar");


/*
 * Today button.
 */
const todayButton =
    document.getElementById("todayButton");


/*
 * Date picker.
 */
const datePicker =
    document.getElementById("datePicker");


/*
 * =========================================================
 * INITIAL VALUES
 * =========================================================
 */

/*
 * Get today's date in YYYY-MM-DD format.
 */
let selectedDate =
    new Date().toISOString().split("T")[0];


/*
 * Get authentication token from localStorage.
 */
const token =
    localStorage.getItem("token");


/*
 * Patient name filter.
 *
 * "null" is used because the backend expects
 * null when no patient name is provided.
 */
let patientName = null;


/*
 * =========================================================
 * SEARCH PATIENTS
 * =========================================================
 */

if (searchBar) {

    searchBar.addEventListener(
        "input",
        () => {

            /*
             * Get and clean search value.
             */
            const value =
                searchBar.value.trim();


            /*
             * Use the entered name as the filter.
             *
             * If empty, reset to null.
             */
            patientName =
                value !== ""
                    ? value
                    : null;


            /*
             * Reload appointments with
             * the updated patient filter.
             */
            loadAppointments();
        }
    );
}


/*
 * =========================================================
 * TODAY BUTTON
 * =========================================================
 */

if (todayButton) {

    todayButton.addEventListener(
        "click",
        () => {

            /*
             * Reset selected date to today.
             */
            selectedDate =
                new Date()
                    .toISOString()
                    .split("T")[0];


            /*
             * Update date picker.
             */
            if (datePicker) {
                datePicker.value = selectedDate;
            }


            /*
             * Load today's appointments.
             */
            loadAppointments();
        }
    );
}


/*
 * =========================================================
 * DATE PICKER
 * =========================================================
 */

if (datePicker) {

    datePicker.addEventListener(
        "change",
        () => {

            /*
             * Get selected date.
             */
            selectedDate =
                datePicker.value;


            /*
             * Reload appointments for
             * the selected date.
             */
            loadAppointments();
        }
    );
}


/*
 * =========================================================
 * LOAD APPOINTMENTS
 * =========================================================
 */

async function loadAppointments() {

    /*
     * Check whether the user has a token.
     */
    if (!token) {

        if (tableBody) {

            tableBody.innerHTML = `
                <tr>
                    <td colspan="5">
                        Session expired.
                        Please log in again.
                    </td>
                </tr>
            `;
        }

        return;
    }


    try {

        /*
         * Fetch appointments using:
         * - selected date
         * - patient name
         * - authentication token
         */
        const appointments =
            await getAllAppointments(
                selectedDate,
                patientName,
                token
            );


        /*
         * Clear existing table rows.
         */
        if (tableBody) {
            tableBody.innerHTML = "";
        }


        /*
         * Handle empty result.
         */
        if (
            !appointments ||
            appointments.length === 0
        ) {

            if (tableBody) {

                tableBody.innerHTML = `
                    <tr>
                        <td colspan="5">
                            No Appointments found for today.
                        </td>
                    </tr>
                `;
            }

            return;
        }


        /*
         * Create a row for every appointment.
         */
        appointments.forEach(
            appointment => {

                /*
                 * Create a patient object containing
                 * the information needed by createPatientRow().
                 */
                const patient = {

                    id: appointment.patientId,

                    name: appointment.patientName,

                    phone: appointment.patientPhone,

                    email: appointment.patientEmail

                };


                /*
                 * Create the table row.
                 */
                const row =
                    createPatientRow(
                        patient,
                        appointment
                    );


                /*
                 * Add row to the table.
                 */
                if (tableBody) {
                    tableBody.appendChild(row);
                }
            }
        );

    } catch (error) {

        /*
         * Log error for debugging.
         */
        console.error(
            "Error loading appointments:",
            error
        );


        /*
         * Show error message in the table.
         */
        if (tableBody) {

            tableBody.innerHTML = `
                <tr>
                    <td colspan="5">
                        Error loading appointments.
                        Try again later.
                    </td>
                </tr>
            `;
        }
    }
}


/*
 * =========================================================
 * PAGE INITIALIZATION
 * =========================================================
 */

document.addEventListener(
    "DOMContentLoaded",
    () => {

        /*
         * Set the date picker to today's date.
         */
        if (datePicker) {
            datePicker.value = selectedDate;
        }


        /*
         * Render common page content.
         */
        if (typeof renderContent === "function") {
            renderContent();
        }


        /*
         * Load today's appointments.
         */
        loadAppointments();
    }
);