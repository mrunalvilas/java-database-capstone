package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

@org.springframework.stereotype.Service
public class Service {

    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public Service(
            TokenService tokenService,
            AdminRepository adminRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            DoctorService doctorService,
            PatientService patientService) {

        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    // =========================================================
    // 1. VALIDATE TOKEN
    // =========================================================

    public ResponseEntity<Map<String, String>> validateToken(
            String token,
            String user) {

        Map<String, String> response = new HashMap<>();

        try {

            boolean valid = tokenService.validateToken(token, user);

            if (valid) {
                response.put("message", "Token is valid");
                return ResponseEntity.ok(response);
            }

            response.put("message", "Invalid or expired token");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);

        } catch (Exception e) {

            response.put("message", "Invalid or expired token");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }
    }

    // =========================================================
    // 2. VALIDATE ADMIN
    // =========================================================

    public ResponseEntity<Map<String, String>> validateAdmin(
            Admin receivedAdmin) {

        Map<String, String> response = new HashMap<>();

        try {

            if (receivedAdmin == null ||
                    receivedAdmin.getUsername() == null ||
                    receivedAdmin.getPassword() == null) {

                response.put("message", "Username and password are required");

                return ResponseEntity
                        .badRequest()
                        .body(response);
            }

            Admin admin =
                    adminRepository.findByUsername(
                            receivedAdmin.getUsername());

            if (admin == null) {

                response.put("message", "Invalid username or password");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            if (!admin.getPassword()
                    .equals(receivedAdmin.getPassword())) {

                response.put("message", "Invalid username or password");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            String token =
                    tokenService.generateToken(
                            admin.getUsername());

            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("message", "Error while validating admin");

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // =========================================================
    // 3. FILTER DOCTORS
    // =========================================================

    public Map<String, Object> filterDoctor(
            String name,
            String specialty,
            String time) {

        if (name == null || name.trim().isEmpty()) {
            name = null;
        }

        if (specialty == null || specialty.trim().isEmpty()) {
            specialty = null;
        }

        if (time == null || time.trim().isEmpty()) {
            time = null;
        }

        // No filters
        if (name == null &&
                specialty == null &&
                time == null) {

            Map<String, Object> response = new HashMap<>();

            response.put("doctors", doctorService.getDoctors());

            return response;
        }

        // Name + Specialty + Time
        if (name != null &&
                specialty != null &&
                time != null) {

            return doctorService
                    .filterDoctorsByNameSpecilityandTime(
                            name,
                            specialty,
                            time);
        }

        // Name + Time
        if (name != null && time != null) {

            return doctorService
                    .filterDoctorByNameAndTime(
                            name,
                            time);
        }

        // Name + Specialty
        if (name != null && specialty != null) {

            return doctorService
                    .filterDoctorByNameAndSpecility(
                            name,
                            specialty);
        }

        // Specialty + Time
        if (specialty != null && time != null) {

            return doctorService
                    .filterDoctorByTimeAndSpecility(
                            specialty,
                            time);
        }

        // Name only
        if (name != null) {

            return doctorService
                    .findDoctorByName(name);
        }

        // Specialty only
        if (specialty != null) {

            return doctorService
                    .filterDoctorBySpecility(specialty);
        }

        // Time only
        return doctorService
                .filterDoctorsByTime(time);
    }

    // =========================================================
    // 4. VALIDATE APPOINTMENT
    // =========================================================

    public int validateAppointment(
        String doctorId,
        String date,
        String requestedTime) {

    try {

        if (doctorId == null ||
                date == null ||
                requestedTime == null) {
            return 0;
        }

        Long id = Long.parseLong(doctorId);

        LocalDate appointmentDate =
                LocalDate.parse(date);

        LocalTime appointmentTime;

        try {
            appointmentTime =
                    LocalTime.parse(requestedTime);
        } catch (Exception e) {

            // Supports values such as "10:00 AM"
            java.time.format.DateTimeFormatter formatter =
                    java.time.format.DateTimeFormatter.ofPattern(
                            "h:mm a");

            appointmentTime =
                    LocalTime.parse(
                            requestedTime.trim().toUpperCase(),
                            formatter);
        }

        Optional<Doctor> doctor =
                doctorRepository.findById(id);

        // Doctor does not exist
        if (doctor.isEmpty()) {
            return -1;
        }

        List<String> availableSlots =
                doctorService.getDoctorAvailability(
                        id,
                        appointmentDate);

        if (availableSlots == null ||
                availableSlots.isEmpty()) {
            return 0;
        }

        for (String slot : availableSlots) {

            if (slot == null) {
                continue;
            }

            LocalTime slotTime = null;

            try {

                slotTime =
                        LocalTime.parse(slot.trim());

            } catch (Exception e) {

                try {

                    java.time.format.DateTimeFormatter formatter =
                            java.time.format.DateTimeFormatter.ofPattern(
                                    "h:mm a");

                    slotTime =
                            LocalTime.parse(
                                    slot.trim().toUpperCase(),
                                    formatter);

                } catch (Exception ignored) {
                    // Ignore invalid slot
                }
            }

            if (slotTime != null &&
                    slotTime.equals(appointmentTime)) {

                return 1;
            }
        }

        return 0;

    } catch (Exception e) {

        return 0;
    }
}
    public int validateAppointment(
            Appointment appointment) {

        try {

            if (appointment == null ||
                    appointment.getDoctor() == null ||
                    appointment.getAppointmentTime() == null) {

                return 0;
            }

            Long doctorId =
                    appointment.getDoctor().getId();

            LocalDateTime appointmentDateTime =
                    appointment.getAppointmentTime();

            LocalDate date =
                    appointmentDateTime.toLocalDate();

            LocalTime requestedTime =
                    appointmentDateTime.toLocalTime();

            // Check whether doctor exists
            Optional<Doctor> doctor =
                    doctorRepository.findById(doctorId);

            if (doctor.isEmpty()) {
                return -1;
            }

            // Get doctor's available slots
            List<String> availableSlots =
                    doctorService.getDoctorAvailability(
                            doctorId,
                            date);

            if (availableSlots == null ||
                    availableSlots.isEmpty()) {

                return 0;
            }

            /*
             * Compare requested appointment time
             * with doctor's available time slots.
             *
             * Example:
             * requestedTime = 10:00
             * availableSlots = ["10:00", "11:00", "14:00"]
             */

            for (String slot : availableSlots) {

                if (slot == null) {
                    continue;
                }

                try {

                    LocalTime slotTime =
                            LocalTime.parse(slot);

                    if (slotTime.equals(requestedTime)) {
                        return 1;
                    }

                } catch (Exception ignored) {

                    /*
                     * Handles slots such as:
                     * "10:00 AM"
                     * "10 AM"
                     *
                     * if your Doctor model stores them
                     * in a different format.
                     */

                    String normalized =
                            slot.trim()
                                    .toUpperCase();

                    try {

                        java.time.format.DateTimeFormatter formatter =
                                java.time.format.DateTimeFormatter.ofPattern(
                                        "h:mm a");

                        LocalTime slotTime =
                                LocalTime.parse(
                                        normalized,
                                        formatter);

                        if (slotTime.equals(requestedTime)) {
                            return 1;
                        }

                    } catch (Exception ignoredAgain) {
                        // Ignore invalid slot format
                    }
                }
            }

            return 0;

        } catch (Exception e) {

            return 0;
        }
    }

    // =========================================================
    // 5. VALIDATE PATIENT
    // =========================================================

    public boolean validatePatient(
            Patient patient) {

        try {

            if (patient == null) {
                return false;
            }

            String email =
                    patient.getEmail();

            String phone =
                    patient.getPhone();

            Optional<Patient> existingPatient =
                    patientRepository
                            .findByEmailOrPhone(
                                    email,
                                    phone);

            // Patient already exists
            if (existingPatient.isPresent()) {
                return false;
            }

            // Patient does not exist
            return true;

        } catch (Exception e) {

            return false;
        }
    }

    // =========================================================
    // 6. VALIDATE PATIENT LOGIN
    // =========================================================

    public ResponseEntity<Map<String, String>> validatePatientLogin(
            Login login) {

        Map<String, String> response =
                new HashMap<>();

        try {

            if (login == null ||
                    login.getIdentifier() == null ||
                    login.getPassword() == null) {

                response.put(
                        "message",
                        "Email and password are required");

                return ResponseEntity
                        .badRequest()
                        .body(response);
            }

            String email =
                    login.getIdentifier();

            Optional<Patient> patientOptional =
                    patientRepository
                            .findByEmail(email);

            if (patientOptional.isEmpty()) {

                response.put(
                        "message",
                        "Invalid email or password");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            Patient patient =
                    patientOptional.get();

            if (!patient.getPassword()
                    .equals(login.getPassword())) {

                response.put(
                        "message",
                        "Invalid email or password");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            String token =
                    tokenService.generateToken(email);

            response.put("token", token);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put(
                    "message",
                    "Error while validating patient");

            return ResponseEntity
                    .status(
                            HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // =========================================================
    // 7. FILTER PATIENT APPOINTMENTS
    // =========================================================

    public ResponseEntity<Map<String, Object>> filterPatient(
            String condition,
            String name,
            String token) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            // Extract patient email from JWT
            String email =
                    tokenService.extractEmail(token);

            List<?> appointments;

            boolean hasCondition =
                    condition != null &&
                    !condition.trim().isEmpty();

            boolean hasDoctorName =
                    name != null &&
                    !name.trim().isEmpty();

            // Condition + Doctor name
            if (hasCondition && hasDoctorName) {

                appointments =
                        patientService
                                .filterByDoctorAndCondition(
                                        email,
                                        name,
                                        condition);

            }

            // Condition only
            else if (hasCondition) {

                appointments =
                        patientService
                                .filterByCondition(
                                        email,
                                        condition);

            }

            // Doctor name only
            else if (hasDoctorName) {

                appointments =
                        patientService
                                .filterByDoctorName(
                                        email,
                                        name);

            }

            // No filters
            else {

                appointments =
                        patientService
                                .getAllAppointments(email);
            }

            response.put(
                    "appointments",
                    appointments);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put(
                    "message",
                    "Error filtering patient appointments");

            return ResponseEntity
                    .status(
                            HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
}