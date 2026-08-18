package com.project.back_end.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.back_end.models.Prescription;
import com.project.back_end.repo.PrescriptionRepository;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;

    // Constructor Injection
    public PrescriptionService(
            PrescriptionRepository prescriptionRepository) {

        this.prescriptionRepository = prescriptionRepository;
    }


    // ============================================================
    // SAVE PRESCRIPTION
    // ============================================================

    public ResponseEntity<Map<String, String>> savePrescription(
            Prescription prescription) {

        Map<String, String> response =
                new HashMap<>();

        try {

            // Check whether appointment ID is available
            if (prescription == null
                    || prescription.getAppointmentId() == null) {

                response.put(
                        "message",
                        "Appointment ID is required"
                );

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            Long appointmentId =
                    prescription.getAppointmentId();

            // Check if prescription already exists
            List<Prescription> existingPrescriptions =
                    prescriptionRepository
                            .findByAppointmentId(
                                    appointmentId
                            );

            if (existingPrescriptions != null
                    && !existingPrescriptions.isEmpty()) {

                response.put(
                        "message",
                        "Prescription already exists for this appointment"
                );

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            // Save prescription
            prescriptionRepository.save(prescription);

            response.put(
                    "message",
                    "Prescription saved"
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "message",
                    "Error saving prescription"
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }


    // ============================================================
    // GET PRESCRIPTION
    // ============================================================

    public ResponseEntity<Map<String, Object>> getPrescription(
            Long appointmentId) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            if (appointmentId == null) {

                response.put(
                        "message",
                        "Appointment ID is required"
                );

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            List<Prescription> prescriptions =
                    prescriptionRepository
                            .findByAppointmentId(
                                    appointmentId
                            );

            if (prescriptions == null
                    || prescriptions.isEmpty()) {

                response.put(
                        "message",
                        "No prescription found"
                );

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(response);
            }

            response.put(
                    "prescriptions",
                    prescriptions
            );

            return ResponseEntity
                    .ok(response);

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "message",
                    "Error fetching prescription"
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
}