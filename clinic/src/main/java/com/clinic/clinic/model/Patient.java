package com.clinic.clinic.model;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
@Entity 
@Table (name = "patients")
public class Patient {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

@NotNull (message = "تاريخ الميلاد مطلوب")
@Past(message = "تاريخ الميلاد يجب أن يكون في الماضي")
    @Column (name = "birth_date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate  birthDate ; 

@NotBlank (message ="الاسم مطلوب" )
@Size(max = 100, message = "الاسم لا يزيد عن 100 حرف")
    @Column (name = "full_name")
    private String fullName;

@NotBlank (message ="رقم الهاتف مطلوب" )
@Pattern (
    regexp = "^01[0125][0-9]{8}$",
    message = "رقم الهاتف يجب أن يكون رقمًا مصريًا صحيحًا مكونًا من 11 رقمًا"
)
    @Column (name = "phone")
    private String phone;

@OneToOne(fetch = FetchType.LAZY)
    @JoinColumn (name = "user_id")
    private User user;

        @OneToMany (mappedBy = "patient")
    private List<Appointment> appointments;

    public Patient() {
    }

    public Patient(Long id,  LocalDate birthDate, String fullName, String phone, User user) {
        this.id = id;
        this.birthDate = birthDate;
        this.fullName = fullName;
        this.phone = phone;
        this.user = user;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }



    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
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

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
