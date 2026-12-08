package com.clinic.clinic.dto;

public class DoctorResponse {

    

    private  Long id;
    private  String fullName;
    private String phone;
    private Long userId;
    private Long specializationId;
    private String specializationName;

    


    public DoctorResponse() {
    }

    public DoctorResponse(Long id, String fullName, String phone, Long userId, Long specializationId, String specializationName) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.userId = userId;
        this.specializationId = specializationId;
        this.specializationName = specializationName;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return this.fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSpecializationId() {
        return this.specializationId;
    }

    public void setSpecializationId(Long specializationId) {
        this.specializationId = specializationId;
    }

    public String getSpecializationName() {
        return this.specializationName;
    }

    public void setSpecializationName(String specializationName) {
        this.specializationName = specializationName;
    }

    
}
