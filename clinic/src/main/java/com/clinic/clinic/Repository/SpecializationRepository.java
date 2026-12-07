package com.clinic.clinic.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.clinic.clinic.model.Specialization;

public interface SpecializationRepository extends JpaRepository <Specialization,Long > {

boolean existsByName (String name );
    
}
