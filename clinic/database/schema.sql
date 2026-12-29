-- Clinic Booking System: database schema (MySQL 8+)
--
-- Usage:
--   mysql -u root -p < database/schema.sql
--
-- The application does not create or alter tables (spring.jpa.hibernate.ddl-auto=none),
-- so this file is the source of truth for the database structure.

CREATE DATABASE IF NOT EXISTS clinic_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE clinic_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('PATIENT', 'DOCTOR', 'ADMIN') NOT NULL
);

CREATE TABLE IF NOT EXISTS specializations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS doctors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    user_id BIGINT NOT NULL UNIQUE,
    specialization_id BIGINT NOT NULL,
    CONSTRAINT fk_doctors_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_doctors_specialization
        FOREIGN KEY (specialization_id) REFERENCES specializations (id)
);

CREATE TABLE IF NOT EXISTS patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    birth_date DATE,
    user_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_patients_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Note: there is intentionally no UNIQUE (doctor_id, appointment_time) constraint.
-- A cancelled appointment must free its time slot, so double-booking is prevented
-- in the service layer (non-cancelled appointments only). The index below keeps
-- that lookup fast.
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_time DATETIME NOT NULL,
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    doctor_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    CONSTRAINT fk_appointments_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors (id),
    CONSTRAINT fk_appointments_patient
        FOREIGN KEY (patient_id) REFERENCES patients (id),
    INDEX idx_appointments_doctor_time (doctor_id, appointment_time)
);
