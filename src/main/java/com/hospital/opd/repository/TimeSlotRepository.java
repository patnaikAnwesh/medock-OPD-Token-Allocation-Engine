package com.hospital.opd.repository;

import com.hospital.opd.model.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findByDoctorIdAndDateAndIsActiveTrue(Long doctorId, LocalDate date);
    
    Optional<TimeSlot> findByDoctorIdAndDateAndStartTimeAndEndTimeAndIsActiveTrue(
            Long doctorId, LocalDate date, LocalTime startTime, LocalTime endTime);
    
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.date = :date AND ts.isActive = true " +
           "ORDER BY ts.doctor.id, ts.startTime")
    List<TimeSlot> findAllActiveSlotsByDate(@Param("date") LocalDate date);
    
    List<TimeSlot> findByDateAndIsActiveTrue(LocalDate date);
}



