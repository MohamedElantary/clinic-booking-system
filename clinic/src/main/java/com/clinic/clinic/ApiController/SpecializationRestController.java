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

import com.clinic.clinic.Service.SpecializationService;
import com.clinic.clinic.dto.SpecializationRequest;
import com.clinic.clinic.dto.SpecializationResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/specializations")
public class SpecializationRestController {

    private final SpecializationService specializationService;

    public SpecializationRestController(SpecializationService specializationService) {
        this.specializationService = specializationService;
    }

    // 1. Get All Specializations
    @GetMapping
    public ResponseEntity<List<SpecializationResponse>> findAll() {
        List<SpecializationResponse> result = specializationService.findAll()
                .stream()
                .map(SpecializationResponse::from)
                .toList();
        return ResponseEntity.ok(result);
    }

    // 2. Get Specialization By ID
    @GetMapping("/{id}")
    public ResponseEntity<SpecializationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(SpecializationResponse.from(specializationService.findById(id)));
    }

    // 3. Add New Specialization
    @PostMapping
    public ResponseEntity<SpecializationResponse> addSpecialization(
            @Valid @RequestBody SpecializationRequest request) {
        SpecializationResponse saved = SpecializationResponse.from(
                specializationService.addSpecialization(request.toEntity()));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 4. Update Specialization
    @PutMapping("/{id}")
    public ResponseEntity<SpecializationResponse> updateSpecialization(
            @PathVariable Long id,
            @Valid @RequestBody SpecializationRequest request) {
        return ResponseEntity.ok(SpecializationResponse.from(
                specializationService.updateSpecialization(id, request.toEntity())));
    }

    // 5. Delete Specialization
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpecialization(@PathVariable Long id) {
        specializationService.deleteSpecialization(id);
        return ResponseEntity.noContent().build();
    }
}