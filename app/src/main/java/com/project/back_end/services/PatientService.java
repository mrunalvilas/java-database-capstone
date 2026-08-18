package com.project.back_end.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.PatientRepository;

@Service
public class PatientService {

    private static final Logger logger =
            LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;


    /*
     * =========================================================
     * CONSTRUCTOR INJECTION
     * =========================================================
     */

    public PatientService(
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository,
            TokenService tokenService) {

        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }


    /*
     * =========================================================
     * CREATE PATIENT
     * =========================================================
     *
     * Saves a new patient.
     *
     * Returns:
     * 1 -> successful
     * 0 -> failed
     */

    public int createPatient(Patient patient) {

        try {

            patientRepository.save(patient);

            return 1;

        } catch (Exception e) {

            logger.error(
                    "Error while creating patient",
                    e
            );

            return 0;
        }
    }


    public List<AppointmentDTO> filterByDoctorAndCondition(
        String email,
        String doctorName,
        String condition) {

    try {

        Patient patient =
                patientRepository.findByEmail(email)
                        .orElse(null);

        if (patient == null) {
            return List.of();
        }

        Long patientId = patient.getId();

        int status;

        if ("future".equalsIgnoreCase(condition)) {
            status = 0;
        } else if ("past".equalsIgnoreCase(condition)) {
            status = 1;
        } else {
            return List.of();
        }

        List<Appointment> appointments =
                appointmentRepository
                        .findByDoctor_NameContainingIgnoreCaseAndPatient_IdAndStatus(
                                doctorName,
                                patientId,
                                status
                        );

        return appointments
                .stream()
                .map(this::convertToDTO)
                .toList();

    } catch (Exception e) {

        logger.error(
                "Error filtering appointments by doctor and condition for patient: {}",
                email,
                e
        );

        return List.of();
    }
}


    /*
     * =========================================================
     * GET PATIENT APPOINTMENTS
     * =========================================================
     *
     * Retrieves all appointments belonging to a patient.
     */

    public List<AppointmentDTO> getPatientAppointment(Long patientId) {

    try {
        List<Appointment> appointments =
                appointmentRepository.findByPatientId(patientId);

        return appointments
                .stream()
                .map(this::convertToDTO)
                .toList();

    } catch (Exception e) {

        logger.error(
                "Error fetching appointments for patient: {}",
                patientId,
                e
        );

        return List.of();
    }
}


public List<AppointmentDTO> filterAppointments(
        String email,
        String condition,
        String doctorName) {

    try {

        // Find patient using email
        Optional<Patient> patientOptional =
                patientRepository.findByEmail(email);

        if (patientOptional.isEmpty()) {
            return List.of();
        }

        Patient patient = patientOptional.get();

        Long patientId = patient.getId();

        // Convert condition to appointment status
        int status;

        if ("future".equalsIgnoreCase(condition)) {
            status = 0;
        } else if ("past".equalsIgnoreCase(condition)) {
            status = 1;
        } else {
            return List.of();
        }

        // Find appointments by doctor, patient and status
        List<Appointment> appointments =
                appointmentRepository
                        .findByPatient_IdAndDoctor_NameContainingIgnoreCaseAndStatus(
                                patientId,
                                doctorName,
                                status
                        );

        return appointments
                .stream()
                .map(this::convertToDTO)
                .toList();

    } catch (Exception e) {

        logger.error(
                "Error filtering appointments for patient email: {} and doctor: {}",
                email,
                doctorName,
                e
        );

        return List.of();
    }
}




    /*
     * =========================================================
     * FILTER BY CONDITION
     * =========================================================
     *
     * condition:
     * "future" -> status 0
     * "past"   -> status 1
     */

