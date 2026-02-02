package com.hospital.opd.controller;

import com.hospital.opd.dto.PatientRequest;
import com.hospital.opd.model.Patient;
import com.hospital.opd.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    
    @Autowired
    private PatientService patientService;
    
    @PostMapping
    public ResponseEntity<Patient> createOrGetPatient(@Valid @RequestBody PatientRequest request) {
        Patient patient = patientService.createOrGetPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(patient);
    }
    
    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }
}



