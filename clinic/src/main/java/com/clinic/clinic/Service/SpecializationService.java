package com.clinic.clinic.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.clinic.clinic.Repository.SpecializationRepository;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Specialization;

import org.springframework.transaction.annotation.Transactional;

@Service 
public class SpecializationService {

    SpecializationRepository SpecializationRepository;

    public SpecializationService(SpecializationRepository SpecializationRepository) {
        this.SpecializationRepository = SpecializationRepository;
    }

    public List<Specialization> findAll() {
        return SpecializationRepository.findAll();
    }

    public Specialization findById(Long id) {
        return SpecializationRepository.findById(id).orElseThrow(
            () -> new ResourceNotFoundException("Specialization Not Found")
        );
    }

    public Specialization addSpecialization(Specialization specialization) {
        if (SpecializationRepository.existsByName(specialization.getName())) {
            throw new DuplicateResourceException("Specialization already exists!");
        }

        return SpecializationRepository.save(specialization);
    }

    @Transactional
    public Specialization updateSpecialization(long id, Specialization updatedSpecialization) {
        Specialization existingSpecialization = findById(id);

        boolean nameChanged = !existingSpecialization.getName().equals(updatedSpecialization.getName());

        if (nameChanged && SpecializationRepository.existsByName(updatedSpecialization.getName())) {
            throw new DuplicateResourceException("Specialization already exists!");
        }

        existingSpecialization.setName(updatedSpecialization.getName());

        return SpecializationRepository.save(existingSpecialization);
    }

    @Transactional
    public void deleteSpecialization(long id) {
        Specialization existingSpecialization = findById(id);

        SpecializationRepository.delete(existingSpecialization);
    }
}