package com.hospital.opd.simulation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/simulation")
public class SimulationController {
    
    @Autowired
    private OpdDaySimulation simulation;
    
    @PostMapping("/run")
    public ResponseEntity<Map<String, String>> runSimulation() {
        try {
            simulation.simulateOpdDay();
            return ResponseEntity.ok(Map.of("message", "Simulation completed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Simulation failed: " + e.getMessage()));
        }
    }
}



