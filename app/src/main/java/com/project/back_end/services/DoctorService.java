package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.DTO.Login;


@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository,
            TokenService tokenService) {

        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    // ============================================================
    // 1. GET DOCTOR AVAILABILITY
    // ============================================================

    @Transactional(readOnly = true)
    public List<String> getDoctorAvailability(
            Long doctorId,
            LocalDate date) {

        try {
            Optional<Doctor> doctorOptional =
                    doctorRepository.findById(doctorId);

            if (doctorOptional.isEmpty()) {
                return List.of();
            }

            Doctor doctor = doctorOptional.get();

            /*
             * Change getAvailableTimes() below if your Doctor model
             * uses a different getter name.
             */
            List<String> availableSlots =
                    new ArrayList<>(doctor.getAvailableTimes());

            LocalDateTime start =
                    date.atStartOfDay();

            LocalDateTime end =
                    date.plusDays(1).atStartOfDay();

            List<Appointment> appointments =
                    appointmentRepository
                            .findByDoctorIdAndAppointmentTimeBetween(
                                    doctorId,
                                    start,
                                    end
                            );

            /*
             * Remove already booked appointment times.
             */
            for (Appointment appointment : appointments) {

                if (appointment.getAppointmentTime() != null) {

                    String bookedTime =
                            appointment
                                    .getAppointmentTimeOnly()
                                    .toString();

                    availableSlots.remove(bookedTime);
                }
            }

            return availableSlots;

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }


    // ============================================================
    // 2. SAVE DOCTOR
    // ============================================================

    @Transactional
    public int saveDoctor(Doctor doctor) {

        try {

            Doctor existingDoctor =
                    doctorRepository.findByEmail(
                            doctor.getEmail()
                    );

            if (existingDoctor != null) {
                return -1;
            }

            doctorRepository.save(doctor);

            return 1;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


    // ============================================================
    // 3. UPDATE DOCTOR
    // ============================================================

    @Transactional
    public int updateDoctor(Doctor doctor) {

        try {

            if (doctor == null || doctor.getId() == null) {
                return -1;
            }

            Optional<Doctor> existingDoctor =
                    doctorRepository.findById(
                            doctor.getId()
                    );

            if (existingDoctor.isEmpty()) {
                return -1;
            }

            doctorRepository.save(doctor);

            return 1;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


    // ============================================================
    // 4. GET ALL DOCTORS
    // ============================================================

    @Transactional(readOnly = true)
    public List<Doctor> getDoctors() {

        try {
            return doctorRepository.findAll();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }


    // ============================================================
    // 5. DELETE DOCTOR
    // ============================================================

    @Transactional
    public int deleteDoctor(long id) {

        try {

            Optional<Doctor> doctor =
                    doctorRepository.findById(id);

            if (doctor.isEmpty()) {
                return -1;
            }

            /*
             * Delete appointments belonging to the doctor first.
             */
            appointmentRepository.deleteAllByDoctorId(id);

            /*
             * Then delete the doctor.
             */
            doctorRepository.deleteById(id);

            return 1;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


    // ============================================================
    // 6. VALIDATE DOCTOR LOGIN
    // ============================================================

    public ResponseEntity<Map<String, String>> validateDoctor(
            Login login) {

        Map<String, String> response =
                new HashMap<>();

        try {

            Doctor doctor =
                    doctorRepository.findByEmail(
                            login.getIdentifier()
                    );

            if (doctor == null) {

                response.put(
                        "message",
                        "Invalid email or password"
                );

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            if (!doctor.getPassword()
                    .equals(login.getPassword())) {

                response.put(
                        "message",
                        "Invalid email or password"
                );

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            String token =
                    tokenService.generateToken(
                            doctor.getEmail()
                    );

            response.put("token", token);
            response.put("message", "Login successful");

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "message",
                    "Internal server error"
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }


    // ============================================================
    // 7. FIND DOCTOR BY NAME
    // ============================================================

    @Transactional(readOnly = true)
    public Map<String, Object> findDoctorByName(
            String name) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            List<Doctor> doctors =
                    doctorRepository.findByNameLike(name);

            response.put("doctors", doctors);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "doctors",
                    List.of()
            );

            return response;
        }
    }


    // ============================================================
    // 8. FILTER BY NAME + SPECIALTY + TIME
    // ============================================================

    @Transactional(readOnly = true)
    public Map<String, Object>
    filterDoctorsByNameSpecilityandTime(
            String name,
            String specialty,
            String amOrPm) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            List<Doctor> doctors =
                    doctorRepository
                            .findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(
                                    name,
                                    specialty
                            );

            doctors =
                    filterDoctorByTime(
                            doctors,
                            amOrPm
                    );

            response.put("doctors", doctors);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "doctors",
                    List.of()
            );

            return response;
        }
    }


    // ============================================================
    // 9. FILTER BY NAME + TIME
    // ============================================================

    @Transactional(readOnly = true)
    public Map<String, Object>
    filterDoctorByNameAndTime(
            String name,
            String amOrPm) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            List<Doctor> doctors =
                    doctorRepository.findByNameLike(name);

            doctors =
                    filterDoctorByTime(
                            doctors,
                            amOrPm
                    );

            response.put("doctors", doctors);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "doctors",
                    List.of()
            );

            return response;
        }
    }


    // ============================================================
    // 10. FILTER BY NAME + SPECIALTY
    // ============================================================

    @Transactional(readOnly = true)
    public Map<String, Object>
    filterDoctorByNameAndSpecility(
            String name,
            String specilty) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            List<Doctor> doctors =
                    doctorRepository
                            .findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(
                                    name,
                                    specilty
                            );

            response.put("doctors", doctors);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "doctors",
                    List.of()
            );

            return response;
        }
    }


    // ============================================================
    // 11. FILTER BY SPECIALTY + TIME
    // ============================================================

    @Transactional(readOnly = true)
    public Map<String, Object>
    filterDoctorByTimeAndSpecility(
            String specilty,
            String amOrPm) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            List<Doctor> doctors =
                    doctorRepository
                            .findBySpecialtyIgnoreCase(
                                    specilty
                            );

            doctors =
                    filterDoctorByTime(
                            doctors,
                            amOrPm
                    );

            response.put("doctors", doctors);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "doctors",
                    List.of()
            );

            return response;
        }
    }


    // ============================================================
    // 12. FILTER BY SPECIALTY
    // ============================================================

    @Transactional(readOnly = true)
    public Map<String, Object>
    filterDoctorBySpecility(
            String specilty) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            List<Doctor> doctors =
                    doctorRepository
                            .findBySpecialtyIgnoreCase(
                                    specilty
                            );

            response.put("doctors", doctors);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "doctors",
                    List.of()
            );

            return response;
        }
    }


    // ============================================================
    // 13. FILTER ALL DOCTORS BY TIME
    // ============================================================

    @Transactional(readOnly = true)
    public Map<String, Object>
    filterDoctorsByTime(
            String amOrPm) {

        Map<String, Object> response =
                new HashMap<>();

        try {

            List<Doctor> doctors =
                    doctorRepository.findAll();

            doctors =
                    filterDoctorByTime(
                            doctors,
                            amOrPm
                    );

            response.put("doctors", doctors);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.put(
                    "doctors",
                    List.of()
            );

            return response;
        }
    }


    // ============================================================
    // 14. PRIVATE TIME FILTER
    // ============================================================

    private List<Doctor> filterDoctorByTime(
            List<Doctor> doctors,
            String amOrPm) {

        if (doctors == null || amOrPm == null) {
            return List.of();
        }

        String requestedPeriod =
                amOrPm.trim().toUpperCase();

        if (!requestedPeriod.equals("AM")
                && !requestedPeriod.equals("PM")) {

            return List.of();
        }

        return doctors.stream()
                .filter(doctor -> {

                    if (doctor.getAvailableTimes() == null) {
                        return false;
                    }

                    return doctor.getAvailableTimes()
                            .stream()
                            .anyMatch(time -> {

                                try {

                                    LocalTime localTime =
                                            LocalTime.parse(time);

                                    if (requestedPeriod.equals("AM")) {
                                        return localTime.getHour() < 12;
                                    } else {
                                        return localTime.getHour() >= 12;
                                    }

                                } catch (Exception e) {

                                    /*
                                     * If the stored value contains
                                     * something like "10:00 AM",
                                     * handle it as a string.
                                     */
                                    String upperTime =
                                            time.toUpperCase();

                                    return upperTime
                                            .contains(
                                                    requestedPeriod
                                            );
                                }
                            });
                })
                .collect(Collectors.toList());
    }
}