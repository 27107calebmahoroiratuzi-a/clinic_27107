package kigali.clinic.rw.repository;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.dto.DoctorAppointmentCountDto;
import kigali.clinic.rw.dto.OverdueAppointmentDto;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatient(Patient patient);

    List<Appointment> findByPatientId(UUID patientId);

    List<Appointment> findByDoctor(Doctor doctor);

    List<Appointment> findByDoctorId(UUID doctorId);

    List<Appointment> findByStatus(AppointmentStatus status);

    List<Appointment> findByAppointmentDate(Date appointmentDate);

    List<Appointment> findByDoctorAndAppointmentDate(Doctor doctor, Date appointmentDate);

    boolean existsByDoctorIdAndAppointmentDate(UUID doctorId, Date appointmentDate);

    boolean existsByPatientIdAndDoctorIdAndAppointmentDate(UUID patientId, UUID doctorId, Date appointmentDate);

    // 1. Derived query: a doctor's appointments with a given status, oldest date first.
    // The date field is called appointmentDate, so the method says OrderByAppointmentDateAsc
    // (findByDoctorIdAndStatusOrderByDateAsc would fail at startup: Appointment has no "date" property).
    List<Appointment> findByDoctorIdAndStatusOrderByAppointmentDateAsc(UUID doctorId, AppointmentStatus status);

    // 2. JPQL with a constructor expression: appointments still in the given status after their date has passed.
    @Query("""
            SELECT new kigali.clinic.rw.dto.OverdueAppointmentDto(
                CONCAT(p.firstName, ' ', p.lastName),
                CONCAT(d.firstName, ' ', d.lastName),
                a.appointmentDate)
            FROM Appointment a
            JOIN a.patient p
            JOIN a.doctor d
            WHERE a.status = :status
              AND a.appointmentDate < CURRENT_DATE
            ORDER BY a.appointmentDate
            """)
    List<OverdueAppointmentDto> findOverdueByStatus(@Param("status") AppointmentStatus status);

    // 3. Aggregate: appointments per doctor, busiest first. LEFT JOIN keeps doctors with zero appointments.
    @Query("""
            SELECT new kigali.clinic.rw.dto.DoctorAppointmentCountDto(
                d.id,
                CONCAT(d.firstName, ' ', d.lastName),
                COUNT(a))
            FROM Doctor d
            LEFT JOIN d.appointments a
            GROUP BY d.id, d.firstName, d.lastName
            ORDER BY COUNT(a) DESC
            """)
    List<DoctorAppointmentCountDto> countAppointmentsPerDoctor();

    // 4. JOIN across two relationships: Appointment -> doctor -> specializations.
    @Query("""
            SELECT DISTINCT a
            FROM Appointment a
            JOIN a.doctor d
            JOIN d.specializations s
            WHERE LOWER(s.name) = LOWER(:specializationName)
            ORDER BY a.appointmentDate
            """)
    List<Appointment> findByDoctorSpecializationName(@Param("specializationName") String specializationName);

    // 5. Pagination: Spring Data adds LIMIT/OFFSET and a separate COUNT query from the Pageable.
    Page<Appointment> findByDoctorId(UUID doctorId, Pageable pageable);
}
