package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.SpecializationRepository;
import kigali.clinic.rw.repository.OfficeRepository ;
import java.sql.Date;
import java.time.LocalDate;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;


@Service
public class DoctorService {

    @Autowired 
    private OfficeRepository officeRepo;
    @Autowired
    private DoctorRepository doctorRepo;
        @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private SpecializationRepository specializationRepo;

    @Transactional
    public String saveDoctor(Doctor doctor) {
        List<Specialization> specializations = resolveSpecializations(doctor.getSpecializations());
        if (specializations == null) {
            return "Error: One or more specializations were not found";
        }
        doctor.setSpecializations(new ArrayList<>());
        doctorRepo.save(doctor);
        doctor.setSpecializations(specializations);
        doctorRepo.save(doctor);
        return "Doctor saved successfully";
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepo.findAll();
    }

    public Optional<Doctor> getDoctorById(UUID id) {
        return doctorRepo.findById(id);
    }

    @Transactional
    public String updateDoctor(UUID id, Doctor doctorDetails) {
        Optional<Doctor> existingDoctor = doctorRepo.findById(id);

        if (existingDoctor.isPresent()) {
            List<Specialization> specializations = null;
            if (doctorDetails.getSpecializations() != null) {
                specializations = resolveSpecializations(doctorDetails.getSpecializations());
                if (specializations == null) {
                    return "Error: One or more specializations were not found";
                }
            }

            Doctor doctor = existingDoctor.get();
            doctor.setFirstName(doctorDetails.getFirstName());
            doctor.setLastName(doctorDetails.getLastName());
            doctor.setDateOfBirth(doctorDetails.getDateOfBirth());
            if (doctorDetails.getOffice() != null) {
                doctor.setOffice(doctorDetails.getOffice());
            }
            if (specializations != null) {
                doctor.setSpecializations(specializations);
            }
            doctorRepo.save(doctor);
            return "Doctor with id " + id + " is updated successfully";
        } else {
            return "We don't have doctor with id " + id;
        }
    }

    public String deleteDoctor(UUID id) {
        Optional<Doctor> existingDoctor = doctorRepo.findById(id);

        if (existingDoctor.isPresent()) {
            doctorRepo.deleteById(id);
            return "Doctor with id " + id + " is deleted successfully";
        } else {
            return "We don't have doctor with that id " + id;
        }
    }

        @Transactional
    public String addSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> doctor = doctorRepo.findById(doctorId);
        if (doctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> specialization = specializationRepo.findById(specializationId);
        if (specialization.isEmpty()) {
            return "That specialization does not exist";
        }
        List<Specialization> specializations = doctor.get().getSpecializations();
        if (specializations.contains(specialization.get())) {
            return "The doctor already has that specialization";
        }
        specializations.add(specialization.get());
        doctorRepo.save(doctor.get());
        return "Specialization added to the doctor";
    }


        @Transactional
    public String removeSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> doctor = doctorRepo.findById(doctorId);
        if (doctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> specialization = specializationRepo.findById(specializationId);
        if (specialization.isEmpty()) {
            return "That specialization does not exist";
        }
        List<Specialization> specializations = doctor.get().getSpecializations();
        if (!specializations.contains(specialization.get())) {
            return "The doctor does not have that specialization";
        }
        specializations.remove(specialization.get());
        doctorRepo.save(doctor.get());
        return "Specialization removed from the doctor";
    }


    @Transactional(readOnly = true)
    public Optional<List<Specialization>> getSpecializations(UUID doctorId) {
        return doctorRepo.findById(doctorId).map(doctor -> new ArrayList<>(doctor.getSpecializations()));
    }

    private List<Specialization> resolveSpecializations(List<Specialization> requestedSpecializations) {
        List<Specialization> specializations = new ArrayList<>();
        if (requestedSpecializations == null) {
            return specializations;
        }
        for (Specialization requested : requestedSpecializations) {
            if (requested == null || requested.getId() == null) {
                return null;
            }
            Optional<Specialization> specialization = specializationRepo.findById(requested.getId());
            if (specialization.isEmpty()) {
                return null;
            }
            if (specializations.stream()
                    .noneMatch(existing -> existing.getId().equals(specialization.get().getId()))) {
                specializations.add(specialization.get());
            }
        }
        return specializations;
    }

    public List<Doctor> getDoctorsBySpecializationName(String name) {
        return doctorRepo.findBySpecializationName(name);
    }

    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorRepo.findDoctorsWithoutOffice();
    }

    @Transactional
    public String changeOffice(UUID doctorId, int officeNumber) {
        Optional<Doctor> doctor = doctorRepo.findById(doctorId);
        if (doctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Office> office = officeRepo.findByOfficeNumber(officeNumber);
        if (office.isEmpty()) {
            return "The office with that office number does not exist";
        }
        if (doctorRepo.existsByOfficeAndIdNot(office.get(), doctorId)) {
            return "That office is taken by other doctor";
        }
        doctor.get().setOffice(office.get());
        doctorRepo.save(doctor.get());
        return "Office changed successfully";
    }

    // D1: null means the doctor does not exist.
    public List<Appointment> getAgenda(UUID doctorId, LocalDate date) {
        if (!doctorRepo.existsById(doctorId)) {
            return null;
        }
        return appointmentRepo.findByDoctorIdAndAppointmentDateAndStatusNot(
                doctorId, Date.valueOf(date), AppointmentStatus.CANCELLED);
    }


}
