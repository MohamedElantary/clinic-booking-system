package com.clinic.clinic.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity 
@Table(name = "specializations")
public class Specialization {
@Id 
@GeneratedValue (strategy = GenerationType.IDENTITY)


   private Long id;
   @NotBlank (message = "التخصص مطلوب")
   @Size(max = 100, message = "اسم التخصص لا يزيد عن 100 حرف")
   private String name ;

   @OneToMany (mappedBy = "specialization")
   private List<Doctor> doctors;


    public Specialization() {
    }


    public Specialization(Long id, String name, List<Doctor> doctors) {
        this.id = id;
        this.name = name;
        this.doctors = doctors;
    }
   

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Doctor> getDoctors() {
        return this.doctors;
    }

    public void setDoctors(List<Doctor> doctors) {
        this.doctors = doctors;
    }

    
}
