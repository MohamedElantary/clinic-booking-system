package com.clinic.clinic.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;


import com.clinic.clinic.model.User;

public interface UserRepository extends JpaRepository <User,Long > {

Optional<User> findByEmail(String email);
boolean existsByEmail(String email);

// هات المستخدمين اللي دورهم مريض ومش مربوطين ببيشنت
      @Query("SELECT u FROM User u WHERE u.role = :role "        //معناه: هات المستخدمين اللي دورهم يساوي الدور اللي أنا هبعته للدالة.
        + "AND u.id NOT IN (SELECT p.user.id FROM Patient p)") 
        // بتاعهم مش موجود عند المرضى المسجلين بالفعل. ID  هات المستخدمين اللي رقم الـ
List<User> findUsersWithoutPatient(@Param("role") User.Role role);

      @Query("SELECT u FROM User u WHERE u.role = :role "        //معناه: هات المستخدمين اللي دورهم يساوي الدور اللي أنا هبعته للدالة.
        + "AND u.id NOT IN (SELECT p.user.id FROM Doctor p)") 
        // بتاعهم مش موجود عند المرضى المسجلين بالفعل. ID  هات المستخدمين اللي رقم الـ
List<User> findUsersWithoutDoctor(@Param("role") User.Role role);

    
}
