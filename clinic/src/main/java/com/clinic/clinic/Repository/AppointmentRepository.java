package com.clinic.clinic.Repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinic.clinic.model.Appointment;
import com.clinic.clinic.model.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // التحقق من وجود موعد لدكتور معين في وقت محدد، مع استثناء حالة معينة
    boolean existsByDoctorIdAndAppointmentTimeAndStatusNot(
         Long doctorId, LocalDateTime appointmentTime, AppointmentStatus status);

    // التحقق مما إذا كان الدكتور لديه أي مواعيد مسجلة
    boolean existsByDoctorId(Long doctorId);

    // التحقق مما إذا كان المريض لديه أي مواعيد مسجلة
    boolean existsByPatientId(Long patientId);

    // Doctor ID جلب جميع المواعيد الخاصة بدكتور معين باستخدام 
    List<Appointment> findByDoctorId(Long doctorId);

    // Patient ID جلب جميع المواعيد الخاصة بمريض معين باستخدام 
    List<Appointment> findByPatientId(Long patientId);

}