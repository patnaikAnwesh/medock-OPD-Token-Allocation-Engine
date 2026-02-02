package com.hospital.opd.controller;

import com.hospital.opd.dto.TimeSlotRequest;
import com.hospital.opd.model.TimeSlot;
import com.hospital.opd.service.TimeSlotService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/time-slots")
public class TimeSlotController {
    
    @Autowired
    private TimeSlotService timeSlotService;
    
    @PostMapping
    public ResponseEntity<TimeSlot> createTimeSlot(@Valid @RequestBody TimeSlotRequest request) {
        TimeSlot timeSlot = timeSlotService.createTimeSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(timeSlot);
    }
    
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<TimeSlot>> getTimeSlotsByDoctor(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(timeSlotService.getTimeSlotsByDoctor(doctorId, date));
    }
    
    @GetMapping("/date/{date}")
    public ResponseEntity<List<TimeSlot>> getAllTimeSlotsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(timeSlotService.getAllTimeSlotsByDate(date));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TimeSlot> getTimeSlotById(@PathVariable Long id) {
        return ResponseEntity.ok(timeSlotService.getTimeSlotById(id));
    }
}



