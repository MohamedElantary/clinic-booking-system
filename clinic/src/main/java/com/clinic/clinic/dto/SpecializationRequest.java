package com.clinic.clinic.dto;

import com.clinic.clinic.model.Specialization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpecializationRequest(
        @NotBlank(message = "اسم التخصص مطلوب")
        @Size(max = 100, message = "الاسم لا يزيد عن 100 حرف")
        String name) {

    public Specialization toEntity() {
        Specialization specialization = new Specialization();
        specialization.setName(name);
        return specialization;
    }
}