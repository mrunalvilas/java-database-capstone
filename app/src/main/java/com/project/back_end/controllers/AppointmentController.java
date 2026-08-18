package com.project.back_end.controllers;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.back_end.models.Appointment;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.Service;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final Service service;

    // Constructor injection
    public AppointmentController(
            AppointmentService appointmentService,
            Service service) {

        this.appointmentService = appointmentService;
        this.service = service;
    }

    /**
     * Get appointments for a doctor on a specific date.
     *
     * GET /appointments/{date}/{patientName}/{token}
     */
    @GetMapping("/{date}/{patientName}/{token}")
    public ResponseEntity<?> getAppointments(
            @PathVariable LocalDate date,
            @PathVariable String patientName,
            @PathVariable String token) {

        // Validate doctor token
        ResponseEntity<Map<String, String>> tokenResponse =
                service.validateToken(token, "doctor");

        if (!tokenResponse.getStatusCode().is2xxSuccessful()) {
            return tokenResponse;
        }

        // Get appointments
        Map<String, Object> response =
                appointmentService.getAppointment(
                        patientName,
                        date,
                        token
                );

        return ResponseEntity.ok(response);
    }

    /**
     * Book a new appointment.
     *
     * POST /appointments/{token}
     */
    @PostMapping("/{token}")
    public ResponseEntity<?> bookAppointment(
            @Valid @RequestBody Appointment appointment,
            @PathVariable String token) {

        // Validate patient token
        ResponseEntity<Map<String, String>> tokenResponse =
                service.validateToken(token, "patient");

        if (!tokenResponse.getStatusCode().is2xxSuccessful()) {
            return tokenResponse;
        }

        // Validate appointment
        int validationResult =
                service.validateAppointment(appointment);

        if (validationResult == -1) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message",
                            "Doctor not found"
                    ));
        }

        if (validationResult == 0) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message",
                            "Appointment time is not available"
                    ));
        }

        // Book appointment
        int result =
                appointmentService.bookAppointment(appointment);

        if (result == 1) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message",
                            "Appointment booked successfully"
                    ));
        }

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "message",
                        "Error while booking appointment"
                ));
    }

    /**
     * Update an existing appointment.
     *
     * PUT /appointments/{token}
     */
    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateAppointment(
            @PathVariable String token,
            @Valid @RequestBody Appointment appointment) {

        // Validate patient token
        ResponseEntity<Map<String, String>> tokenResponse =
                service.validateToken(token, "patient");

        if (!tokenResponse.getStatusCode().is2xxSuccessful()) {
            return tokenResponse;
        }

        // Update appointment
        return appointmentService.updateAppointment(appointment);
    }

    /**
     * Cancel an appointment.
     *
     * DELETE /appointments/{id}/{token}
     */
    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> cancelAppointment(
            @PathVariable long id,
            @PathVariable String token) {

        // Validate patient token
        ResponseEntity<Map<String, String>> tokenResponse =
                service.validateToken(token, "patient");

        if (!tokenResponse.getStatusCode().is2xxSuccessful()) {
            return tokenResponse;
        }

        // Cancel appointment
        return appointmentService.cancelAppointment(
                id,
                token
        );
    }
}