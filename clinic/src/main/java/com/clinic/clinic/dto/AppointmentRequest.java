package com.clinic.clinic.dto;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public class AppointmentRequest {
    @NotNull(message = "موعد الحجز مطلوب")
    @Future(message = "يجب اختيار موعد في المستقبل")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime appointmentTime;

    @NotNull (message = "يجب اختيار الدكتور")
    private Long doctorId;

    
    @NotNull (message = "يجب اختيار المريض")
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