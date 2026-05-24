package com.example.hallmgmt.repository;

import com.example.hallmgmt.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    
    /**
     * Find complaints by student ID
     */
    @Query("SELECT c FROM Complaint c LEFT JOIN FETCH c.student LEFT JOIN FETCH c.resolvedBy " +
           "WHERE c.student.studentId = :studentId ORDER BY c.submittedAt DESC")
    List<Complaint> findByStudentStudentIdWithDetails(@Param("studentId") String studentId);
    
    /**
     * Find complaints by status
     */
    @Query("SELECT c FROM Complaint c LEFT JOIN FETCH c.student LEFT JOIN FETCH c.resolvedBy " +
           "WHERE c.status = :status ORDER BY c.submittedAt DESC")
    List<Complaint> findByStatusWithDetails(@Param("status") Complaint.ComplaintStatus status);
    
    /**
     * Find all complaints with all details loaded
     */
    @Query("SELECT c FROM Complaint c LEFT JOIN FETCH c.student LEFT JOIN FETCH c.resolvedBy " +
           "ORDER BY c.submittedAt DESC")
    List<Complaint> findAllOrderBySubmittedAtDesc();
    
    /**
     * Find complaint by ID with all details
     */
    @Query("SELECT c FROM Complaint c LEFT JOIN FETCH c.student LEFT JOIN FETCH c.resolvedBy " +
           "WHERE c.complaintId = :complaintId")
    Optional<Complaint> findByIdWithDetails(@Param("complaintId") Long complaintId);
    
    /**
     * Count complaints by status
     */
    @Query("SELECT COUNT(c) FROM Complaint c WHERE c.status = :status")
    Long countByStatus(@Param("status") Complaint.ComplaintStatus status);
    
    /**
     * Count total complaints
     */
    @Query("SELECT COUNT(c) FROM Complaint c")
    Long countTotalComplaints();
    
    /**
     * Find recent complaints (for dashboard)
     */
    @Query("SELECT c FROM Complaint c LEFT JOIN FETCH c.student LEFT JOIN FETCH c.resolvedBy " +
           "ORDER BY c.submittedAt DESC")
    List<Complaint> findRecentComplaints();
    
    /**
     * Search complaints by description keyword
     */
    @Query("SELECT c FROM Complaint c LEFT JOIN FETCH c.student LEFT JOIN FETCH c.resolvedBy " +
           "WHERE LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY c.submittedAt DESC")
    List<Complaint> findByDescriptionContainingIgnoreCase(@Param("keyword") String keyword);
}
