package com.clinic.clinic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "الإيميل مطلوب")
    @Email(message = "صيغة الإيميل غير صحيحة")
    @Size(max = 100, message = "الإيميل لا يزيد عن 100 حرف")
    private String email;

    @NotBlank(message = "كلمة المرور مطلوبة")
    @Size(min = 6, max = 100, message = "كلمة المرور من 6 إلى 100 حرف")
    private String password;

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
}