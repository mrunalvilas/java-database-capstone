package com.project.back_end.services;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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


    /*
     * =========================================================
     * FILTER BY CONDITION
     * =========================================================
     *
     * condition:
     * "future" -> status 0
     * "past"   -> status 1
     */

    @Transactional(readOnly = true)
    public List<AppointmentDTO> filterByCondition(
            Long patientId,
            String condition) {

        try {

            int status;

            if ("future".equalsIgnoreCase(condition)) {

                status = 0;

            } else if ("past".equalsIgnoreCase(condition)) {

                status = 1;

            } else {

                logger.warn(
                        "Invalid appointment condition: {}",
                        condition
                );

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
                    .collect(Collectors.toList());

        } catch (Exception e) {

            logger.error(
                    "Error filtering appointments by condition",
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

    @Transactional(readOnly = true)
    public List<AppointmentDTO> filterByDoctor(
            Long patientId,
            String doctorName) {

        try {

            List<Appointment> appointments =
                    appointmentRepository
                            .findByPatient_IdAndDoctor_NameContainingIgnoreCase(
                                    patientId,
                                    doctorName
                            );


            return appointments
                    .stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {

            logger.error(
                    "Error filtering appointments by doctor: {}",
                    doctorName,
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

    public List<AppointmentDTO> filterByDoctorAndCondition(
        Long patientId,
        String doctorName,
        String condition) {

    try {

        Integer status;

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
                "Error filtering appointments for patient {} by doctor {}: {}",
                patientId,
                doctorName,
                e.getMessage(),
                e
        );

        return List.of();
    }
}


    /*
     * =========================================================
     * GET PATIENT DETAILS
     * =========================================================
     *
     * Extracts patient email from JWT and retrieves
     * the corresponding patient.
     */

    @Transactional(readOnly = true)
    public Patient getPatientDetails(
            String token) {

        try {

            /*
             * Extract email from JWT.
             */
            String email =
                    tokenService.extractEmail(token);


            /*
             * Find patient using email.
             */
            return patientRepository
                    .findByEmail(email)
                    .orElse(null);

        } catch (Exception e) {

            logger.error(
                    "Error retrieving patient details",
                    e
            );

            return null;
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
}