package com.example.hallmgmt.controller;

import com.example.hallmgmt.dto.GroupDTO;
import com.example.hallmgmt.entity.GroupEntity;
import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.service.GroupService;
import com.example.hallmgmt.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GroupController {
    
    private final GroupService groupService;
    private final StudentService studentService;
    
    @PostMapping("/create")
    public ResponseEntity<?> createGroup(Authentication authentication) {
        try {
            String email = authentication.getName();
            Student student = studentService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            // Check if student is already in a group
            if (groupService.isStudentInAnyGroup(student.getStudentId())) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "You are already in a group");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            GroupEntity group = groupService.createGroup(student.getStudentId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Group created successfully");
            response.put("group", GroupDTO.fromEntity(group));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/{groupId}/join")
    public ResponseEntity<?> joinGroup(@PathVariable Long groupId, Authentication authentication) {
        try {
            String email = authentication.getName();
            Student student = studentService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            // Check if student is already in a group
            if (groupService.isStudentInAnyGroup(student.getStudentId())) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "You are already in a group");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            boolean success = groupService.joinGroup(groupId, student.getStudentId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", success ? "Joined group successfully" : "Failed to join group");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/{groupId}/leave")
    public ResponseEntity<?> leaveGroup(@PathVariable Long groupId, Authentication authentication) {
        try {
            String email = authentication.getName();
            Student student = studentService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            boolean success = groupService.leaveGroup(groupId, student.getStudentId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", success ? "Left group successfully" : "Failed to leave group");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @PostMapping("/{groupId}/preferences")
    public ResponseEntity<?> submitRoomPreferences(@PathVariable Long groupId,
                                                 @RequestBody Map<String, Object> request,
                                                 Authentication authentication) {
        try {
            String email = authentication.getName();
            Student student = studentService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            @SuppressWarnings("unchecked")
            List<Integer> preferences = (List<Integer>) request.get("preferences");
            
            boolean success = groupService.submitRoomPreferences(groupId, preferences);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", success ? "Room preferences submitted successfully" : "Failed to submit preferences");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableGroups() {
        try {
            List<GroupDTO> availableGroups = groupService.getAvailableGroups()
                .stream()
                .map(GroupDTO::fromEntity)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(availableGroups);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/my")
    public ResponseEntity<?> getMyGroups(Authentication authentication) {
        try {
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
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/full")
    public ResponseEntity<?> getFullGroups() {
        try {
            List<GroupDTO> fullGroups = groupService.getFullGroups()
                .stream()
                .map(GroupDTO::fromEntity)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(fullGroups);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroupById(@PathVariable Long groupId) {
        try {
            GroupEntity group = groupService.getGroupById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
            
            return ResponseEntity.ok(GroupDTO.fromEntity(group));
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}