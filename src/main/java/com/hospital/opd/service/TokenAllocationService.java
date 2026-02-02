package com.hospital.opd.service;

import com.hospital.opd.dto.TokenAllocationRequest;
import com.hospital.opd.dto.TokenAllocationResponse;
import com.hospital.opd.model.Patient;
import com.hospital.opd.model.TimeSlot;
import com.hospital.opd.model.Token;
import com.hospital.opd.model.enums.TokenSource;
import com.hospital.opd.model.enums.TokenStatus;
import com.hospital.opd.repository.PatientRepository;
import com.hospital.opd.repository.TimeSlotRepository;
import com.hospital.opd.repository.TokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TokenAllocationService {
    
    private static final Logger log = LoggerFactory.getLogger(TokenAllocationService.class);
    
    @Autowired
    private TokenRepository tokenRepository;
    
    @Autowired
    private TimeSlotRepository timeSlotRepository;
    
    @Autowired
    private PatientRepository patientRepository;
    
    /**
     * Core token allocation algorithm with prioritization and dynamic reallocation
     */
    @Transactional
    public TokenAllocationResponse allocateToken(TokenAllocationRequest request) {
        log.info("Allocating token for patient: {}, doctor: {}, slot: {}-{}", 
                request.getPatientId(), request.getDoctorId(), 
                request.getStartTime(), request.getEndTime());
        
        // Validate patient exists
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        
        // Get or create time slot
        TimeSlot timeSlot = getOrCreateTimeSlot(
                request.getDoctorId(), 
                request.getDate(), 
                request.getStartTime(), 
                request.getEndTime()
        );
        
        // Check if slot is full
        if (timeSlot.isFull() && !request.getIsEmergency()) {
            // Try to find alternative slot or reallocate
            return handleFullSlot(request, timeSlot, patient);
        }
        
        // Calculate priority score
        int priorityScore = calculatePriorityScore(request.getSource(), request.getIsEmergency(), patient.getIsPriority());
        
        // Get next sequence number
        int sequenceNumber = getNextSequenceNumber(timeSlot.getId());
        
        // If emergency and slot is full, we need to reallocate
        if (request.getIsEmergency() && timeSlot.isFull()) {
            reallocateForEmergency(timeSlot);
            sequenceNumber = getNextSequenceNumber(timeSlot.getId());
        }
        
        // Create token
        Token token = createToken(patient, timeSlot, request.getSource(), sequenceNumber, 
                request.getIsEmergency(), priorityScore);
        
        // Update slot capacity
        timeSlot.setCurrentAllocated(timeSlot.getCurrentAllocated() + 1);
        timeSlotRepository.save(timeSlot);
        
        log.info("Token allocated successfully: {}", token.getTokenNumber());
        
        return buildResponse(token, "Token allocated successfully");
    }
    
    /**
     * Calculate priority score for token allocation
     * Higher score = higher priority
     */
    private int calculatePriorityScore(TokenSource source, Boolean isEmergency, Boolean isPriority) {
        int baseScore = 0;
        
        // Emergency gets highest priority
        if (Boolean.TRUE.equals(isEmergency)) {
            baseScore = 1000;
        } else {
            // Priority by source
            switch (source) {
                case PAID_PRIORITY:
                    baseScore = 500;
                    break;
                case FOLLOW_UP:
                    baseScore = 300;
                    break;
                case ONLINE_BOOKING:
                    baseScore = 200;
                    break;
                case WALK_IN:
                    baseScore = 100;
                    break;
            }
        }
        
        // Add bonus for priority patients
        if (Boolean.TRUE.equals(isPriority)) {
            baseScore += 50;
        }
        
        return baseScore;
    }
    
    /**
     * Get next sequence number for a time slot
     */
    private int getNextSequenceNumber(Long timeSlotId) {
        List<Token> existingTokens = tokenRepository.findByTimeSlotIdAndStatusIn(
                timeSlotId, 
                List.of(TokenStatus.PENDING, TokenStatus.IN_PROGRESS)
        );
        
        if (existingTokens.isEmpty()) {
            return 1;
        }
        
        return existingTokens.stream()
                .mapToInt(Token::getSequenceNumber)
                .max()
                .orElse(0) + 1;
    }
    
    /**
     * Create token with generated token number
     */
    private Token createToken(Patient patient, TimeSlot timeSlot, TokenSource source, 
                             int sequenceNumber, Boolean isEmergency, int priorityScore) {
        Token token = new Token();
        token.setPatient(patient);
        token.setTimeSlot(timeSlot);
        token.setSource(source);
        token.setSequenceNumber(sequenceNumber);
        token.setIsEmergency(Boolean.TRUE.equals(isEmergency));
        token.setPriorityScore(priorityScore);
        token.setStatus(TokenStatus.PENDING);
        
        // Generate token number: DOCTOR_ID-SLOT_ID-SEQUENCE
        String tokenNumber = String.format("T-%d-%d-%03d", 
                timeSlot.getDoctor().getId(), 
                timeSlot.getId(), 
                sequenceNumber);
        token.setTokenNumber(tokenNumber);
        
        return tokenRepository.save(token);
    }
    
    /**
     * Handle full slot scenario - try alternative slots or waitlist
     */
    private TokenAllocationResponse handleFullSlot(TokenAllocationRequest request, 
                                                   TimeSlot requestedSlot, 
                                                   Patient patient) {
        log.info("Requested slot is full. Looking for alternatives...");
        
        // Try to find alternative slots for the same doctor on the same day
        List<TimeSlot> alternativeSlots = timeSlotRepository
                .findByDoctorIdAndDateAndIsActiveTrue(request.getDoctorId(), request.getDate())
                .stream()
                .filter(slot -> !slot.isFull() && 
                        slot.getStartTime().isAfter(requestedSlot.getStartTime()))
                .sorted(Comparator.comparing(TimeSlot::getStartTime))
                .collect(Collectors.toList());
        
        if (!alternativeSlots.isEmpty()) {
            TimeSlot alternativeSlot = alternativeSlots.get(0);
            log.info("Found alternative slot: {}-{}", 
                    alternativeSlot.getStartTime(), alternativeSlot.getEndTime());
            
            // Allocate to alternative slot
            int sequenceNumber = getNextSequenceNumber(alternativeSlot.getId());
            int priorityScore = calculatePriorityScore(
                    request.getSource(), 
                    request.getIsEmergency(), 
                    patient.getIsPriority()
            );
            
            Token token = createToken(patient, alternativeSlot, request.getSource(), 
                    sequenceNumber, request.getIsEmergency(), priorityScore);
            
            alternativeSlot.setCurrentAllocated(alternativeSlot.getCurrentAllocated() + 1);
            timeSlotRepository.save(alternativeSlot);
            
            return buildResponse(token, 
                    String.format("Original slot full. Allocated to alternative slot: %s-%s", 
                            alternativeSlot.getStartTime(), alternativeSlot.getEndTime()));
        }
        
        // No alternative slots available
        throw new IllegalStateException(
                String.format("No available slots for doctor %d on %s. All slots are full.", 
                        request.getDoctorId(), request.getDate()));
    }
    
    /**
     * Reallocate tokens when emergency case arrives
     */
    private void reallocateForEmergency(TimeSlot timeSlot) {
        log.info("Reallocating tokens for emergency in slot: {}", timeSlot.getId());
        
        // Get all pending tokens in this slot, sorted by priority (lowest first)
        List<Token> pendingTokens = tokenRepository
                .findByTimeSlotIdAndStatusInOrderBySequenceNumber(
                        timeSlot.getId(), 
                        List.of(TokenStatus.PENDING)
                );
        
        if (pendingTokens.isEmpty()) {
            return;
        }
        
        // Find the lowest priority token to move
        Token tokenToMove = pendingTokens.stream()
                .min(Comparator.comparing(Token::getPriorityScore)
                        .thenComparing(Token::getSequenceNumber))
                .orElse(null);
        
        if (tokenToMove == null) {
            return;
        }
        
        // Try to find alternative slot for the token to move
        List<TimeSlot> alternativeSlots = timeSlotRepository
                .findByDoctorIdAndDateAndIsActiveTrue(
                        timeSlot.getDoctor().getId(), 
                        timeSlot.getDate()
                )
                .stream()
                .filter(slot -> !slot.isFull() && 
                        slot.getStartTime().isAfter(timeSlot.getStartTime()) &&
                        !slot.getId().equals(timeSlot.getId()))
                .sorted(Comparator.comparing(TimeSlot::getStartTime))
                .collect(Collectors.toList());
        
        if (!alternativeSlots.isEmpty()) {
            TimeSlot newSlot = alternativeSlots.get(0);
            
            // Move token to new slot
            tokenToMove.setTimeSlot(newSlot);
            tokenToMove.setSequenceNumber(getNextSequenceNumber(newSlot.getId()));
            tokenRepository.save(tokenToMove);
            
            // Update capacities
            timeSlot.setCurrentAllocated(timeSlot.getCurrentAllocated() - 1);
            newSlot.setCurrentAllocated(newSlot.getCurrentAllocated() + 1);
            timeSlotRepository.save(timeSlot);
            timeSlotRepository.save(newSlot);
            
            log.info("Moved token {} to alternative slot {}", 
                    tokenToMove.getTokenNumber(), newSlot.getId());
        } else {
            // No alternative slot - mark as waitlisted (we'll handle this differently)
            log.warn("No alternative slot found for token {}. Emergency may need to wait.", 
                    tokenToMove.getTokenNumber());
        }
    }
    
    /**
     * Cancel a token and reallocate if needed
     */
    @Transactional
    public void cancelToken(String tokenNumber, String reason) {
        log.info("Cancelling token: {}", tokenNumber);
        
        Token token = tokenRepository.findByTokenNumber(tokenNumber)
                .orElseThrow(() -> new IllegalArgumentException("Token not found"));
        
        if (token.getStatus() == TokenStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed token");
        }
        
        if (token.getStatus() == TokenStatus.CANCELLED) {
            throw new IllegalStateException("Token already cancelled");
        }
        
        // Cancel the token
        token.setStatus(TokenStatus.CANCELLED);
        token.setCancelledAt(LocalDateTime.now());
        token.setCancellationReason(reason);
        tokenRepository.save(token);
        
        // Update slot capacity
        TimeSlot timeSlot = token.getTimeSlot();
        timeSlot.setCurrentAllocated(Math.max(0, timeSlot.getCurrentAllocated() - 1));
        timeSlotRepository.save(timeSlot);
        
        // Reallocate waiting tokens if any
        reallocateAfterCancellation(timeSlot);
        
        log.info("Token {} cancelled successfully", tokenNumber);
    }
    
    /**
     * Reallocate tokens after cancellation to optimize slot utilization
     */
    private void reallocateAfterCancellation(TimeSlot timeSlot) {
        // Check if there are waitlisted tokens that can be moved to this slot
        // For now, we'll just log - in a real system, you'd have a waitlist mechanism
        log.info("Slot {} has capacity available after cancellation", timeSlot.getId());
    }
    
    /**
     * Mark token as no-show
     */
    @Transactional
    public void markNoShow(String tokenNumber) {
        log.info("Marking token as no-show: {}", tokenNumber);
        
        Token token = tokenRepository.findByTokenNumber(tokenNumber)
                .orElseThrow(() -> new IllegalArgumentException("Token not found"));
        
        if (token.getStatus() != TokenStatus.PENDING) {
            throw new IllegalStateException("Only pending tokens can be marked as no-show");
        }
        
        token.setStatus(TokenStatus.NO_SHOW);
        tokenRepository.save(token);
        
        // Update slot capacity
        TimeSlot timeSlot = token.getTimeSlot();
        timeSlot.setCurrentAllocated(Math.max(0, timeSlot.getCurrentAllocated() - 1));
        timeSlotRepository.save(timeSlot);
        
        log.info("Token {} marked as no-show", tokenNumber);
    }
    
    /**
     * Get or create time slot
     */
    private TimeSlot getOrCreateTimeSlot(Long doctorId, LocalDate date, 
                                         LocalTime startTime, LocalTime endTime) {
        return timeSlotRepository
                .findByDoctorIdAndDateAndStartTimeAndEndTimeAndIsActiveTrue(
                        doctorId, date, startTime, endTime)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Time slot not found. Please create the time slot first."));
    }
    
    /**
     * Build response DTO
     */
    private TokenAllocationResponse buildResponse(Token token, String message) {
        TokenAllocationResponse response = new TokenAllocationResponse();
        response.setTokenId(token.getId());
        response.setTokenNumber(token.getTokenNumber());
        response.setPatientId(token.getPatient().getId());
        response.setPatientName(token.getPatient().getName());
        response.setDoctorId(token.getTimeSlot().getDoctor().getId());
        response.setDoctorName(token.getTimeSlot().getDoctor().getName());
        response.setTimeSlotId(token.getTimeSlot().getId());
        response.setSlotStartTime(token.getTimeSlot().getStartTime());
        response.setSlotEndTime(token.getTimeSlot().getEndTime());
        response.setSource(token.getSource());
        response.setStatus(token.getStatus());
        response.setSequenceNumber(token.getSequenceNumber());
        response.setCreatedAt(token.getCreatedAt());
        response.setIsEmergency(token.getIsEmergency());
        response.setMessage(message);
        return response;
    }
    
    /**
     * Get all tokens for a time slot
     */
    public List<TokenAllocationResponse> getTokensBySlot(Long slotId) {
        List<Token> tokens = tokenRepository.findByTimeSlotIdAndStatusInOrderBySequenceNumber(
                slotId, 
                List.of(TokenStatus.PENDING, TokenStatus.IN_PROGRESS, TokenStatus.COMPLETED)
        );
        
        return tokens.stream()
                .map(token -> buildResponse(token, ""))
                .collect(Collectors.toList());
    }
    
    /**
     * Get token by token number
     */
    public TokenAllocationResponse getTokenByNumber(String tokenNumber) {
        Token token = tokenRepository.findByTokenNumber(tokenNumber)
                .orElseThrow(() -> new IllegalArgumentException("Token not found"));
        return buildResponse(token, "");
    }
}

