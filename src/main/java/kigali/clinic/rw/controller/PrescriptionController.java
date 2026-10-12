package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    // C1
    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> savePrescription(@RequestParam UUID appointmentId, @RequestBody Prescription prescription) {
        String returnedMessage = prescriptionService.savePrescription(appointmentId, prescription);
        if (returnedMessage.equals(PrescriptionService.APPOINTMENT_NOT_FOUND)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
        if (returnedMessage.equals(PrescriptionService.NOT_COMPLETED)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);
    }

    // C2
    @GetMapping(value = "/appointment/{appointmentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPrescriptionsOfAppointment(@PathVariable UUID appointmentId) {
        List<Prescription> prescriptions = prescriptionService.getPrescriptionsOfAppointment(appointmentId);
        if (prescriptions == null) {
            return new ResponseEntity<>(PrescriptionService.APPOINTMENT_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(prescriptions, HttpStatus.OK);
    }

    // C3
    @GetMapping(value = "/patient/{ssNumber}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Prescription>> getPrescriptionsOfPatient(@PathVariable String ssNumber) {
        return new ResponseEntity<>(prescriptionService.getPrescriptionsOfPatient(ssNumber), HttpStatus.OK);
    }

    // C4
    @PutMapping(value = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> updatePrescription(@PathVariable UUID id, @RequestBody Prescription prescription) {
        String returnedMessage = prescriptionService.updatePrescription(id, prescription);
        if (returnedMessage.equals(PrescriptionService.PRESCRIPTION_NOT_FOUND)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    // C4
    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deletePrescription(@PathVariable UUID id) {
        String returnedMessage = prescriptionService.deletePrescription(id);
        if (returnedMessage.equals(PrescriptionService.PRESCRIPTION_NOT_FOUND)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }
}
