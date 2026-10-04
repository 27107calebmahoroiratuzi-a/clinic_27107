package kigali.clinic.rw.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;

@Repository 
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {
    List<Doctor> findByFirstName(String firstName);
    List<Doctor> findByLastName(String lastName);
    Optional<Doctor> findByOffice(Office office);
    boolean existsByOffice(Office office);
}
