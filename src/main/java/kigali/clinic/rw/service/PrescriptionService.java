package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    public static final String APPOINTMENT_NOT_FOUND = "The appointment with that id does not exist";
    public static final String NOT_COMPLETED = "Prescriptions are only for COMPLETED appointments";
    public static final String SAVED = "Prescription saved successfully";
    public static final String PRESCRIPTION_NOT_FOUND = "The prescription with that id does not exist";
    public static final String UPDATED = "Prescription updated successfully";
    public static final String DELETED = "Prescription deleted successfully";

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    // C1
    public String savePrescription(UUID appointmentId, Prescription prescription) {
        Optional<Appointment> appointmentOpt = appointmentRepo.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            return APPOINTMENT_NOT_FOUND;
        }
        if (appointmentOpt.get().getStatus() != AppointmentStatus.COMPLETED) {
            return NOT_COMPLETED;
        }
        prescription.setIssuedDate(LocalDate.now());
        prescription.setAppointment(appointmentOpt.get());
        prescriptionRepo.save(prescription);
        return SAVED;
    }

    // C2: null means the appointment does not exist (controller turns it into 404).
    public List<Prescription> getPrescriptionsOfAppointment(UUID appointmentId) {
        Optional<Appointment> appointmentOpt = appointmentRepo.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            return null;
        }
        return prescriptionRepo.findByAppointment(appointmentOpt.get());
    }

    // C3
    public List<Prescription> getPrescriptionsOfPatient(String ssNumber) {
        return prescriptionRepo.findByPatientSsNumber(ssNumber);
    }

    // C4: only medicineName, dosage and durationDays can change.
    public String updatePrescription(UUID id, Prescription details) {
        Optional<Prescription> existing = prescriptionRepo.findById(id);
        if (existing.isEmpty()) {
            return PRESCRIPTION_NOT_FOUND;
        }
        Prescription prescription = existing.get();
        if (details.getMedicineName() != null) {
            prescription.setMedicineName(details.getMedicineName());
        }
        if (details.getDosage() != null) {
            prescription.setDosage(details.getDosage());
        }
        if (details.getDurationDays() > 0) {
            prescription.setDurationDays(details.getDurationDays());
        }
        prescriptionRepo.save(prescription);
        return UPDATED;
    }

    // C4
    public String deletePrescription(UUID id) {
        if (!prescriptionRepo.existsById(id)) {
            return PRESCRIPTION_NOT_FOUND;
        }
        prescriptionRepo.deleteById(id);
        return DELETED;
    }
}
