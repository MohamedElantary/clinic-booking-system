package com.clinic.clinic.dto;

import java.time.LocalDateTime;

import com.clinic.clinic.model.AppointmentStatus;

public class AppointmentResponse {

    private Long id;
    private LocalDateTime appointmentTime;
    private AppointmentStatus status;
    private Long doctorId;
    private String doctorName;
    private Long patientId;
    private String patientName;

    public AppointmentResponse() {
    }

    public AppointmentResponse(Long id, LocalDateTime appointmentTime, AppointmentStatus status,
     Long doctorId, String doctorName, Long patientId, String patientName) {
        this.id = id;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.patientId = patientId;
        this.patientName = patientName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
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
}