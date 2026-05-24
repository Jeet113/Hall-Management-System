package com.example.hallmgmt.controller;

import com.example.hallmgmt.dto.LoginRequest;
import com.example.hallmgmt.dto.LoginResponse;
import com.example.hallmgmt.dto.StudentSignupRequest;
import com.example.hallmgmt.entity.Admin;
import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.security.JwtUtil;
import com.example.hallmgmt.service.AdminService;
import com.example.hallmgmt.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final StudentService studentService;
    private final AdminService adminService;
    
    @PostMapping("/signup/student")
    public ResponseEntity<?> signupStudent(@RequestBody StudentSignupRequest request) {
        try {
            Student student = mapSignupRequestToStudent(request);
            Student savedStudent = studentService.createStudent(student);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Student registered successfully");
            response.put("studentId", savedStudent.getStudentId());
            response.put("fullName", savedStudent.getFullName());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * Maps StudentSignupRequest DTO to Student entity with proper name field handling
     */
    private Student mapSignupRequestToStudent(StudentSignupRequest request) {
        Student student = new Student();
        student.setStudentId(request.getStudentId());
        student.setAddress(request.getAddress());
        student.setRoomNumber(request.getRoomNumber());
        student.setUniversityEmail(request.getUniversityEmail());
        student.setPhone(request.getPhone());
        student.setPassword(request.getPassword());
        
        // Handle new name fields
        if (request.hasValidNames()) {
            student.setFirstName(request.getFirstName().trim());
            student.setMiddleName(request.getMiddleName() != null ? request.getMiddleName().trim() : null);
            student.setLastName(request.getLastName().trim());
        } else if (request.getName() != null && !request.getName().trim().isEmpty()) {
            // Backward compatibility: if old name field is provided, split it
            student.setName(request.getName()); // This will trigger the splitting logic
        } else {
            throw new IllegalArgumentException("Either firstName/lastName or name must be provided");
        }
        
        return student;
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);
            
            String role = userDetails.getAuthorities().iterator().next().getAuthority();
            
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setRole(role);
            response.setEmail(request.getEmail());
            
            if (role.equals("ROLE_STUDENT")) {
                Student student = studentService.findByEmail(request.getEmail()).orElse(null);
                if (student != null) {
                    response.setStudentId(student.getStudentId());
                    response.setName(student.getFullName()); // Use new full name method
                }
            } else if (role.equals("ROLE_ADMIN")) {
                Admin admin = adminService.findByEmail(request.getEmail()).orElse(null);
                if (admin != null) {
                    response.setName(admin.getName());
                }
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid credentials");
            return ResponseEntity.badRequest().body(error);
        }
    }
}
