package com.clinic.clinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DoctorRequest {

    
@NotBlank (message ="الاسم مطلوب" )
@Size(max = 100, message = "الاسم لا يزيد عن 100 حرف")
    private  String fullName;
    
@NotBlank (message ="رقم الهاتف مطلوب" )
@Pattern (
    regexp = "^01[0125][0-9]{8}$",
    message = "رقم الهاتف يجب أن يكون رقمًا مصريًا صحيحًا مكونًا من 11 رقمًا"
)
    private String phone;
    @NotNull (message = "يجب اختيار المستخدم")
private Long userId;

    
@NotNull(message = "يجب اختيار التخصص")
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
