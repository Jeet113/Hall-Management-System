package com.example.hallmgmt.repository;

import com.example.hallmgmt.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    List<Payment> findByVerified(boolean verified);
    
    List<Payment> findByStudentStudentId(String studentId);
    
    List<Payment> findByStudentStudentIdAndType(String studentId, Payment.PaymentType type);
    
    List<Payment> findByStudentStudentIdAndVerified(String studentId, boolean verified);
    
    @Query("SELECT p FROM Payment p WHERE p.student.studentId = :studentId AND p.type = 'DINING' AND p.verified = true ORDER BY p.paymentDate DESC")
    List<Payment> findVerifiedDiningPaymentsByStudentId(String studentId);
    
    List<Payment> findTop3ByStudentStudentIdAndTypeAndVerifiedOrderByVerificationDateDesc(
        String studentId, Payment.PaymentType type, boolean verified);
}
