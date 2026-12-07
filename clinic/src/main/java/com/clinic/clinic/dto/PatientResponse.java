
package com.clinic.clinic.dto;

import java.time.LocalDate;

public class PatientResponse {

    private Long id;
    private String fullName;
    private String phone;
    private LocalDate birthDate;
    private Long userId;

    public PatientResponse() {
    }

    public PatientResponse(Long id, String fullName, String phone,
            LocalDate birthDate, Long userId) {

        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.birthDate = birthDate;
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
