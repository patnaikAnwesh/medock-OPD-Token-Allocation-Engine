package com.hospital.opd.repository;

import com.hospital.opd.model.Token;
import com.hospital.opd.model.enums.TokenStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    List<Token> findByTimeSlotIdAndStatusIn(Long timeSlotId, List<TokenStatus> statuses);
    
    @Query("SELECT t FROM Token t WHERE t.timeSlot.id = :slotId " +
           "AND t.status IN :statuses ORDER BY t.sequenceNumber ASC")
    List<Token> findByTimeSlotIdAndStatusInOrderBySequenceNumber(
            @Param("slotId") Long slotId, 
            @Param("statuses") List<TokenStatus> statuses);
    
    Optional<Token> findByTokenNumber(String tokenNumber);
    
    @Query("SELECT t FROM Token t WHERE t.timeSlot.date = :date " +
           "AND t.status = :status ORDER BY t.timeSlot.startTime, t.sequenceNumber")
    List<Token> findByDateAndStatus(@Param("date") LocalDate date, @Param("status") TokenStatus status);
    
    List<Token> findByPatientId(Long patientId);
}



