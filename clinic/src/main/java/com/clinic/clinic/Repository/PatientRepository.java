package com.clinic.clinic.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinic.clinic.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    // التحقق من وجود مريض مرتبط بالمستخدم صاحب الرقم المحدد
    boolean existsByUserId(Long userId);

    // البحث عن مريض باستخدام البريد الإلكتروني الخاص بالمستخدم المرتبط به
    Optional<Patient> findByUserEmail(String email);
}