package com.project.back_end.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.back_end.models.Admin;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repositories.AdminRepository;
import com.project.back_end.repositories.DoctorRepository;
import com.project.back_end.repositories.PatientRepository;
import com.project.back_end.services.TokenService;

@Service
public class Service {

    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PatientService patientService;


    /*
     * =========================================================
     * CONSTRUCTOR INJECTION
     * =========================================================
     */

    @Autowired
    public Service(
            TokenService tokenService,
            AdminRepository adminRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            PatientService patientService) {

        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.patientService = patientService;
    }


    /*
     * =========================================================
     * VALIDATE TOKEN
     * =========================================================
     *
     * Validates whether a JWT token belongs to the
     * expected role.
     */

    public String validateToken(
            String token,
            String role) {

        try {

            /*
             * Delegate token validation to TokenService.
             */
            boolean valid =
                    tokenService.validateToken(
                            token,
                            role
                    );

            if (valid) {
                return "";
            }

            return "Invalid or expired token.";

        } catch (Exception e) {

            return "Invalid or expired token.";
        }
    }


    /*
     * =========================================================
     * VALIDATE ADMIN
     * =========================================================
     *
     * Validates Admin login credentials and generates JWT.
     */

    public ResponseEntity<?> validateAdmin(
            String username,
            String password) {

        try {

            /*
             * Find admin using username.
             */
            Admin admin =
                    adminRepository
                            .findByUsername(username);

            /*
             * Admin does not exist.
             */
            if (admin == null) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid username or password.");
            }


            /*
             * Validate password.
             *
             * For production applications, passwords
             * should be stored using BCrypt rather than
             * plain text.
             */
            if (!admin.getPassword().equals(password)) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid username or password.");
            }


            /*
             * Generate JWT token.
             */
            String token =
                    tokenService.generateToken(
                            admin.getUsername(),
                            "admin"
                    );


            /*
             * Return token.
             */
            return ResponseEntity.ok(
                    new LoginResponse(token)
            );

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to process admin login.");
        }
    }


    /*
     * =========================================================
     * FILTER DOCTORS
     * =========================================================
     *
     * Filters doctors by name, specialty and time.
     */

    public List<Doctor> filterDoctor(
            String name,
            String specialty,
            String time) {

        /*
         * No filters.
         *
         * Return all doctors.
         */
        if (isEmpty(name)
                && isEmpty(specialty)
                && isEmpty(time)) {

            return doctorRepository.findAll();
        }


        /*
         * Filtering logic.
         *
         * Adjust these repository calls according
         * to your actual repository methods.
         */

        if (!isEmpty(name)
                && !isEmpty(specialty)
                && !isEmpty(time)) {

            return doctorRepository
                    .findByNameAndSpecializationAndAvailableTimes(
                            name,
                            specialty,
                            time
                    );
        }


        if (!isEmpty(name)
                && !isEmpty(specialty)) {

            return doctorRepository
                    .findByNameAndSpecialization(
                            name,
                            specialty
                    );
        }


        if (!isEmpty(name)
                && !isEmpty(time)) {

            return doctorRepository
                    .findByNameAndAvailableTimes(
                            name,
                            time
                    );
        }


        if (!isEmpty(specialty)
                && !isEmpty(time)) {

            return doctorRepository
                    .findBySpecializationAndAvailableTimes(
                            specialty,
                            time
                    );
        }


        if (!isEmpty(name)) {

            return doctorRepository
                    .findByNameContainingIgnoreCase(name);
        }


        if (!isEmpty(specialty)) {

            return doctorRepository
                    .findBySpecialization(
                            specialty
                    );
        }


        if (!isEmpty(time)) {

            return doctorRepository
                    .findByAvailableTimes(time);
        }


        return doctorRepository.findAll();
    }


    /*
     * =========================================================
     * VALIDATE APPOINTMENT
     * =========================================================
     *
     * Return values:
     *
     *  1  -> appointment time is available
     *  0  -> appointment time is unavailable
     * -1  -> doctor does not exist
     */

    public int validateAppointment(
            String doctorId,
            String date,
            String requestedTime) {

        /*
         * Find doctor.
         */
        Doctor doctor =
                doctorRepository
                        .findById(doctorId)
                        .orElse(null);


        /*
         * Doctor doesn't exist.
         */
        if (doctor == null) {
            return -1;
        }


        /*
         * Get available slots for the requested date.
         *
         * The exact implementation depends on
         * your Doctor model.
         */
        List<String> availableSlots =
                doctor.getAvailableTimes();


        /*
         * Check requested appointment time.
         */
        if (availableSlots != null) {

            for (String slot : availableSlots) {

                if (slot.equals(requestedTime)) {
                    return 1;
                }
            }
        }


        /*
         * Requested time is unavailable.
         */
        return 0;
    }


    /*
     * =========================================================
     * VALIDATE PATIENT
     * =========================================================
     *
     * Ensures email and phone are unique.
     */

    public boolean validatePatient(
            String email,
            String phone) {

        /*
         * Check email.
         */
        if (patientRepository
                .findByEmail(email)
                .isPresent()) {

            return false;
        }


        /*
         * Check phone.
         */
        if (patientRepository
                .findByPhone(phone)
                .isPresent()) {

            return false;
        }


        /*
         * Patient can be registered.
         */
        return true;
    }


    /*
     * =========================================================
     * VALIDATE PATIENT LOGIN
     * =========================================================
     */

    public ResponseEntity<?> validatePatientLogin(
            String email,
            String password) {

        try {

            /*
             * Find patient by email.
             */
            Patient patient =
                    patientRepository
                            .findByEmail(email)
                            .orElse(null);


            /*
             * Patient doesn't exist.
             */
            if (patient == null) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid email or password.");
            }


            /*
             * Validate password.
             */
            if (!patient.getPassword()
                    .equals(password)) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid email or password.");
            }


            /*
             * Generate JWT.
             */
            String token =
                    tokenService.generateToken(
                            patient.getEmail(),
                            "patient"
                    );


            return ResponseEntity.ok(
                    new LoginResponse(token)
            );

        } catch (Exception e) {

            return ResponseEntity
                    .status(
                            HttpStatus.INTERNAL_SERVER_ERROR
                    )
                    .body("Unable to process login.");
        }
    }


    /*
     * =========================================================
     * FILTER PATIENT APPOINTMENTS
     * =========================================================
     */

    public Object filterPatient(
            String token,
            String condition,
            String doctorName) {

        /*
         * Extract patient email from JWT.
         */
        String email =
                tokenService.extractEmail(token);


        /*
         * No filters.
         */
        if (isEmpty(condition)
                && isEmpty(doctorName)) {

            return patientService
                    .getAllAppointments(email);
        }


        /*
         * Both filters.
         */
        if (!isEmpty(condition)
                && !isEmpty(doctorName)) {

            return patientService
                    .filterAppointments(
                            email,
                            condition,
                            doctorName
                    );
        }


        /*
         * Condition only.
         */
        if (!isEmpty(condition)) {

            return patientService
                    .filterByCondition(
                            email,
                            condition
                    );
        }


        /*
         * Doctor name only.
         */
        return patientService
                .filterByDoctorName(
                        email,
                        doctorName
                );
    }


    /*
     * =========================================================
     * HELPER METHOD
     * =========================================================
     */

    private boolean isEmpty(String value) {

        return value == null
                || value.trim().isEmpty()
                || value.equalsIgnoreCase("null");
    }
}