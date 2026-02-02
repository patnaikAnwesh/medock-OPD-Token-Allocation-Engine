package com.hospital.opd.service;

import com.hospital.opd.dto.TimeSlotRequest;
import com.hospital.opd.model.Doctor;
import com.hospital.opd.model.TimeSlot;
import com.hospital.opd.repository.DoctorRepository;
import com.hospital.opd.repository.TimeSlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TimeSlotService {
    
    @Autowired
    private TimeSlotRepository timeSlotRepository;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Transactional
    public TimeSlot createTimeSlot(TimeSlotRequest request) {
        Doctor doctor = doctorRepository.findByIdAndIsActiveTrue(request.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        
        // Check if slot already exists
        return timeSlotRepository
                .findByDoctorIdAndDateAndStartTimeAndEndTimeAndIsActiveTrue(
                        request.getDoctorId(),
                        request.getDate(),
                        request.getStartTime(),
                        request.getEndTime()
                )
                .orElseGet(() -> {
                    TimeSlot timeSlot = new TimeSlot();
                    timeSlot.setDoctor(doctor);
                    timeSlot.setDate(request.getDate());
                    timeSlot.setStartTime(request.getStartTime());
                    timeSlot.setEndTime(request.getEndTime());
                    timeSlot.setMaxCapacity(request.getMaxCapacity());
                    timeSlot.setCurrentAllocated(0);
                    timeSlot.setIsActive(true);
                    return timeSlotRepository.save(timeSlot);
                });
    }
    
    public List<TimeSlot> getTimeSlotsByDoctor(Long doctorId, LocalDate date) {
        return timeSlotRepository.findByDoctorIdAndDateAndIsActiveTrue(doctorId, date);
    }
    
    public List<TimeSlot> getAllTimeSlotsByDate(LocalDate date) {
        return timeSlotRepository.findAllActiveSlotsByDate(date);
    }
    
    public TimeSlot getTimeSlotById(Long id) {
        return timeSlotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Time slot not found"));
    }
}



