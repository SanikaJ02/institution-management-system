
package com.marvellous.MarvellousFullstackPortal.service;

import com.marvellous.MarvellousFullstackPortal.Entity.Role;
import com.marvellous.MarvellousFullstackPortal.Entity.Student;
import com.marvellous.MarvellousFullstackPortal.Entity.User;
import com.marvellous.MarvellousFullstackPortal.Repository.StudentRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.FacultyRepository;
import com.marvellous.MarvellousFullstackPortal.Repository.UserRepository;
import com.marvellous.MarvellousFullstackPortal.dto.LoginRequest;
import com.marvellous.MarvellousFullstackPortal.dto.LoginResponse;
import com.marvellous.MarvellousFullstackPortal.dto.RegistrationResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class UserService
{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;

    @Autowired
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       StudentRepository studentRepository,
                       FacultyRepository facultyRepository)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
    }

    public RegistrationResponse registerUser(User user)
    {
        if(user == null)
        {
            throw new IllegalArgumentException("User details are required");
        }

        if(user.getName() == null || user.getName().isBlank())
        {
            throw new IllegalArgumentException("Name is required");
        }

        if(user.getEmail() == null || user.getEmail().isBlank())
        {
            throw new IllegalArgumentException("Email is required");
        }

        if(user.getPassword() == null || user.getPassword().length() < 8)
        {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters");
        }

        if(user.getPassword().getBytes(StandardCharsets.UTF_8).length > 72)
        {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 bytes");
        }

        if(user.getRole() != Role.STUDENT)
        {
            throw new IllegalArgumentException(
                    "Public registration is allowed only for students");
        }

        if(user.getReferenceId() == null)
        {
            throw new IllegalArgumentException(
                    "Student reference ID is required");
        }

        user.setName(user.getName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase());

        Optional<Student> student =
                studentRepository.findById(user.getReferenceId());

        if(student.isEmpty())
        {
            throw new IllegalArgumentException(
                    "Student record not found");
        }

        if(student.get().getEmail() == null ||
                !student.get().getEmail().trim()
                        .equalsIgnoreCase(user.getEmail()))
        {
            throw new IllegalArgumentException(
                    "Email does not match student record");
        }

        if(userRepository.existsByEmail(user.getEmail()))
        {
            throw new IllegalArgumentException("Email already registered");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);

        return new RegistrationResponse(
                savedUser.getId().toString(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    public LoginResponse loginUser(LoginRequest request)
    {
        if(request == null)
        {
            throw new IllegalArgumentException("Login details are required");
        }

        if(request.getEmail() == null || request.getEmail().isBlank())
        {
            throw new IllegalArgumentException("Email is required");
        }

        if(request.getPassword() == null || request.getPassword().isBlank())
        {
            throw new IllegalArgumentException("Password is required");
        }

        // Find user using email
        String email = request.getEmail().trim().toLowerCase();

        Optional<User> userOptional =
                userRepository.findByEmail(email);

        if(userOptional.isEmpty())
        {
            throw new IllegalArgumentException("Invalid email or password");
        }

        User user = userOptional.get();

        if(user.getRole() == null || user.getPassword() == null)
        {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // Verify entered password with stored BCrypt password
        if(!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()))
        {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // Validate linked Student or Faculty record
        if(user.getRole() == Role.STUDENT)
        {
            if(user.getReferenceId() == null ||
                    !studentRepository.existsById(user.getReferenceId()))
            {
                throw new IllegalArgumentException(
                        "Linked student record not found");
            }
        }
        else if(user.getRole() == Role.FACULTY)
        {
            if(user.getReferenceId() == null ||
                    !facultyRepository.existsById(user.getReferenceId()))
            {
                throw new IllegalArgumentException(
                        "Linked faculty record not found");
            }
        }

        // Generate JWT token
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        // Return login response
        return new LoginResponse(
                token,
                user.getEmail(),
                user.getRole().name()
        );
    }
}
