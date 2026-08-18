package com.project.back_end.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.models.Appointment;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    /*
     * =========================================================
     * GET DOCTOR APPOINTMENTS BY TIME RANGE
     * =========================================================
     */

    @Query("""
        SELECT DISTINCT a
        FROM Appointment a
        LEFT JOIN FETCH a.doctor d
        LEFT JOIN FETCH d.availableTimes
        WHERE d.id = :doctorId
          AND a.appointmentTime BETWEEN :start AND :end
        """)
    List<Appointment> findByDoctorIdAndAppointmentTimeBetween(
            @Param("doctorId") Long doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );


    List<Appointment> findByDoctor_NameContainingIgnoreCaseAndPatient_IdAndStatus(
        String doctorName,
        Long patientId,
        Integer status
   );

   List<Appointment> findByPatient_IdAndDoctor_NameContainingIgnoreCaseAndStatus(
        Long patientId,
        String doctorName,
        Integer status
);


   List<Appointment> findByPatient_IdAndDoctor_NameContainingIgnoreCase(
        Long patientId,
        String doctorName
   );

   List<Appointment> findByPatient_Id(Long patientId);
    /*
     * =========================================================
     * GET DOCTOR APPOINTMENTS BY PATIENT NAME + TIME RANGE
     * =========================================================
     */

    @Query("""
        SELECT DISTINCT a
        FROM Appointment a
        LEFT JOIN FETCH a.doctor d
        LEFT JOIN FETCH a.patient p
        WHERE d.id = :doctorId
          AND LOWER(p.name) LIKE LOWER(CONCAT('%', :patientName, '%'))
          AND a.appointmentTime BETWEEN :start AND :end
        """)
    List<Appointment>
    findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
            @Param("doctorId") Long doctorId,
            @Param("patientName") String patientName,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );


    /*
     * =========================================================
     * DELETE ALL APPOINTMENTS OF A DOCTOR
     * =========================================================
     */

    @Modifying
    @Transactional
    @Query("""
        DELETE FROM Appointment a
        WHERE a.doctor.id = :doctorId
        """)
    void deleteAllByDoctorId(
            @Param("doctorId") Long doctorId
    );


    /*
     * =========================================================
     * GET ALL APPOINTMENTS OF A PATIENT
     * =========================================================
     */

   //  @Query("""
   //      SELECT a
   //      FROM Appointment a
   //      WHERE a.patient.id = :patientId
   //      ORDER BY a.appointmentTime ASC
   //      """)
   //  List<Appointment> findByPatientId(
   //          @Param("patientId") Long patientId
   //  );

   @Query("""
         SELECT a
         FROM Appointment a
         WHERE a.patientId = :patientId
         ORDER BY a.appointmentTime ASC
         """)
   List<Appointment> findByPatientId(
         @Param("patientId") Long patientId);


    /*
     * =========================================================
     * GET PATIENT APPOINTMENTS BY STATUS
     * =========================================================
     *
     * status:
     * 0 -> future
     * 1 -> past
     */

    @Query("""
        SELECT a
        FROM Appointment a
        WHERE a.patient.id = :patientId
          AND a.status = :status
        ORDER BY a.appointmentTime ASC
        """)
    List<Appointment>
    findByPatient_IdAndStatusOrderByAppointmentTimeAsc(
            @Param("patientId") Long patientId,
            @Param("status") int status
    );


    /*
     * =========================================================
     * FILTER BY DOCTOR NAME + PATIENT
     * =========================================================
     */

    @Query("""
        SELECT a
        FROM Appointment a
        WHERE a.patient.id = :patientId
          AND LOWER(a.doctor.name)
              LIKE LOWER(CONCAT('%', :doctorName, '%'))
        ORDER BY a.appointmentTime ASC
        """)
    List<Appointment> filterByDoctorNameAndPatientId(
            @Param("doctorName") String doctorName,
            @Param("patientId") Long patientId
    );


    /*
     * =========================================================
     * FILTER BY DOCTOR + PATIENT + STATUS
     * =========================================================
     */

    @Query("""
        SELECT a
        FROM Appointment a
        WHERE a.patient.id = :patientId
          AND LOWER(a.doctor.name)
              LIKE LOWER(CONCAT('%', :doctorName, '%'))
          AND a.status = :status
        ORDER BY a.appointmentTime ASC
        """)
    List<Appointment>
    filterByDoctorNameAndPatientIdAndStatus(
            @Param("doctorName") String doctorName,
            @Param("patientId") Long patientId,
            @Param("status") int status
    );


    /*
     * =========================================================
     * UPDATE APPOINTMENT STATUS
     * =========================================================
     */

    @Modifying
    @Transactional
    @Query("""
        UPDATE Appointment a
        SET a.status = :status
        WHERE a.id = :id
        """)
    void updateStatus(
            @Param("status") int status,
            @Param("id") long id
    );
}