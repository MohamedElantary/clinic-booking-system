package com.clinic.clinic.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.clinic.clinic.model.Doctor;

public interface DoctorRepository  extends JpaRepository <Doctor,Long >{

    boolean existsByUserId(Long userId);

    boolean existsBySpecializationId( Long specializationId);
 

    
}
