package com.clinic.clinic.ApiController;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.clinic.clinic.Service.DoctorService;
import com.clinic.clinic.dto.DoctorRequest;
import com.clinic.clinic.dto.DoctorResponse;

@RestController
@RequestMapping("/api/doctors")
public class DoctorRestController {

    private final DoctorService doctorService;

    public DoctorRestController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // 1. جلب جميع الأطباء
    @GetMapping
    public ResponseEntity<List<DoctorResponse>> findAll() {
        return ResponseEntity.ok(doctorService.findAll());
    }

    // 2. جلب دكتور باستخدام الـ ID
    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.findById(id));
    }

    // 3. إضافة دكتور جديد
    @PostMapping
    public ResponseEntity<DoctorResponse> addDoctor(
            @Valid @RequestBody DoctorRequest request) {

        DoctorResponse saved = doctorService.addDoctor(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 4. تحديث بيانات دكتور موجود
    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable Long id,
            @Valid @RequestBody DoctorRequest request) {

        return ResponseEntity.ok(doctorService.updateDoctor(id, request));
    }

    // 5. حذف دكتور باستخدام الـ ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }
}
