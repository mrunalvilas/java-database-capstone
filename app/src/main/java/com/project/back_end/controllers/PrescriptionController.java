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

import com.project.back_end.models.Prescription;
import com.project.back_end.services.PrescriptionService;
import com.project.back_end.services.Service;

@RestController
@RequestMapping("${api.path}prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final Service service;

    // Constructor injection
    public PrescriptionController(
            PrescriptionService prescriptionService,
            Service service) {

        this.prescriptionService = prescriptionService;
        this.service = service;
    }

    // ---------------------------------------------------------
    // 1. SAVE PRESCRIPTION
    // ---------------------------------------------------------

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> savePrescription(
            @RequestBody Prescription prescription,
            @PathVariable String token) {

        try {

            // Validate doctor token
            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "doctor");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid or expired token"
                        ));
            }

            // Save prescription
            return prescriptionService.savePrescription(prescription);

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
    // 2. GET PRESCRIPTION BY APPOINTMENT ID
    // ---------------------------------------------------------

    @GetMapping("/{appointmentId}/{token}")
    public ResponseEntity<Map<String, Object>> getPrescription(
            @PathVariable Long appointmentId,
            @PathVariable String token) {

        try {

            // Validate doctor token
            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "doctor");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                Map<String, Object> response = Map.of(
                        "message",
                        "Invalid or expired token"
                );

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            // Retrieve prescription
            return prescriptionService.getPrescription(
                    appointmentId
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