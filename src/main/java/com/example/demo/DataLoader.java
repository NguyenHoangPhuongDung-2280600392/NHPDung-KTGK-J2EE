package com.example.demo;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner initData(RoleRepository roleRepo,
                               PatientRepository patientRepo,
                               DepartmentRepository deptRepo,
                               DoctorRepository doctorRepo,
                               AppointmentRepository appointmentRepo,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (roleRepo.count() == 0) {
                Role adminRole = roleRepo.save(Role.builder().name("ADMIN").build());
                Role patientRole = roleRepo.save(Role.builder().name("PATIENT").build());

                Patient admin = Patient.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin"))
                        .email("admin@clinic.local")
                        .build();
                admin.getRoles().add(adminRole);
                patientRepo.save(admin);

                Patient patient = Patient.builder()
                        .username("patient")
                        .password(passwordEncoder.encode("patient"))
                        .email("patient@clinic.local")
                        .build();
                patient.getRoles().add(patientRole);
                patientRepo.save(patient);

                Department d1 = deptRepo.save(Department.builder().name("Cardiology").build());
                Department d2 = deptRepo.save(Department.builder().name("Pediatrics").build());
                Department d3 = deptRepo.save(Department.builder().name("Neurology").build());
                Department d4 = deptRepo.save(Department.builder().name("Dermatology").build());
                Department d5 = deptRepo.save(Department.builder().name("Orthopedics").build());
                Department d6 = deptRepo.save(Department.builder().name("Obstetrics").build());
                Department d7 = deptRepo.save(Department.builder().name("Hematology").build());

                Doctor doc1 = doctorRepo.save(Doctor.builder().name("Dr. Lê").specialty("Cardiologist").image("https://via.placeholder.com/300x200?text=Cardiology").department(d1).build());
                Doctor doc2 = doctorRepo.save(Doctor.builder().name("Dr. Minh").specialty("Pediatrician").image("https://via.placeholder.com/300x200?text=Pediatrics").department(d2).build());
                Doctor doc3 = doctorRepo.save(Doctor.builder().name("Dr. Hoa").specialty("Neurologist").image("https://via.placeholder.com/300x200?text=Neurology").department(d3).build());
                Doctor doc4 = doctorRepo.save(Doctor.builder().name("Dr. Anh").specialty("Dermatologist").image("https://via.placeholder.com/300x200?text=Dermatology").department(d4).build());
                Doctor doc5 = doctorRepo.save(Doctor.builder().name("Dr. Long").specialty("Orthopedist").image("https://via.placeholder.com/300x200?text=Orthopedics").department(d5).build());
                Doctor doc6 = doctorRepo.save(Doctor.builder().name("Dr. Xuân").specialty("Obstetrician").image("https://via.placeholder.com/300x200?text=Obstetrics").department(d6).build());
                Doctor doc7 = doctorRepo.save(Doctor.builder().name("Dr. Tâm").specialty("Hematologist").image("https://via.placeholder.com/300x200?text=Hematology").department(d7).build());

                appointmentRepo.save(Appointment.builder().patient(patient).doctor(doc1).appointmentDate(java.time.LocalDateTime.now().plusDays(2)).build());
            }
        };
    }
}
