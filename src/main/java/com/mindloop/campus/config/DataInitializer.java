package com.mindloop.campus.config;

import com.mindloop.campus.entity.*;
import com.mindloop.campus.enums.ResourceType;
import com.mindloop.campus.enums.RiskLevel;
import com.mindloop.campus.enums.RoleName;
import com.mindloop.campus.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(RoleRepository roleRepository,
                               UserRepository userRepository,
                               StudentRepository studentRepository,
                               ProfessionalRepository professionalRepository,
                               SupportResourceRepository supportResourceRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseGet(() -> roleRepository.save(new Role(RoleName.ADMIN)));
            Role studentRole = roleRepository.findByName(RoleName.STUDENT)
                    .orElseGet(() -> roleRepository.save(new Role(RoleName.STUDENT)));
            Role professionalRole = roleRepository.findByName(RoleName.PROFESSIONAL)
                    .orElseGet(() -> roleRepository.save(new Role(RoleName.PROFESSIONAL)));

            if (!userRepository.existsByEmail("admin@mindloop.edu")) {
                AppUser admin = userRepository.save(new AppUser(
                        "Administrador MindLoop",
                        "admin@mindloop.edu",
                        passwordEncoder.encode("admin123"),
                        adminRole
                ));
                admin.setActive(true);
            }

            if (!userRepository.existsByEmail("estudiante@mindloop.edu")) {
                AppUser studentUser = userRepository.save(new AppUser(
                        "Estudiante Demo",
                        "estudiante@mindloop.edu",
                        passwordEncoder.encode("student123"),
                        studentRole
                ));
                studentRepository.save(new Student(studentUser, "Ingeniería de Sistemas", 5));
            }

            if (!userRepository.existsByEmail("profesional@mindloop.edu")) {
                AppUser professionalUser = userRepository.save(new AppUser(
                        "Profesional Bienestar",
                        "profesional@mindloop.edu",
                        passwordEncoder.encode("pro12345"),
                        professionalRole
                ));
                professionalRepository.save(new Professional(professionalUser, "Psicología y bienestar universitario"));
            }

            if (supportResourceRepository.count() == 0) {
                supportResourceRepository.save(new SupportResource(
                        "Guía rápida de respiración consciente",
                        ResourceType.GUIA,
                        "Ejercicio breve para reducir tensión y organizar pensamientos.",
                        "https://example.com/respiracion",
                        RiskLevel.BAJO
                ));
                supportResourceRepository.save(new SupportResource(
                        "Planificador académico de 20 minutos",
                        ResourceType.ACTIVIDAD,
                        "Actividad para dividir tareas grandes en acciones pequeñas.",
                        "https://example.com/planificador",
                        RiskLevel.MEDIO
                ));
                supportResourceRepository.save(new SupportResource(
                        "Contacto de bienestar universitario",
                        ResourceType.CONTACTO,
                        "Canal institucional para solicitar acompañamiento preventivo.",
                        "https://example.com/bienestar",
                        RiskLevel.ALTO
                ));
                supportResourceRepository.save(new SupportResource(
                        "Ruta urgente de acompañamiento",
                        ResourceType.CONTACTO,
                        "Recurso para priorizar revisión profesional ante señales críticas.",
                        "https://example.com/ruta-urgente",
                        RiskLevel.CRITICO
                ));
            }
        };
    }
}
