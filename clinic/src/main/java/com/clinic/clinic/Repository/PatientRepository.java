package com.clinic.clinic.Repository;


import org.springframework.data.jpa.repository.JpaRepository;


import com.clinic.clinic.model.Patient;

public interface PatientRepository extends JpaRepository <Patient,Long >{

    boolean existsByUserId(Long userId);


    
}
