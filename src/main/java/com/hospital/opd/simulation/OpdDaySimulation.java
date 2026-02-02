package com.hospital.opd.simulation;

import com.hospital.opd.dto.*;
import com.hospital.opd.model.enums.TokenSource;
import com.hospital.opd.service.DoctorService;
import com.hospital.opd.service.PatientService;
import com.hospital.opd.service.TimeSlotService;
import com.hospital.opd.service.TokenAllocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Simulation of one OPD day with 3 doctors
 * Demonstrates various scenarios: normal allocation, full slots, cancellations, emergencies
 */
@Component
public class OpdDaySimulation implements CommandLineRunner {
    
    private static final Logger log = LoggerFactory.getLogger(OpdDaySimulation.class);
    
    @Autowired
    private DoctorService doctorService;
    
    @Autowired
    private PatientService patientService;
    
    @Autowired
    private TimeSlotService timeSlotService;
    
    @Autowired
    private TokenAllocationService tokenAllocationService;
    
    private final Random random = new Random();
    private final List<String> allocatedTokenNumbers = new ArrayList<>();
    
    @Override
    public void run(String... args) {
        log.info("=========================================");
        log.info("Starting OPD Day Simulation");
        log.info("=========================================");
        
        // Run simulation only if explicitly enabled
        String runSimulation = System.getProperty("simulate.opd.day", "false");
        if (!"true".equals(runSimulation)) {
            log.info("Simulation disabled. Set -Dsimulate.opd.day=true to run simulation.");
            return;
        }
        
        try {
            simulateOpdDay();
        } catch (Exception e) {
            log.error("Error during simulation", e);
        }
    }
    
    public void simulateOpdDay() {
        LocalDate today = LocalDate.now();
        
        // Step 1: Create 3 doctors
        log.info("\n=== Step 1: Creating Doctors ===");
        List<Long> doctorIds = createDoctors();
        
        // Step 2: Create time slots for each doctor
        log.info("\n=== Step 2: Creating Time Slots ===");
        createTimeSlots(doctorIds, today);
        
        // Step 3: Create patients
        log.info("\n=== Step 3: Creating Patients ===");
        List<Long> patientIds = createPatients();
        
        // Step 4: Allocate tokens - Normal scenario
        log.info("\n=== Step 4: Normal Token Allocation ===");
        allocateNormalTokens(doctorIds, patientIds, today);
        
        // Step 5: Test full slot scenario
        log.info("\n=== Step 5: Testing Full Slot Scenario ===");
        testFullSlotScenario(doctorIds, patientIds, today);
        
        // Step 6: Test emergency insertion
        log.info("\n=== Step 6: Testing Emergency Insertion ===");
        testEmergencyInsertion(doctorIds, patientIds, today);
        
        // Step 7: Test cancellations
        log.info("\n=== Step 7: Testing Cancellations ===");
        testCancellations();
        
        // Step 8: Test no-shows
        log.info("\n=== Step 8: Testing No-Shows ===");
        testNoShows();
        
        log.info("\n=========================================");
        log.info("OPD Day Simulation Completed");
        log.info("=========================================");
    }
    
    private List<Long> createDoctors() {
        List<Long> doctorIds = new ArrayList<>();
        
        DoctorRequest dr1 = new DoctorRequest();
        dr1.setName("Dr. Rajesh Kumar");
        dr1.setSpecialization("Cardiology");
        dr1.setDepartment("Cardiology");
        doctorIds.add(doctorService.createDoctor(dr1).getId());
        log.info("Created: {}", dr1.getName());
        
        DoctorRequest dr2 = new DoctorRequest();
        dr2.setName("Dr. Priya Sharma");
        dr2.setSpecialization("Pediatrics");
        dr2.setDepartment("Pediatrics");
        doctorIds.add(doctorService.createDoctor(dr2).getId());
        log.info("Created: {}", dr2.getName());
        
        DoctorRequest dr3 = new DoctorRequest();
        dr3.setName("Dr. Amit Patel");
        dr3.setSpecialization("Orthopedics");
        dr3.setDepartment("Orthopedics");
        doctorIds.add(doctorService.createDoctor(dr3).getId());
        log.info("Created: {}", dr3.getName());
        
        return doctorIds;
    }
    
    private void createTimeSlots(List<Long> doctorIds, LocalDate date) {
        LocalTime[] startTimes = {
            LocalTime.of(9, 0), LocalTime.of(10, 0), 
            LocalTime.of(11, 0), LocalTime.of(14, 0), 
            LocalTime.of(15, 0), LocalTime.of(16, 0)
        };
        
        for (Long doctorId : doctorIds) {
            for (LocalTime startTime : startTimes) {
                TimeSlotRequest slot = new TimeSlotRequest();
                slot.setDoctorId(doctorId);
                slot.setDate(date);
                slot.setStartTime(startTime);
                slot.setEndTime(startTime.plusHours(1));
                slot.setMaxCapacity(5); // 5 tokens per slot
                
                timeSlotService.createTimeSlot(slot);
                log.info("Created slot for doctor {}: {}-{}", 
                        doctorId, startTime, startTime.plusHours(1));
            }
        }
    }
    
    private List<Long> createPatients() {
        List<Long> patientIds = new ArrayList<>();
        
        // Create 20 patients with different types
        for (int i = 1; i <= 20; i++) {
            PatientRequest patient = new PatientRequest();
            patient.setName("Patient " + i);
            patient.setPhoneNumber("987654321" + String.format("%02d", i));
            patient.setEmail("patient" + i + "@example.com");
            patient.setAge(20 + random.nextInt(50));
            patient.setIsPriority(i % 5 == 0); // Every 5th patient is priority
            
            patientIds.add(patientService.createOrGetPatient(patient).getId());
        }
        
        log.info("Created {} patients", patientIds.size());
        return patientIds;
    }
    
