package kigali.clinic.rw.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Prescription;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    // C2: derived, takes the Appointment entity itself.
    List<Prescription> findByAppointment(Appointment appointment);

    // C3: path navigation Prescription -> appointment -> patient.
    @Query("""
            SELECT p
            FROM Prescription p
            WHERE p.appointment.patient.socialSecurityNumber = :ssNumber
            ORDER BY p.issuedDate DESC
            """)
    List<Prescription> findByPatientSsNumber(@Param("ssNumber") String ssNumber);

    // C4: used by AppointmentService before deleting an appointment.
    boolean existsByAppointmentId(UUID appointmentId);
}
