package com.example.hallmgmt.service;

import com.example.hallmgmt.dto.ComplaintDTO;
import com.example.hallmgmt.entity.Admin;
import com.example.hallmgmt.entity.Complaint;
import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.repository.ComplaintRepository;
import com.example.hallmgmt.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintService {
    
    private final ComplaintRepository complaintRepository;
    private final StudentRepository studentRepository;
    
    /**
     * Create a new complaint
     */
    @Transactional
    public Complaint createComplaint(String studentId, String description) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Complaint description cannot be empty");
        }
        
        Student student = studentRepository.findById(studentId.trim())
            .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));
        
        Complaint complaint = new Complaint();
        complaint.setStudent(student);
        complaint.setDescription(description.trim());
        complaint.setStatus(Complaint.ComplaintStatus.PENDING);
        complaint.setSubmittedAt(LocalDateTime.now());
        
        return complaintRepository.save(complaint);
    }
    
    /**
     * Resolve a complaint
     */
    @Transactional
    public Complaint resolveComplaint(Long complaintId, Admin resolvedBy) {
        if (complaintId == null) {
            throw new IllegalArgumentException("Complaint ID cannot be null");
        }
        if (resolvedBy == null) {
            throw new IllegalArgumentException("Admin is required to resolve complaint");
        }
        
        Complaint complaint = complaintRepository.findByIdWithDetails(complaintId)
            .orElseThrow(() -> new RuntimeException("Complaint not found with ID: " + complaintId));
        
        if (complaint.getStatus() == Complaint.ComplaintStatus.RESOLVED) {
            throw new RuntimeException("Complaint is already resolved");
        }
        
        complaint.setStatus(Complaint.ComplaintStatus.RESOLVED);
        complaint.setResolvedBy(resolvedBy);
        complaint.setResolvedAt(LocalDateTime.now());
        
        return complaintRepository.save(complaint);
    }
    
    /**
     * Get complaints by student ID
     */
    @Transactional(readOnly = true)
    public List<Complaint> getComplaintsByStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        
        return complaintRepository.findByStudentStudentIdWithDetails(studentId.trim());
    }
    
    /**
     * Get complaints by status
     */
    @Transactional(readOnly = true)
    public List<Complaint> getComplaintsByStatus(Complaint.ComplaintStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        
        return complaintRepository.findByStatusWithDetails(status);
    }
    
    /**
     * Get all complaints
     */
    @Transactional(readOnly = true)
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllOrderBySubmittedAtDesc();
    }
    
    /**
     * Get complaint by ID with full details
     */
    @Transactional(readOnly = true)
    public Optional<Complaint> getComplaintById(Long complaintId) {
        if (complaintId == null) {
            return Optional.empty();
        }
        
        return complaintRepository.findByIdWithDetails(complaintId);
    }
    
    /**
     * Delete complaint by ID
     */
    @Transactional
    public void deleteComplaint(Long complaintId) {
        if (complaintId == null) {
            throw new IllegalArgumentException("Complaint ID cannot be null");
        }
        
        if (!complaintRepository.existsById(complaintId)) {
            throw new RuntimeException("Complaint not found with ID: " + complaintId);
        }
        
        complaintRepository.deleteById(complaintId);
    }
    
    /**
     * Search complaints by description
     */
    @Transactional(readOnly = true)
    public List<Complaint> searchComplaints(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllComplaints();
        }
        
        return complaintRepository.findByDescriptionContainingIgnoreCase(keyword.trim());
    }
    
    /**
     * Get complaint statistics
     */
    @Transactional(readOnly = true) 
    public ComplaintStats getComplaintStats() {
        Long totalComplaints = complaintRepository.countTotalComplaints();
        Long pendingComplaints = complaintRepository.countByStatus(Complaint.ComplaintStatus.PENDING);
        Long resolvedComplaints = complaintRepository.countByStatus(Complaint.ComplaintStatus.RESOLVED);
        
        return new ComplaintStats(totalComplaints, pendingComplaints, resolvedComplaints);
    }
    
    /**
     * Get recent complaints for dashboard
     */
    @Transactional(readOnly = true)
    public List<Complaint> getRecentComplaints(int limit) {
        List<Complaint> allComplaints = complaintRepository.findRecentComplaints();
        
        return allComplaints.stream()
                .limit(limit)
                .toList();
    }
    
    /**
     * Inner class for complaint statistics
     */
    public static class ComplaintStats {
        private final Long total;
        private final Long pending;
        private final Long resolved;
        
        public ComplaintStats(Long total, Long pending, Long resolved) {
            this.total = total;
            this.pending = pending;
            this.resolved = resolved;
        }
        
        public Long getTotal() { return total; }
        public Long getPending() { return pending; }
        public Long getResolved() { return resolved; }
    }
}
