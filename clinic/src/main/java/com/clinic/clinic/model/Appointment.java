
package com.clinic.clinic.model;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.clinic.clinic.validation.OnCreate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull (message = "موعد الحجز مطلوب")
    @Future(message = "يجب اختيار موعد في المستقبل")
    @Column(name = "appointment_time")
        private LocalDateTime appointmentTime;

   
   @Enumerated(EnumType.STRING)
   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private AppointmentStatus status;


    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "patient_id")
    @NotNull(groups = OnCreate.class,message = "يجب اختيار المريض")
    private Patient patient;


    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "doctor_id")
    @NotNull(groups = OnCreate.class, message = "يجب اختيار الدكتور")

    private Doctor doctor;

    public Appointment() {
    }


    public Appointment(Long id, LocalDateTime appointmentTime, AppointmentStatus status, Patient patient, Doctor doctor) {
        this.id = id;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.patient = patient;
        this.doctor = doctor;
    }
    

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getAppointmentTime() {
        return this.appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public AppointmentStatus getStatus() {
        return this.status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public Patient getPatient() {
        return this.patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Doctor getDoctor() {
        return this.doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

}
