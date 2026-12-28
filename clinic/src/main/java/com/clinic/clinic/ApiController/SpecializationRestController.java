
package com.clinic.clinic.ApiController;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

import jakarta.validation.Valid;

import com.clinic.clinic.Service.SpecializationService;
import com.clinic.clinic.model.Specialization;

@RestController
@RequestMapping("/api/specializations")
public class SpecializationRestController {

    private final SpecializationService specializationService;

    public SpecializationRestController(SpecializationService specializationService) {
        this.specializationService = specializationService;
    }

    // 1. Get All Specializations
    @GetMapping
    public ResponseEntity<List<Specialization>> findAll() {
        return ResponseEntity.ok(specializationService.findAll());
    }

    // 2. Get Specialization By ID
    @GetMapping("/{id}")
    public ResponseEntity<Specialization> findById(@PathVariable Long id) {
        return ResponseEntity.ok(specializationService.findById(id));
    }

    // 3. Add New Specialization
    @PostMapping
    public ResponseEntity<Specialization> addSpecialization(
            @Valid @RequestBody Specialization specialization) {

        Specialization savedSpecialization =
                specializationService.addSpecialization(specialization);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedSpecialization);
    }

    // 4. Update Specialization
    @PutMapping("/{id}")
    public ResponseEntity<Specialization> updateSpecialization(
            @PathVariable Long id,
            @Valid @RequestBody Specialization updatespecialization) {

        return ResponseEntity.ok(
                specializationService.updateSpecialization(id, updatespecialization));
    }

    // 5. Delete Specialization
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpecialization(@PathVariable Long id) {
        specializationService.deleteSpecialization(id);
        return ResponseEntity.noContent().build();
    }
}
