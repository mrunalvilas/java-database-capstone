package com.project.back_end.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.back_end.models.Patient;
import com.project.back_end.services.PatientService;
import com.project.back_end.services.Service;

// Change this import if your Login DTO is in a different package
import com.project.back_end.DTO.Login;

@RestController
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final Service service;

    // Constructor injection
    public PatientController(
            PatientService patientService,
            Service service) {

        this.patientService = patientService;
        this.service = service;
    }

    // ---------------------------------------------------------
    // 1. GET PATIENT DETAILS
    // ---------------------------------------------------------

    @GetMapping("/{token}")
    public ResponseEntity<?> getPatient(
            @PathVariable String token) {

        try {

            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "patient");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid or expired token"
                        ));
            }

            return patientService.getPatientDetails(token);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Internal server error"
                    ));
        }
    }

    // ---------------------------------------------------------
    // 2. CREATE PATIENT
    // ---------------------------------------------------------

    @PostMapping
    public ResponseEntity<Map<String, String>> createPatient(
            @RequestBody Patient patient) {

        try {

            // Check whether patient already exists
            boolean isValid =
                    service.validatePatient(patient);

            if (!isValid) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(Map.of(
                                "message",
                                "Patient with email id or phone no already exist"
                        ));
            }

            int result =
                    patientService.createPatient(patient);

            if (result == 1) {

                return ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(Map.of(
                                "message",
                                "Signup successful"
                        ));

            } else {

                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of(
                                "message",
                                "Internal server error"
                        ));
            }

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Internal server error"
                    ));
        }
    }

    // ---------------------------------------------------------
    // 3. PATIENT LOGIN
    // ---------------------------------------------------------

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody Login login) {

        return service.validatePatientLogin(login);
    }

    // ---------------------------------------------------------
    // 4. GET PATIENT APPOINTMENTS
    // ---------------------------------------------------------

    @GetMapping("/{id}/{token}")
    public ResponseEntity<?> getPatientAppointment(
            @PathVariable Long id,
            @PathVariable String token) {

        try {

            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "patient");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid or expired token"
                        ));
            }

            return ResponseEntity.ok(
                    patientService.getPatientAppointment(id)
            );

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Internal server error"
                    ));
        }
    }

    // ---------------------------------------------------------
    // 5. FILTER PATIENT APPOINTMENTS
    // ---------------------------------------------------------

    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<?> filterPatientAppointment(
            @PathVariable String condition,
            @PathVariable String name,
            @PathVariable String token) {

        try {

            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "patient");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid or expired token"
                        ));
            }

            return service.filterPatient(
                    condition,
                    name,
                    token
            );

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Internal server error"
                    ));
        }
    }
}