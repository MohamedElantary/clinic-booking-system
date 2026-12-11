
package com.clinic.clinic.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PatientRequest {

    @NotBlank(message = "الاسم مطلوب")
    @Size(max = 100, message = "الاسم لا يزيد عن 100 حرف")
    private String fullName;

    @NotBlank(message = "رقم الهاتف مطلوب")
    @Pattern(
        regexp = "^01[0125][0-9]{8}$",
        message = "رقم الهاتف يجب أن يكون رقمًا مصريًا صحيحًا مكونًا من 11 رقمًا"
    )
    private String phone;

    @NotNull(message = "تاريخ الميلاد مطلوب")
    @Past(message = "تاريخ الميلاد يجب أن يكون في الماضي")
    private LocalDate birthDate;

    @NotNull(message = "يجب اختيار المستخدم")
    private Long userId;

    public PatientRequest() {
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
