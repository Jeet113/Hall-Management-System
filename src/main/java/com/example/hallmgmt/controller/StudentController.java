package com.example.hallmgmt.controller;

import com.example.hallmgmt.dto.GroupDTO;
import com.example.hallmgmt.entity.*;
import com.example.hallmgmt.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentController {
    
    private final StudentService studentService;
    private final GroupService groupService;
    private final PaymentService paymentService;
    private final NoticeService noticeService;
    private final ComplaintService complaintService;
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("studentId", student.getStudentId());
        profile.put("name", student.getName());
        profile.put("address", student.getAddress());
        profile.put("roomNumber", student.getRoomNumber());
        profile.put("universityEmail", student.getUniversityEmail());
        profile.put("phone", student.getPhone());
        profile.put("pointsBase", student.getPointsBase());
        profile.put("diningFeePoints", student.getDiningFeePoints());
        profile.put("totalPoints", student.getTotalPoints());
        
        return ResponseEntity.ok(profile);
    }
    
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Student student, Authentication authentication) {
        String email = authentication.getName();
        Student existingStudent = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        existingStudent.setName(student.getName());
        existingStudent.setAddress(student.getAddress());
        existingStudent.setPhone(student.getPhone());
        
        Student updatedStudent = studentService.updateStudent(existingStudent);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Profile updated successfully");
        response.put("student", updatedStudent);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/groups")
    public ResponseEntity<?> createGroup(Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        GroupEntity group = groupService.createGroup(student.getStudentId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Group created successfully");
        response.put("groupId", group.getGroupId());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/groups/{groupId}/join")
    public ResponseEntity<?> joinGroup(@PathVariable Long groupId, Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        boolean success = groupService.joinGroup(groupId, student.getStudentId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", success ? "Joined group successfully" : "Failed to join group");
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/groups/{groupId}/leave")
    public ResponseEntity<?> leaveGroup(@PathVariable Long groupId, Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        boolean success = groupService.leaveGroup(groupId, student.getStudentId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", success ? "Left group successfully" : "Failed to leave group");
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/groups/{groupId}/preferences")
    public ResponseEntity<?> submitRoomPreferences(@PathVariable Long groupId,
                                                 @RequestBody List<Integer> preferences,
                                                 Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        boolean success = groupService.submitRoomPreferences(groupId, preferences);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", success ? "Room preferences submitted successfully" : "Failed to submit preferences");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/groups")
    public ResponseEntity<?> getMyGroups(Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        List<GroupDTO> createdGroups = groupService.getGroupsByCreator(student.getStudentId())
            .stream()
            .map(GroupDTO::fromEntity)
            .collect(Collectors.toList());
            
        List<GroupDTO> memberGroups = groupService.getGroupsByMember(student.getStudentId())
            .stream()
            .map(GroupDTO::fromEntity)
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("createdGroups", createdGroups);
        response.put("memberGroups", memberGroups);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/groups/all")
    public ResponseEntity<?> getAllGroups() {
        List<GroupDTO> groups = groupService.getAllGroups()
            .stream()
            .map(GroupDTO::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(groups);
    }
    
    @PostMapping("/payments")
    public ResponseEntity<?> createPayment(@RequestBody Map<String, Object> paymentData,
                                         Authentication authentication) {
        try {
            String email = authentication.getName();
            Student student = studentService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            String type = (String) paymentData.get("type");
            BigDecimal amount = new BigDecimal(paymentData.get("amount").toString());
            String monthOrInterval = (String) paymentData.get("monthOrInterval");
            
            Payment.PaymentType paymentType = Payment.PaymentType.valueOf(type.toUpperCase());
            Payment payment = paymentService.createPayment(student.getStudentId(), paymentType, amount, monthOrInterval);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment created successfully");
            response.put("payment", payment);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/payments")
    public ResponseEntity<?> getMyPayments(Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        List<Payment> payments = paymentService.getPaymentsByStudent(student.getStudentId());
        return ResponseEntity.ok(payments);
    }
    
    @GetMapping("/notices")
    public ResponseEntity<?> getNotices(@RequestParam(required = false) String search) {
        List<Notice> notices;
        if (search != null && !search.trim().isEmpty()) {
            notices = noticeService.searchNotices(search);
        } else {
            notices = noticeService.getAllNotices();
        }
        return ResponseEntity.ok(notices);
    }
    
    @PostMapping("/complaints")
    public ResponseEntity<?> createComplaint(@RequestBody Map<String, String> request, 
                                           Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        String description = request.get("description");
        Complaint complaint = complaintService.createComplaint(student.getStudentId(), description);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Complaint submitted successfully");
        response.put("complaint", complaint);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/complaints")
    public ResponseEntity<?> getMyComplaints(Authentication authentication) {
        String email = authentication.getName();
        Student student = studentService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        List<Complaint> complaints = complaintService.getComplaintsByStudent(student.getStudentId());
        return ResponseEntity.ok(complaints);
    }
}
