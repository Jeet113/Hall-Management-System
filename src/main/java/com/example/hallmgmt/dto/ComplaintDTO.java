package com.example.hallmgmt.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintDTO {
    private Long complaintId;
    private String description;
    private String status;
    private LocalDateTime submittedAt;
    private LocalDateTime resolvedAt;
    
    // Student information (avoiding entity reference)
    private StudentInfo student;
    
    // Admin information (avoiding entity reference)
    private AdminInfo resolvedBy;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentInfo {
        private String studentId;
        private String name;
        private String universityEmail;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminInfo {
        private Long adminId;
        private String name;
        private String email;
    }
}