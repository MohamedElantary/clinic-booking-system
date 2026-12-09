package com.clinic.clinic.dto;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

public class AppointmentRequest {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime appointmentTime;
    private Long doctorId;
    private Long patientId;

    public AppointmentRequest() {
    }

    public AppointmentRequest(LocalDateTime appointmentTime, Long doctorId, Long patientId) {
        this.appointmentTime = appointmentTime;
        this.doctorId = doctorId;
        this.patientId = patientId;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
}