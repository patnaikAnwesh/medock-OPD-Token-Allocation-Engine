package com.hospital.opd.model.enums;

public enum TokenStatus {
    PENDING,        // Token allocated but not yet served
    IN_PROGRESS,    // Currently being served
    COMPLETED,      // Consultation completed
    CANCELLED,      // Token cancelled
    NO_SHOW         // Patient didn't show up
}



