
    package com.clinic.clinic.model;

    import com.clinic.clinic.validation.OnCreate;
    import com.fasterxml.jackson.annotation.JsonProperty;

    import jakarta.persistence.Entity;
    import jakarta.persistence.EnumType;
    import jakarta.persistence.Enumerated;
    import jakarta.persistence.GeneratedValue;
    import jakarta.persistence.GenerationType;
    import jakarta.persistence.Id;
    import jakarta.persistence.OneToOne;
    import jakarta.persistence.Table;
    import jakarta.validation.constraints.Email;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.NotNull;
    import jakarta.validation.constraints.Pattern;
    import jakarta.validation.constraints.Size;
    @Entity
    @Table(name = "users")
    public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @NotBlank(message = "الإيميل مطلوب")
        @Email(message = "صيغة الإيميل غير صحيحة")
        @Size(max = 100, message = "الإيميل لا يزيد عن 100 حرف")
        private String email;

        
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(groups = OnCreate.class, message = "كلمة المرور مطلوبة")
        @Pattern(regexp = "^$|^.{6,100}$", message = "كلمة المرور من 6 إلى 100 حرف")
        private String password;

        @NotNull(message = "الدور مطلوب")
        @Enumerated(EnumType.STRING)
        private Role role;
        public enum Role {
            PATIENT,
            ADMIN,
            DOCTOR
        }


        @OneToOne (mappedBy = "user")
        private Patient patient;

        @OneToOne (mappedBy = "user")
        private Doctor doctor;


        public User() {
        }

        public User(Long id, String email, String password, Role role) {
            this.id = id;
            this.email = email;
            this.password = password;
            this.role = role;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }
    }
