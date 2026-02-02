package com.hospital.opd.service;

import com.hospital.opd.dto.PatientRequest;
import com.hospital.opd.model.Patient;
import com.hospital.opd.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Transactional
    public Patient createOrGetPatient(PatientRequest request) {
        return patientRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseGet(() -> {
                    Patient patient = new Patient();
                    patient.setName(request.getName());
                    patient.setPhoneNumber(request.getPhoneNumber());
                    patient.setEmail(request.getEmail());
                    patient.setAge(request.getAge());
                    patient.setAddress(request.getAddress());
                    patient.setIsPriority(Boolean.TRUE.equals(request.getIsPriority()));
                    return patientRepository.save(patient);
                });
    }
    
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
    
    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
    }
}



