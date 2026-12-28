package com.clinic.clinic.dto;

import com.clinic.clinic.model.Specialization;

public record SpecializationResponse(Long id, String name) {

    public static SpecializationResponse from(Specialization specialization) {
        return new SpecializationResponse(specialization.getId(), specialization.getName());
    }
}