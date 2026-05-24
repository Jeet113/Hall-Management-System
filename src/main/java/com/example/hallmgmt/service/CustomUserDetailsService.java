package com.example.hallmgmt.service;

import com.example.hallmgmt.entity.Admin;
import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.repository.AdminRepository;
import com.example.hallmgmt.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Try to find Student first
        Student student = studentRepository.findByUniversityEmail(email).orElse(null);
        if (student != null) {
            return student; // Return the actual Student entity which implements UserDetails
        }

        // If not found, try Admin
        Admin admin = adminRepository.findByEmail(email).orElse(null);
        if (admin != null) {
            return admin; // Return the actual Admin entity which implements UserDetails
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}
