package com.clinic.clinic.Repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinic.clinic.model.Appointment;
import com.clinic.clinic.model.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // التحقق من وجود حجز لنفس الدكتور في نفس الموعد، بشرط أن تكون حالة الحجز مختلفة عن الحالة المحددة
    boolean existsByDoctorIdAndAppointmentTimeAndStatusNot(
            Long doctorId, LocalDateTime appointmentTime, AppointmentStatus status);

    // التحقق من وجود أي حجوزات مرتبطة بدكتور معين
    boolean existsByDoctorId(Long doctorId);

    // التحقق من وجود أي حجوزات مرتبطة بمريض معين
    boolean existsByPatientId(Long patientId);

    // جلب جميع الحجوزات الخاصة بدكتور معين باستخدام رقم الدكتور
    List<Appointment> findByDoctorId(Long doctorId);

    // جلب جميع الحجوزات الخاصة بمريض معين باستخدام رقم المريض
    List<Appointment> findByPatientId(Long patientId);

    // جلب جميع الحجوزات الخاصة بدكتور معين باستخدام الإيميل المرتبط بحساب المستخدم الخاص به
    List<Appointment> findByDoctorUserEmail(String email);

    // جلب جميع الحجوزات الخاصة بمريض معين باستخدام الإيميل المرتبط بحساب المستخدم الخاص به
    List<Appointment> findByPatientUserEmail(String email);
}