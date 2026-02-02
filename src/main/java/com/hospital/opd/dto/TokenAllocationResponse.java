package com.hospital.opd.dto;

import com.hospital.opd.model.enums.TokenSource;
import com.hospital.opd.model.enums.TokenStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenAllocationResponse {
    private Long tokenId;
    private String tokenNumber;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    public Long getTokenId() {
		return tokenId;
	}
	public void setTokenId(Long tokenId) {
		this.tokenId = tokenId;
	}
	public String getTokenNumber() {
		return tokenNumber;
	}
	public void setTokenNumber(String tokenNumber) {
		this.tokenNumber = tokenNumber;
	}
	public Long getPatientId() {
		return patientId;
	}
	public void setPatientId(Long patientId) {
		this.patientId = patientId;
	}
	public String getPatientName() {
		return patientName;
	}
	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}
	public Long getDoctorId() {
		return doctorId;
	}
	public void setDoctorId(Long doctorId) {
		this.doctorId = doctorId;
	}
	public String getDoctorName() {
		return doctorName;
	}
	public void setDoctorName(String doctorName) {
		this.doctorName = doctorName;
	}
	public Long getTimeSlotId() {
		return timeSlotId;
	}
	public void setTimeSlotId(Long timeSlotId) {
		this.timeSlotId = timeSlotId;
	}
	public LocalTime getSlotStartTime() {
		return slotStartTime;
	}
	public void setSlotStartTime(LocalTime slotStartTime) {
		this.slotStartTime = slotStartTime;
	}
	public LocalTime getSlotEndTime() {
		return slotEndTime;
	}
	public void setSlotEndTime(LocalTime slotEndTime) {
		this.slotEndTime = slotEndTime;
	}
	public TokenSource getSource() {
		return source;
	}
	public void setSource(TokenSource source) {
		this.source = source;
	}
	public TokenStatus getStatus() {
		return status;
	}
	public void setStatus(TokenStatus status) {
		this.status = status;
	}
	public Integer getSequenceNumber() {
		return sequenceNumber;
	}
	public void setSequenceNumber(Integer sequenceNumber) {
		this.sequenceNumber = sequenceNumber;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public Boolean getIsEmergency() {
		return isEmergency;
	}
	public void setIsEmergency(Boolean isEmergency) {
		this.isEmergency = isEmergency;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	private Long timeSlotId;
    private LocalTime slotStartTime;
    private LocalTime slotEndTime;
    private TokenSource source;
    private TokenStatus status;
    private Integer sequenceNumber;
    private LocalDateTime createdAt;
    private Boolean isEmergency;
    private String message;
}



