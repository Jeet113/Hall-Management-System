package com.example.hallmgmt.service;

import com.example.hallmgmt.entity.GroupEntity;
import com.example.hallmgmt.entity.Payment;
import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.repository.GroupRepository;
import com.example.hallmgmt.repository.PaymentRepository;
import com.example.hallmgmt.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final GroupService groupService;
    private final GroupRepository groupRepository;
    
    public List<Payment> getUnverifiedPayments() {
        return paymentRepository.findByVerified(false);
    }
    
    public List<Payment> getVerifiedPayments() {
        return paymentRepository.findByVerified(true);
    }
    
    public Payment verifyPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        payment.setVerified(true);
        payment.setVerificationDate(LocalDateTime.now());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Update dining fee points if this is a DINING payment
        if (payment.getType() == Payment.PaymentType.DINING) {
            updateDiningFeePoints(payment.getStudent().getStudentId());
        }
        
        return savedPayment;
    }
    
    public Payment createPayment(String studentId, Payment.PaymentType type, BigDecimal amount, String monthOrInterval) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Payment payment = new Payment();
        payment.setStudent(student);
        payment.setType(type);
        payment.setAmount(amount);
        payment.setMonthOrInterval(monthOrInterval);
        payment.setVerified(false);
        payment.setPaymentDate(LocalDateTime.now());
        
        return paymentRepository.save(payment);
    }
    
    public Payment createVerifiedPayment(String studentId, Payment.PaymentType type, BigDecimal amount, String monthOrInterval) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Payment payment = new Payment();
        payment.setStudent(student);
        payment.setType(type);
        payment.setAmount(amount);
        payment.setMonthOrInterval(monthOrInterval);
        payment.setVerified(true);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setVerificationDate(LocalDateTime.now());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Update dining fee points if this is a DINING payment
        if (type == Payment.PaymentType.DINING) {
            updateDiningFeePoints(studentId);
        }
        
        return savedPayment;
    }
    
    public List<Payment> getPaymentsByStudent(String studentId) {
        return paymentRepository.findByStudentStudentId(studentId);
    }
    
    public List<Payment> getVerifiedPaymentsByStudent(String studentId) {
        return paymentRepository.findByStudentStudentIdAndVerified(studentId, true);
    }
    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
    
    public Optional<Payment> getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId);
    }
    
    public void deletePayment(Long paymentId) {
        paymentRepository.deleteById(paymentId);
    }
    
    public void updateDiningFeePoints(String studentId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Get last 3 verified DINING payments ordered by verification date (most recent first)
        List<Payment> recentDiningPayments = paymentRepository
            .findTop3ByStudentStudentIdAndTypeAndVerifiedOrderByVerificationDateDesc(
                studentId, Payment.PaymentType.DINING, true);
        
        // Calculate dining fee points: 3 payments = 3pts, 2 payments = 2pts, 1 payment = 1pt, 0 payments = 0pts
        int diningFeePoints = recentDiningPayments.size();
        
        student.setDiningFeePoints(diningFeePoints);
        student.updateTotalPoints(); // Calculate total points = base points + dining fee points
        studentRepository.save(student);
        
        // Update all groups that this student is part of
        updateGroupPointsForStudent(student);
    }
    
    public void recalculateAllDiningFeePoints() {
        List<Student> allStudents = studentRepository.findAll();
        for (Student student : allStudents) {
            updateDiningFeePoints(student.getStudentId());
        }
    }
    
    private void updateGroupPointsForStudent(Student student) {
        // Update all groups where this student is the creator
        List<GroupEntity> createdGroups = groupService.getGroupsByCreator(student.getStudentId());
        for (GroupEntity group : createdGroups) {
            group.calculateTotalPoints();
            groupRepository.save(group);
        }
        
        // Update all groups where this student is a member  
        List<GroupEntity> memberGroups = groupService.getGroupsByMember(student.getStudentId());
        for (GroupEntity group : memberGroups) {
            group.calculateTotalPoints();
            groupRepository.save(group);
        }
    }
}
