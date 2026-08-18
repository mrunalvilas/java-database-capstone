// doctorServices.js

/*
 * Import the base API URL from the configuration file.
 */
import { API_BASE_URL } from "./config.js";

/*
 * Base API endpoint for doctor-related operations.
 */
const DOCTOR_API = `${API_BASE_URL}/doctors`;


/*
 * =========================================================
 * GET ALL DOCTORS
 * =========================================================
 *
 * Fetches all doctors from the backend.
 */
export async function getDoctors() {

    try {

        const response = await fetch(DOCTOR_API);

        const data = await response.json();

        return data.doctors || [];

    } catch (error) {

        console.error(
            "Error fetching doctors:",
            error
        );

        return [];
    }
}


/*
 * =========================================================
 * DELETE DOCTOR
 * =========================================================
 *
 * Deletes a doctor using the doctor ID and authentication token.
 */
export async function deleteDoctor(
    doctorId,
    token
) {

    try {

        const response = await fetch(
            `${DOCTOR_API}/${doctorId}/${token}`,
            {
                method: "DELETE"
            }
        );

        const data = await response.json();

        return {
            success: response.ok,
            message: data.message
        };

    } catch (error) {

        console.error(
            "Error deleting doctor:",
            error
        );

        return {
            success: false,
            message: "Failed to delete doctor."
        };
    }
}


/*
 * =========================================================
 * SAVE DOCTOR
 * =========================================================
 *
 * Creates a new doctor using a POST request.
 */
export async function saveDoctor(
    doctor,
    token
) {

    try {

        const response = await fetch(
            `${DOCTOR_API}/${token}`,
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(doctor)
            }
        );

        const data = await response.json();

        return {
            success: response.ok,
            message: data.message
        };

    } catch (error) {

        console.error(
            "Error saving doctor:",
            error
        );

        return {
            success: false,
            message: "Failed to save doctor."
        };
    }
}


/*
 * =========================================================
 * FILTER DOCTORS
 * =========================================================
 *
 * Fetches doctors based on:
 * - Name
 * - Available time
 * - Specialty
 */
export async function filterDoctors(
    name = "",
    time = "",
    specialty = ""
) {

    try {

        /*
         * Encode values so spaces and special characters
         * don't break the URL.
         */
        const encodedName =
            encodeURIComponent(name);

        const encodedTime =
            encodeURIComponent(time);

        const encodedSpecialty =
            encodeURIComponent(specialty);

        /*
         * Build the filter endpoint.
         */
        const response = await fetch(
            `${DOCTOR_API}/filter/${encodedName}/${encodedTime}/${encodedSpecialty}`,
            {
                method: "GET"
            }
        );


        /*
         * Check whether the API request was successful.
         */
        if (response.ok) {

            const data = await response.json();

            return data;

        } else {

            console.error(
                "Failed to filter doctors:",
                response.status
            );

            return {
                doctors: []
            };
        }

    } catch (error) {

        console.error(
            "Error filtering doctors:",
            error
        );

        alert(
            "Unable to filter doctors. Please try again."
        );

        return {
            doctors: []
        };
    }
}