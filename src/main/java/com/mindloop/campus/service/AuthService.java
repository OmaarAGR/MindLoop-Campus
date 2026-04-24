package com.mindloop.campus.service;

import com.mindloop.campus.dto.AuthResponse;
import com.mindloop.campus.dto.LoginRequest;
import com.mindloop.campus.dto.RegisterRequest;
import com.mindloop.campus.dto.UserResponse;
import com.mindloop.campus.entity.AppUser;
import com.mindloop.campus.entity.Professional;
import com.mindloop.campus.entity.Role;
import com.mindloop.campus.entity.Student;
import com.mindloop.campus.enums.RoleName;
import com.mindloop.campus.exception.BadRequestException;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.ProfessionalRepository;
import com.mindloop.campus.repository.RoleRepository;
import com.mindloop.campus.repository.StudentRepository;
import com.mindloop.campus.repository.UserRepository;
import com.mindloop.campus.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final ProfessionalRepository professionalRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       StudentRepository studentRepository,
                       ProfessionalRepository professionalRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.professionalRepository = professionalRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Ya existe un usuario registrado con ese correo");
        }

        RoleName roleName = request.role();
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName)));

        AppUser user = new AppUser(
                request.fullName(),
                request.email().toLowerCase(),
                passwordEncoder.encode(request.password()),
                role
        );
        AppUser savedUser = userRepository.save(user);

        if (roleName == RoleName.STUDENT) {
            studentRepository.save(new Student(savedUser, request.program(), request.semester()));
        }

        if (roleName == RoleName.PROFESSIONAL) {
            String specialty = request.specialty() == null ? "Bienestar universitario" : request.specialty();
            professionalRepository.save(new Professional(savedUser, specialty));
        }

        String token = jwtService.generateToken(savedUser);
        return new AuthResponse(token, "Bearer", toUserResponse(savedUser));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );

        AppUser user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", toUserResponse(user));
    }

    public UserResponse getCurrentUser(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return toUserResponse(user);
    }

    private UserResponse toUserResponse(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().getName().name(),
                user.isActive()
        );
    }
}
