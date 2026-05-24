package com.example.hallmgmt.controller;

import com.example.hallmgmt.entity.*;
import com.example.hallmgmt.service.*;
import com.example.hallmgmt.dto.PaymentVerificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {
    
    private final StudentService studentService;
    private final AdminService adminService;
    private final GroupService groupService;
    private final PaymentService paymentService;
    private final NoticeService noticeService;
    private final ComplaintService complaintService;
    private final RoomAllocationService roomAllocationService;
   // private final StudentService studentService;
    
    @GetMapping("/payments/unverified")
    public ResponseEntity<?> getUnverifiedPayments() {
        List<Payment> unverifiedPayments = paymentService.getUnverifiedPayments();
        List<PaymentVerificationDTO> dtos = unverifiedPayments.stream()
            .map(payment -> {
                PaymentVerificationDTO dto = new PaymentVerificationDTO();
                dto.setPaymentId(payment.getPaymentId());
                dto.setStudentId(payment.getStudent().getStudentId());
                dto.setStudentName(payment.getStudent().getName());
                dto.setStudentEmail(payment.getStudent().getUniversityEmail());
                dto.setPaymentType(payment.getType().toString());
                dto.setAmount(payment.getAmount());
                dto.setMonthOrInterval(payment.getMonthOrInterval());
                dto.setVerified(payment.isVerified());
                return dto;
            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/payments/verify/{paymentId}")
    public ResponseEntity<?> verifyPayment(@PathVariable Long paymentId) {
        try {
            Payment payment = paymentService.verifyPayment(paymentId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Payment verified successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/payments/add")
    public ResponseEntity<?> addPaymentManually(@RequestBody Map<String, Object> request) {
        try {
            String studentId = (String) request.get("studentId");
            String type = (String) request.get("type");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String monthOrInterval = (String) request.get("monthOrInterval");
            
            Payment payment = paymentService.createVerifiedPayment(
                studentId, 
                Payment.PaymentType.valueOf(type.toUpperCase()), 
                amount, 
                monthOrInterval
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment added successfully");
            response.put("payment", payment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/students")
    public ResponseEntity<?> getAllStudents(@RequestParam(required = false) String search) {
        List<Student> students;
        if (search != null && !search.trim().isEmpty()) {
            students = studentService.searchStudents(search);
        } else {
            students = studentService.getAllStudents();
        }
        return ResponseEntity.ok(students);
    }
    
    @GetMapping("/students/{studentId}")
    public ResponseEntity<?> getStudent(@PathVariable String studentId) {
        Student student = studentService.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        return ResponseEntity.ok(student);
    }
    
    @PutMapping("/students/{studentId}/room")
    public ResponseEntity<?> updateStudentRoom(@PathVariable String studentId, 
                                             @RequestParam String roomNumber) {
        studentService.updateStudentRoom(studentId, roomNumber);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Student room updated successfully");
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/students/{studentId}/room")
    public ResponseEntity<?> clearStudentRoom(@PathVariable String studentId) {
        studentService.clearStudentRoom(studentId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Student room cleared successfully");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/groups")
    public ResponseEntity<?> getAllGroups() {
        List<GroupEntity> groups = groupService.getAllGroups();
        return ResponseEntity.ok(groups);
    }
    
    @GetMapping("/groups/ready-for-allocation")
    public ResponseEntity<?> getGroupsReadyForAllocation() {
        List<GroupEntity> groups = groupService.getGroupsReadyForAllocation();
        return ResponseEntity.ok(groups);
    }
    
    @PostMapping("/room-allocation/allocate")
    public ResponseEntity<?> allocateRooms() {
        try {
            log.info("🏠 Room allocation endpoint called");
            
            Map<String, Object> result = roomAllocationService.allocateRooms();
            
            // Check if the result contains an error
            if (result.containsKey("error")) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("error", result.get("error"));
                errorResponse.put("details", result);
                log.error("❌ Room allocation failed: {}", result.get("error"));
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            result.put("success", true);
            result.put("message", "Room allocation completed successfully");
            
            log.info("✅ Room allocation completed successfully");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("❌ Room allocation endpoint failed with exception: {}", e.getMessage(), e);
            
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Room allocation failed: " + e.getMessage());
            error.put("exception", e.getClass().getSimpleName());
            error.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/room-allocation/debug")
    public ResponseEntity<?> debugRoomAllocation() {
        try {
            log.info("🔍 Debug room allocation endpoint called");
            
            Map<String, Object> debug = roomAllocationService.debugAllocationStatus();
            debug.put("success", true);
            debug.put("timestamp", System.currentTimeMillis());
            
            log.info("✅ Debug completed successfully");
            return ResponseEntity.ok(debug);
            
        } catch (Exception e) {
            log.error("❌ Debug endpoint failed: {}", e.getMessage(), e);
            
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Debug failed: " + e.getMessage());
            error.put("exception", e.getClass().getSimpleName());
            error.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/room-allocation/test")
    public ResponseEntity<?> testRoomAllocationConnection() {
        try {
            log.info("🧪 Test room allocation connection called");
            
            Map<String, Object> result = new HashMap<>();
            
            // Test basic repository access
            List<GroupEntity> allGroups = groupService.getAllGroups();
            List<Student> allStudents = studentService.getAllStudents();
            
            result.put("success", true);
            result.put("totalGroups", allGroups.size());
            result.put("totalStudents", allStudents.size());
            result.put("message", "Connection test successful");
            result.put("timestamp", System.currentTimeMillis());
            
            log.info("✅ Test connection completed successfully");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("❌ Test connection failed: {}", e.getMessage(), e);
            
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Test failed: " + e.getMessage());
            error.put("exception", e.getClass().getSimpleName());
            error.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/room-allocation/clear")
    public ResponseEntity<?> clearAllRoomAssignments() {
        try {
            log.info("🧹 Clear room assignments endpoint called");
            
            Map<String, Object> result = roomAllocationService.clearAllRoomAssignments();
            result.put("success", true);
            result.put("timestamp", System.currentTimeMillis());
            
            log.info("✅ Room assignments cleared successfully");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("❌ Clear room assignments failed: {}", e.getMessage(), e);
            
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "Failed to clear room assignments: " + e.getMessage());
            error.put("exception", e.getClass().getSimpleName());
            error.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/payments")
    public ResponseEntity<?> getAllPayments() {
        List<Payment> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(payments);
    }
    
    @GetMapping("/payments/verified")
    public ResponseEntity<?> getVerifiedPayments() {
        List<Payment> verifiedPayments = paymentService.getVerifiedPayments();
        List<PaymentVerificationDTO> dtos = verifiedPayments.stream()
            .map(payment -> {
                PaymentVerificationDTO dto = new PaymentVerificationDTO();
                dto.setPaymentId(payment.getPaymentId());
                dto.setStudentId(payment.getStudent().getStudentId());
                dto.setStudentName(payment.getStudent().getName());
                dto.setStudentEmail(payment.getStudent().getUniversityEmail());
                dto.setPaymentType(payment.getType().toString());
                dto.setAmount(payment.getAmount());
                dto.setMonthOrInterval(payment.getMonthOrInterval());
                dto.setVerified(payment.isVerified());
                dto.setVerificationDate(payment.getVerificationDate());
                return dto;
            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/payments/stats")
    public ResponseEntity<?> getPaymentStats() {
        List<Payment> allPayments = paymentService.getAllPayments();
        List<Payment> verifiedPayments = paymentService.getVerifiedPayments();
        List<Payment> unverifiedPayments = paymentService.getUnverifiedPayments();
        
        BigDecimal totalAmount = allPayments.stream()
            .map(Payment::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPayments", allPayments.size());
        stats.put("verifiedCount", verifiedPayments.size());
        stats.put("unverifiedCount", unverifiedPayments.size());
        stats.put("totalAmount", totalAmount);
        
        return ResponseEntity.ok(stats);
    }
    
    @PostMapping("/notices")
    public ResponseEntity<?> createNotice(@RequestBody Map<String, String> request, 
                                        Authentication authentication) {
        String email = authentication.getName();
        Admin admin = adminService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        String title = request.get("title");
        String description = request.get("description");
        
        Notice notice = noticeService.createNotice(title, description, admin);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Notice created successfully");
        response.put("notice", notice);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/notices/{noticeId}")
    public ResponseEntity<?> updateNotice(@PathVariable Long noticeId, 
                                        @RequestBody Map<String, String> request) {
        String title = request.get("title");
        String description = request.get("description");
        
        Notice notice = noticeService.updateNotice(noticeId, title, description);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Notice updated successfully");
        response.put("notice", notice);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/notices")
    public ResponseEntity<?> getAllNotices(@RequestParam(required = false) String search) {
        List<Notice> notices;
        if (search != null && !search.trim().isEmpty()) {
            notices = noticeService.searchNotices(search);
        } else {
            notices = noticeService.getAllNotices();
        }
        return ResponseEntity.ok(notices);
    }
    
    @DeleteMapping("/notices/{noticeId}")
    public ResponseEntity<?> deleteNotice(@PathVariable Long noticeId) {
        noticeService.deleteNotice(noticeId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Notice deleted successfully");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/test-auth")
    public ResponseEntity<?> testAuth(Authentication authentication, HttpServletRequest request) {
        System.out.println("=== TEST AUTH ENDPOINT CALLED ===");
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Authorization header: " + request.getHeader("Authorization"));
        System.out.println("Authentication: " + authentication);
        System.out.println("User: " + (authentication != null ? authentication.getName() : "null"));
        System.out.println("Authorities: " + (authentication != null ? authentication.getAuthorities() : "null"));
        
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("authenticated", authentication != null);
            response.put("user", authentication != null ? authentication.getName() : null);
            response.put("authorities", authentication != null ? authentication.getAuthorities() : null);
            response.put("timestamp", System.currentTimeMillis());
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error in test-auth: " + e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("success", false);
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @GetMapping("/complaints")
    public ResponseEntity<?> getAllComplaints(Authentication authentication) {
        try {
            log.info("=== ADMIN COMPLAINTS ENDPOINT CALLED ===");
            log.info("User: {}", authentication != null ? authentication.getName() : "null");
            log.info("Authorities: {}", authentication != null ? authentication.getAuthorities() : "null");
            
            // Check authentication
            if (authentication == null) {
                log.warn("No authentication provided for complaints endpoint");
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Authentication required");
                errorResponse.put("success", false);
                return ResponseEntity.status(401).body(errorResponse);
            }
            
            // Get all complaints with full details (already loaded with JOIN FETCH)
            List<Complaint> complaints = complaintService.getAllComplaints();
            log.info("Successfully fetched {} complaints", complaints.size());
            
            // Convert to DTOs with all necessary information
            List<Map<String, Object>> complaintDTOs = complaints.stream().map(complaint -> {
                Map<String, Object> dto = new HashMap<>();
                
                // Basic complaint information
                dto.put("complaintId", complaint.getComplaintId());
                dto.put("description", complaint.getDescription());
                dto.put("status", complaint.getStatus() != null ? complaint.getStatus().toString() : "PENDING");
                dto.put("submittedAt", complaint.getSubmittedAt());
                dto.put("resolvedAt", complaint.getResolvedAt());
                
                // Student information (loaded with JOIN FETCH)
                if (complaint.getStudent() != null) {
                    Map<String, Object> studentDto = new HashMap<>();
                    studentDto.put("studentId", complaint.getStudent().getStudentId());
                    studentDto.put("name", complaint.getStudent().getName());
                    studentDto.put("universityEmail", complaint.getStudent().getUniversityEmail());
                    dto.put("student", studentDto);
                } else {
                    dto.put("student", null);
                }
                
                // Admin information (loaded with JOIN FETCH, only if resolved)
                if (complaint.getResolvedBy() != null) {
                    Map<String, Object> adminDto = new HashMap<>();
                    adminDto.put("adminId", complaint.getResolvedBy().getAdminId());
                    adminDto.put("name", complaint.getResolvedBy().getName());
                    adminDto.put("email", complaint.getResolvedBy().getEmail());
                    dto.put("resolvedBy", adminDto);
                } else {
                    dto.put("resolvedBy", null);
                }
                
                return dto;
            }).collect(Collectors.toList());
            
            // Create comprehensive response
            Map<String, Object> response = new HashMap<>();
            response.put("complaints", complaintDTOs);
            response.put("total", complaintDTOs.size());
            response.put("success", true);
            response.put("timestamp", System.currentTimeMillis());
            
            // Add statistics
            long pendingCount = complaints.stream()
                .mapToLong(c -> c.getStatus() == Complaint.ComplaintStatus.PENDING ? 1 : 0)
                .sum();
            long resolvedCount = complaints.stream()
                .mapToLong(c -> c.getStatus() == Complaint.ComplaintStatus.RESOLVED ? 1 : 0)
                .sum();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("total", complaints.size());
            stats.put("pending", pendingCount);
            stats.put("resolved", resolvedCount);
            response.put("statistics", stats);
            
            log.info("Successfully processed complaints: total={}, pending={}, resolved={}", 
                    complaints.size(), pendingCount, resolvedCount);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error in complaints endpoint: {}", e.getMessage(), e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch complaints: " + e.getMessage());
            errorResponse.put("success", false);
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    @GetMapping("/complaints/pending")
    public ResponseEntity<?> getPendingComplaints() {
        List<Complaint> complaints = complaintService.getComplaintsByStatus(Complaint.ComplaintStatus.PENDING);
        return ResponseEntity.ok(complaints);
    }
    
    @PostMapping("/complaints/{complaintId}/resolve")
    public ResponseEntity<?> resolveComplaint(@PathVariable Long complaintId, 
                                            Authentication authentication) {
        try {
            log.info("=== RESOLVE COMPLAINT ENDPOINT CALLED ===");
            log.info("Complaint ID: {}", complaintId);
            log.info("User: {}", authentication != null ? authentication.getName() : "null");
            
            if (authentication == null) {
                log.warn("No authentication provided for resolve complaint endpoint");
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Authentication required");
                errorResponse.put("success", false);
                return ResponseEntity.status(401).body(errorResponse);
            }
            
            String email = authentication.getName();
            Admin admin = adminService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
            
            log.info("Admin found: {} (ID: {})", admin.getName(), admin.getAdminId());
            
            Complaint complaint = complaintService.resolveComplaint(complaintId, admin);
            
            log.info("Complaint resolved successfully: {} -> {}", 
                    complaintId, complaint.getStatus());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Complaint resolved successfully");
            response.put("complaint", complaint);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error resolving complaint {}: {}", complaintId, e.getMessage(), e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to resolve complaint: " + e.getMessage());
            errorResponse.put("success", false);
            
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    @GetMapping("/dashboard/stats")
    public ResponseEntity<?> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalStudents", studentService.getAllStudents().size());
        stats.put("totalGroups", groupService.getAllGroups().size());
        stats.put("pendingComplaints", complaintService.getComplaintsByStatus(Complaint.ComplaintStatus.PENDING).size());
        stats.put("unverifiedPayments", paymentService.getUnverifiedPayments().size());
        stats.put("totalNotices", noticeService.getAllNotices().size());
        
        return ResponseEntity.ok(stats);
    }
    
    @PostMapping("/recalculate-dining-points")
    public ResponseEntity<?> recalculateDiningFeePoints() {
        paymentService.recalculateAllDiningFeePoints();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Dining fee points recalculated for all students");
        return ResponseEntity.ok(response);
    }
}
