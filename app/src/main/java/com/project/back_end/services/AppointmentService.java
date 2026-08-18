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
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@org.springframework.stereotype.Service

public class AppointmentService {

     private static final Logger logger =
            LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final TokenService tokenService;
    private final Service service;

    // Constructor injection
    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            TokenService tokenService,
            Service service) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.tokenService = tokenService;
        this.service = service;
    }

    /**
     * Book a new appointment.
     *
     * @param appointment appointment to save
     * @return 1 if successful, 0 if an error occurs
     */
    @Transactional
    public int bookAppointment(Appointment appointment) {

        try {

            appointmentRepository.save(appointment);

            return 1;

        } catch (Exception e) {

            // logger.error("Error booking appointment", e);

            return 0;
        }
    }

    /**
     * Update an existing appointment.
     */
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(
            Appointment appointment) {

        Map<String, String> response = new HashMap<>();

        try {

            if (appointment == null || appointment.getId() == null) {

                response.put("message", "Invalid appointment");

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            // Check whether appointment exists
            Optional<Appointment> existingOptional =
                    appointmentRepository.findById(appointment.getId());

            if (existingOptional.isEmpty()) {

                response.put("message", "Appointment not found");

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(response);
            }

            Appointment existingAppointment =
                    existingOptional.get();

            // Make sure patient exists
            if (appointment.getPatient() == null
                    || appointment.getPatient().getId() == null) {

                response.put("message", "Patient information is missing");

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            // Make sure doctor exists
            if (appointment.getDoctor() == null
                    || appointment.getDoctor().getId() == null) {

                response.put("message", "Doctor information is missing");

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            // Check patient ownership
            if (existingAppointment.getPatient() == null
                    || !existingAppointment.getPatient()
                            .getId()
                            .equals(appointment.getPatient().getId())) {

                response.put(
                        "message",
                        "You are not authorized to update this appointment");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            // Validate appointment time
            if (appointment.getAppointmentTime() == null) {

                response.put(
                        "message",
                        "Appointment time cannot be empty");

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            LocalDateTime appointmentDateTime = appointment.getAppointmentTime();

            int validation = service.validateAppointment(
                    String.valueOf(appointment.getDoctor().getId()),
                    appointmentDateTime.toLocalDate().toString(),
                    appointmentDateTime.toLocalTime().toString()
);

            if (validation == -1) {

                response.put(
                        "message",
                        "Doctor not found");

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(response);

            } else if (validation == 0) {

                response.put(
                        "message",
                        "Selected appointment time is not available");

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(response);
            }

            // Update existing appointment
            existingAppointment.setDoctor(appointment.getDoctor());
            existingAppointment.setPatient(appointment.getPatient());
            existingAppointment.setAppointmentTime(
                    appointment.getAppointmentTime());

            if (appointment.getStatus() != null) {
                existingAppointment.setStatus(
                        appointment.getStatus());
            }

            appointmentRepository.save(existingAppointment);

            response.put(
                    "message",
                    "Appointment updated successfully");

            return ResponseEntity
                    .ok(response);

        } catch (Exception e) {

            logger.error("Error updating appointment", e);

            response.put(
                    "message",
                    "Error updating appointment");

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    /**
     * Cancel an appointment.
     *
     * The token is used to identify the patient who is
     * attempting to cancel the appointment.
     */
    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(
            long id,
            String token) {

        Map<String, String> response = new HashMap<>();

        try {

            // Find appointment
            Optional<Appointment> appointmentOptional =
                    appointmentRepository.findById(id);

            if (appointmentOptional.isEmpty()) {

                response.put(
                        "message",
                        "Appointment not found");

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(response);
            }

            Appointment appointment =
                    appointmentOptional.get();

            // Validate token
            String email;

            try {
                email = tokenService.extractEmail(token);
            } catch (Exception e) {

                response.put(
                        "message",
                        "Invalid or expired token");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            // Make sure appointment has a patient
            if (appointment.getPatient() == null) {

                response.put(
                        "message",
                        "Patient information not found");

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            // Check whether logged-in patient owns appointment
            if (!appointment.getPatient()
                    .getEmail()
                    .equalsIgnoreCase(email)) {

                response.put(
                        "message",
                        "You are not authorized to cancel this appointment");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            // Delete appointment
            appointmentRepository.delete(appointment);

            response.put(
                    "message",
                    "Appointment cancelled successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            logger.error("Error cancelling appointment", e);

            response.put(
                    "message",
                    "Error cancelling appointment");

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    /**
     * Get appointments for a doctor on a particular date.
     *
     * pname:
     *     Optional patient name filter.
     *
     * date:
     *     Date for which appointments are required.
     *
     * token:
     *     Doctor's JWT token.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAppointment(
            String pname,
            LocalDate date,
            String token) {

        Map<String, Object> response = new HashMap<>();

        try {

            // Extract doctor's email from token
            String email = tokenService.extractEmail(token);

            // Find doctor
            Doctor doctor = doctorRepository.findByEmail(email);

            if (doctor == null) {

                response.put(
                        "message",
                        "Doctor not found");

                response.put(
                        "appointments",
                        List.of());

                return response;
            }

            // Create date-time range
            LocalDateTime start =
                    date.atStartOfDay();

            LocalDateTime end =
                    date.atTime(LocalTime.MAX);

            List<Appointment> appointments;

            // If patient name is provided, filter by patient name
            if (pname != null
                    && !pname.trim().isEmpty()
                    && !"null".equalsIgnoreCase(pname)) {

                appointments =
                        appointmentRepository
                                .findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                                        doctor.getId(),
                                        pname.trim(),
                                        start,
                                        end);

            } else {

                appointments =
                        appointmentRepository
                                .findByDoctorIdAndAppointmentTimeBetween(
                                        doctor.getId(),
                                        start,
                                        end);
            }

            response.put(
                    "appointments",
                    appointments);

            return response;

        } catch (Exception e) {

            logger.error("Error retrieving appointments", e);

            response.put(
                    "message",
                    "Error loading appointments");

            response.put(
                    "appointments",
                    List.of());

            return response;
        }
    }

    /**
     * Change the status of an appointment.
     */
    @Transactional
    public ResponseEntity<Map<String, String>> changeStatus(
            long id,
            int status) {

        Map<String, String> response = new HashMap<>();

        try {

            Optional<Appointment> appointmentOptional =
                    appointmentRepository.findById(id);

            if (appointmentOptional.isEmpty()) {

                response.put(
                        "message",
                        "Appointment not found");

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(response);
            }

            Appointment appointment =
                    appointmentOptional.get();

            appointment.setStatus(status);

            appointmentRepository.save(appointment);

            response.put(
                    "message",
                    "Appointment status updated successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            logger.error(
                    "Error changing appointment status for ID: {}",
                    id,
                    e);

            response.put(
                    "message",
                    "Error updating appointment status");

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
}