    private void allocateNormalTokens(List<Long> doctorIds, List<Long> patientIds, LocalDate date) {
        int tokenCount = 0;
        
        // Allocate tokens from different sources
        for (int i = 0; i < 10; i++) {
            TokenAllocationRequest request = new TokenAllocationRequest();
            request.setPatientId(patientIds.get(i));
            request.setDoctorId(doctorIds.get(i % doctorIds.size()));
            request.setDate(date);
            request.setStartTime(LocalTime.of(9, 0).plusHours(i % 3));
            request.setEndTime(LocalTime.of(9, 0).plusHours(i % 3 + 1));
            
            // Mix of sources
            TokenSource[] sources = {
                TokenSource.ONLINE_BOOKING,
                TokenSource.WALK_IN,
                TokenSource.FOLLOW_UP,
                TokenSource.PAID_PRIORITY
            };
            request.setSource(sources[i % sources.length]);
            request.setIsEmergency(false);
            
            try {
                TokenAllocationResponse response = tokenAllocationService.allocateToken(request);
                tokenCount++;
                allocatedTokenNumbers.add(response.getTokenNumber());
                log.info("Allocated token {} for patient {} - Source: {}", 
                        response.getTokenNumber(), 
                        response.getPatientName(), 
                        response.getSource());
            } catch (Exception e) {
                log.warn("Failed to allocate token: {}", e.getMessage());
            }
        }
        
        log.info("Successfully allocated {} tokens", tokenCount);
    }
    
    private void testFullSlotScenario(List<Long> doctorIds, List<Long> patientIds, LocalDate date) {
        Long doctorId = doctorIds.get(0);
        LocalTime startTime = LocalTime.of(14, 0);
        LocalTime endTime = LocalTime.of(15, 0);
        
        log.info("Attempting to fill slot {}-{} for doctor {}", startTime, endTime, doctorId);
        
        // Try to allocate more tokens than capacity (5)
        for (int i = 10; i < 15; i++) {
            TokenAllocationRequest request = new TokenAllocationRequest();
            request.setPatientId(patientIds.get(i));
            request.setDoctorId(doctorId);
            request.setDate(date);
            request.setStartTime(startTime);
            request.setEndTime(endTime);
            request.setSource(TokenSource.WALK_IN);
            request.setIsEmergency(false);
            
            try {
                TokenAllocationResponse response = tokenAllocationService.allocateToken(request);
                allocatedTokenNumbers.add(response.getTokenNumber());
                log.info("Allocated token {} - Sequence: {}", 
                        response.getTokenNumber(), response.getSequenceNumber());
            } catch (Exception e) {
                log.warn("Slot full or error: {}", e.getMessage());
            }
        }
    }
    
    private void testEmergencyInsertion(List<Long> doctorIds, List<Long> patientIds, LocalDate date) {
        Long doctorId = doctorIds.get(0);
        LocalTime startTime = LocalTime.of(14, 0);
        LocalTime endTime = LocalTime.of(15, 0);
        
        log.info("Testing emergency insertion in slot {}-{}", startTime, endTime);
        
        TokenAllocationRequest request = new TokenAllocationRequest();
        request.setPatientId(patientIds.get(15));
        request.setDoctorId(doctorId);
        request.setDate(date);
        request.setStartTime(startTime);
        request.setEndTime(endTime);
        request.setSource(TokenSource.PAID_PRIORITY);
        request.setIsEmergency(true); // Emergency case
        
        try {
            TokenAllocationResponse response = tokenAllocationService.allocateToken(request);
            allocatedTokenNumbers.add(response.getTokenNumber());
            log.info("Emergency token allocated: {} - Sequence: {}", 
                    response.getTokenNumber(), response.getSequenceNumber());
        } catch (Exception e) {
            log.error("Failed to allocate emergency token: {}", e.getMessage());
        }
    }
    
    private void testCancellations() {
        // Get some tokens and cancel them
        if (allocatedTokenNumbers.isEmpty()) {
            log.warn("No tokens available for cancellation test");
            return;
        }
        
        try {
            // Cancel the first allocated token
            String tokenNumber = allocatedTokenNumbers.get(0);
            CancellationRequest cancelRequest = new CancellationRequest();
            cancelRequest.setTokenNumber(tokenNumber);
            cancelRequest.setReason("Patient requested cancellation");
            
            try {
                tokenAllocationService.cancelToken(cancelRequest.getTokenNumber(), cancelRequest.getReason());
                log.info("Cancelled token: {}", tokenNumber);
            } catch (Exception e) {
                log.warn("Could not cancel token {}: {}", tokenNumber, e.getMessage());
            }
        } catch (Exception e) {
            log.warn("Cancellation test skipped: {}", e.getMessage());
        }
    }
    
    private void testNoShows() {
        if (allocatedTokenNumbers.size() < 2) {
            log.warn("Not enough tokens available for no-show test");
            return;
        }
        
        try {
            // Mark the second allocated token as no-show
            String tokenNumber = allocatedTokenNumbers.get(1);
            tokenAllocationService.markNoShow(tokenNumber);
            log.info("Marked token as no-show: {}", tokenNumber);
        } catch (Exception e) {
            log.warn("No-show test skipped: {}", e.getMessage());
        }
    }
}



