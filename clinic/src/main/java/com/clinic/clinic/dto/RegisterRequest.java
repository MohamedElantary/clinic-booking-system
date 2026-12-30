package com.clinic.clinic.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "الإيميل مطلوب")
    @Email(message = "صيغة الإيميل غير صحيحة")
    @Size(max = 100, message = "الإيميل لا يزيد عن 100 حرف")
    private String email;

    @NotBlank(message = "كلمة المرور مطلوبة")
    @Size(min = 6, max = 100, message = "كلمة المرور من 6 إلى 100 حرف")
    private String password;

    @NotBlank(message = "الاسم الكامل مطلوب")
    @Size(max = 100, message = "الاسم لا يزيد عن 100 حرف")
    private String fullName;

    @Pattern(regexp = "^$|^[0-9+]{7,20}$", message = "رقم التليفون غير صحيح")
    private String phone;

    @NotNull(message = "تاريخ الميلاد مطلوب")
    @Past(message = "تاريخ الميلاد لازم يكون في الماضي")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    public RegisterRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
}