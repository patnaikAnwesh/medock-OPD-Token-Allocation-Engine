package com.hospital.opd.controller;

import com.hospital.opd.dto.CancellationRequest;
import com.hospital.opd.dto.TokenAllocationRequest;
import com.hospital.opd.dto.TokenAllocationResponse;
import com.hospital.opd.service.TokenAllocationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tokens")
public class TokenController {
    
    @Autowired
    private TokenAllocationService tokenAllocationService;
    
    @PostMapping("/allocate")
    public ResponseEntity<TokenAllocationResponse> allocateToken(
            @Valid @RequestBody TokenAllocationRequest request) {
        try {
            TokenAllocationResponse response = tokenAllocationService.allocateToken(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(createErrorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/slot/{slotId}")
    public ResponseEntity<List<TokenAllocationResponse>> getTokensBySlot(@PathVariable Long slotId) {
        return ResponseEntity.ok(tokenAllocationService.getTokensBySlot(slotId));
    }
    
    @GetMapping("/{tokenNumber}")
    public ResponseEntity<TokenAllocationResponse> getTokenByNumber(@PathVariable String tokenNumber) {
        try {
            return ResponseEntity.ok(tokenAllocationService.getTokenByNumber(tokenNumber));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage()));
        }
    }
    
    @PostMapping("/cancel")
    public ResponseEntity<Map<String, String>> cancelToken(
            @Valid @RequestBody CancellationRequest request) {
        try {
            tokenAllocationService.cancelToken(request.getTokenNumber(), request.getReason());
            return ResponseEntity.ok(Map.of("message", "Token cancelled successfully"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/no-show/{tokenNumber}")
    public ResponseEntity<Map<String, String>> markNoShow(@PathVariable String tokenNumber) {
        try {
            tokenAllocationService.markNoShow(tokenNumber);
            return ResponseEntity.ok(Map.of("message", "Token marked as no-show"));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    private TokenAllocationResponse createErrorResponse(String message) {
        TokenAllocationResponse response = new TokenAllocationResponse();
        response.setMessage(message);
        return response;
    }
}



