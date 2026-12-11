package com.clinic.clinic.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity 
@Table (name = "doctors")
public class Doctor {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private  Long id;

    
@NotBlank (message ="الاسم مطلوب" )
@Size(max = 100, message = "الاسم لا يزيد عن 100 حرف")
    @Column(name = "full_name")  
    private  String fullName;


@NotBlank (message ="رقم الهاتف مطلوب" )
@Pattern (
    regexp = "^01[0125][0-9]{8}$",
    message = "رقم الهاتف يجب أن يكون رقمًا مصريًا صحيحًا مكونًا من 11 رقمًا"
)
    @Column(name = "phone")  
        private String phone;

    @OneToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "user_id")
    private User user;

    // كل تخصص له مية دكتور 
    // كل دكتور واحد لية تخصص واحد 
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "specialization_id")
    private Specialization specialization;

    @OneToMany (mappedBy = "doctor")
    private List<Appointment> appointments;


    public Doctor() {
    }


    public Doctor(Long id, String fullName, String phone, User user, Specialization Specialization) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.user = user;
        this.specialization = Specialization;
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

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Specialization getSpecialization() {
        return this.specialization;
    }

    public void setSpecialization(Specialization specialization) {
        this.specialization = specialization;
    }


}
