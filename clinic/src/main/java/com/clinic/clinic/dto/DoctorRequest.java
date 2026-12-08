package com.clinic.clinic.dto;



public class DoctorRequest {


    private  String fullName;
    private String phone;
    private Long userId;
    private Long specializationId;


 public DoctorRequest() {
    }

    public DoctorRequest( String fullName, String phone, Long userId, Long specializationId) {
        this.fullName = fullName;
        this.phone = phone;
        this.userId = userId;
        this.specializationId = specializationId;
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



    
}