    public List<AppointmentDTO> filterByCondition(
        String email,
        String condition) {

    try {

        // Find patient using email
        Optional<Patient> patientOptional =
                patientRepository.findByEmail(email);

        if (patientOptional.isEmpty()) {
            return List.of();
        }

        Patient patient = patientOptional.get();

        Long patientId = patient.getId();

        int status;

        if ("future".equalsIgnoreCase(condition)) {
            status = 0;
        } else if ("past".equalsIgnoreCase(condition)) {
            status = 1;
        } else {
            return List.of();
        }

        List<Appointment> appointments =
                appointmentRepository
                        .findByPatient_IdAndStatusOrderByAppointmentTimeAsc(
                                patientId,
                                status
                        );

        return appointments
                .stream()
                .map(this::convertToDTO)
                .toList();

    } catch (Exception e) {

        logger.error(
                "Error filtering appointments for patient email: {}",
                email,
                e
        );

        return List.of();
    }
}


    /*
     * =========================================================
     * FILTER BY DOCTOR
     * =========================================================
     */

   public List<AppointmentDTO> filterByDoctorName(
        String email,
        String doctorName) {

    try {

        // Find patient using email
        Optional<Patient> patientOptional =
                patientRepository.findByEmail(email);

        if (patientOptional.isEmpty()) {
            return List.of();
        }

        Patient patient = patientOptional.get();

        Long patientId = patient.getId();

        // Find appointments by doctor name and patient ID
        List<Appointment> appointments =
                appointmentRepository
                        .findByPatient_IdAndDoctor_NameContainingIgnoreCase(
                                patientId,
                                doctorName
                        );

        return appointments
                .stream()
                .map(this::convertToDTO)
                .toList();

    } catch (Exception e) {

        logger.error(
                "Error filtering appointments by doctor for patient email: {}",
                email,
                e
        );

        return List.of();
    }
}
    /*
     * =========================================================
     * FILTER BY DOCTOR + CONDITION
     * =========================================================
     */



    /*
     * =========================================================
     * GET PATIENT DETAILS
     * =========================================================
     *
     * Extracts patient email from JWT and retrieves
     * the corresponding patient.
     */

     public ResponseEntity<?> getPatientDetails(String email) {
        try {
            Optional<Patient> patient = patientRepository.findByEmail(email);
    
            if (patient == null) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Patient not found"));
            }
    
            return ResponseEntity.ok(patient);
    
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }


    /*
     * =========================================================
     * APPOINTMENT → DTO
     * =========================================================
     *
     * Converts internal Appointment entity into
     * an AppointmentDTO exposed to the frontend.
     */

    private AppointmentDTO convertToDTO(Appointment appointment) {

    AppointmentDTO dto = new AppointmentDTO();

    dto.setId(appointment.getId());

    // Doctor details
    dto.setDoctorId(
            appointment.getDoctor().getId()
    );

    dto.setDoctorName(
            appointment.getDoctor().getName()
    );

    // Patient details
    dto.setPatientId(
            appointment.getPatient().getId()
    );

    dto.setPatientName(
            appointment.getPatient().getName()
    );

    // Appointment details
    dto.setAppointmentTime(
            appointment.getAppointmentTime()
    );

    dto.setAppointmentDate(
            appointment.getAppointmentDate()
    );

    dto.setAppointmentTimeOnly(
            appointment.getAppointmentTimeOnly()
    );

    dto.setStatus(
            appointment.getStatus()
    );

    return dto;
}

public List<AppointmentDTO> getAllAppointments(String token) {

    try {

        // Extract patient email from JWT
        String email = tokenService.extractEmail(token);

        if (email == null || email.isBlank()) {
            return List.of();
        }

        // Find patient by email
        Optional<Patient> patientOptional =
                patientRepository.findByEmail(email);

        if (patientOptional.isEmpty()) {
            return List.of();
        }

        Patient patient = patientOptional.get();

        // Get patient ID
        Long patientId = patient.getId();

        // Get all appointments
        List<Appointment> appointments =
                appointmentRepository.findByPatient_Id(patientId);

        // Convert to DTO
        return appointments
                .stream()
                .map(this::convertToDTO)
                .toList();

    } catch (Exception e) {

        logger.error(
                "Error getting appointments for patient",
                e
        );

        return List.of();
    }
}
}