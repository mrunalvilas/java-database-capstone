package com.project.back_end.controllers;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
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

import com.project.back_end.models.Doctor;
import com.project.back_end.DTO.Login;
import com.project.back_end.services.DoctorService;
import com.project.back_end.services.Service;

@RestController
@RequestMapping("${api.path}doctor")
public class DoctorController {

    private final DoctorService doctorService;
    private final Service service;

    // Constructor injection
    public DoctorController(
            DoctorService doctorService,
            Service service) {

        this.doctorService = doctorService;
        this.service = service;
    }

    // ---------------------------------------------------------
    // 1. GET DOCTOR AVAILABILITY
    // ---------------------------------------------------------

    @GetMapping("/availability/{user}/{doctorId}/{date}/{token}")
    public ResponseEntity<Map<String, Object>> getDoctorAvailability(
            @PathVariable String user,
            @PathVariable Long doctorId,
            @PathVariable String date,
            @PathVariable String token) {

        Map<String, Object> response = new HashMap<>();

        try {

            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, user);

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                response.put("message", "Invalid or expired token");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }

            LocalDate appointmentDate = LocalDate.parse(date);

            List<String> availability =
                    doctorService.getDoctorAvailability(
                            doctorId,
                            appointmentDate
                    );

            response.put("availability", availability);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put(
                    "message",
                    "Error fetching doctor availability"
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ---------------------------------------------------------
    // 2. GET ALL DOCTORS
    // ---------------------------------------------------------

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDoctor() {

        Map<String, Object> response = new HashMap<>();

        try {

            List<Doctor> doctors = doctorService.getDoctors();

            response.put("doctors", doctors);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put(
                    "message",
                    "Some internal error occurred"
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ---------------------------------------------------------
    // 3. SAVE / ADD DOCTOR
    // ---------------------------------------------------------

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> saveDoctor(
            @RequestBody Doctor doctor,
            @PathVariable String token) {

        try {

            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "admin");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid or expired token"
                        ));
            }

            int result = doctorService.saveDoctor(doctor);

            if (result == 1) {

                return ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(Map.of(
                                "message",
                                "Doctor added to db"
                        ));

            } else if (result == -1) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(Map.of(
                                "message",
                                "Doctor already exists"
                        ));

            } else {

                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of(
                                "message",
                                "Some internal error occurred"
                        ));
            }

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Some internal error occurred"
                    ));
        }
    }

    // ---------------------------------------------------------
    // 4. DOCTOR LOGIN
    // ---------------------------------------------------------

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> doctorLogin(
            @RequestBody Login login) {

        return doctorService.validateDoctor(login);
    }

    // ---------------------------------------------------------
    // 5. UPDATE DOCTOR
    // ---------------------------------------------------------

    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateDoctor(
            @RequestBody Doctor doctor,
            @PathVariable String token) {

        try {

            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "admin");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid or expired token"
                        ));
            }

            int result = doctorService.updateDoctor(doctor);

            if (result == 1) {

                return ResponseEntity.ok(
                        Map.of(
                                "message",
                                "Doctor updated"
                        )
                );

            } else if (result == -1) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Doctor not found"
                        ));

            } else {

                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of(
                                "message",
                                "Some internal error occurred"
                        ));
            }

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Some internal error occurred"
                    ));
        }
    }

    // ---------------------------------------------------------
    // 6. DELETE DOCTOR
    // ---------------------------------------------------------

    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> deleteDoctor(
            @PathVariable long id,
            @PathVariable String token) {

        try {

            ResponseEntity<Map<String, String>> tokenResponse =
                    service.validateToken(token, "admin");

            if (!tokenResponse.getStatusCode().is2xxSuccessful()) {

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "message",
                                "Invalid or expired token"
                        ));
            }

            int result = doctorService.deleteDoctor(id);

            if (result == 1) {

                return ResponseEntity.ok(
                        Map.of(
                                "message",
                                "Doctor deleted successfully"
                        )
                );

            } else if (result == -1) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of(
                                "message",
                                "Doctor not found with id"
                        ));

            } else {

                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of(
                                "message",
                                "Some internal error occurred"
                        ));
            }

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Some internal error occurred"
                    ));
        }
    }

    // ---------------------------------------------------------
    // 7. FILTER DOCTORS
    // ---------------------------------------------------------

    @GetMapping("/filter/{name}/{time}/{speciality}")
    public ResponseEntity<Map<String, Object>> filter(
            @PathVariable String name,
            @PathVariable String time,
            @PathVariable String speciality) {

        try {

            Map<String, Object> response =
                    service.filterDoctor(
                            name,
                            speciality,
                            time
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            Map<String, Object> response = new HashMap<>();

            response.put(
                    "message",
                    "Some internal error occurred"
            );

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
}