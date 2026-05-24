package com.example.hallmgmt.service;

import com.example.hallmgmt.entity.GroupEntity;
import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.repository.GroupRepository;
import com.example.hallmgmt.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GroupService {
    
    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final RoomAllocationService roomAllocationService;
    
    // Helper method to ensure students have updated points
    private void ensureStudentPointsUpdated() {
        List<Student> allStudents = studentRepository.findAll();
        boolean needsUpdate = false;
        for (Student student : allStudents) {
            if (student.getTotalPoints() == null || student.getTotalPoints() == 0) {
                student.updateTotalPoints();
                needsUpdate = true;
            }
        }
        if (needsUpdate) {
            studentRepository.saveAll(allStudents);
        }
    }
    
    @Transactional
    public GroupEntity createGroup(String creatorId) {
        ensureStudentPointsUpdated(); // Make sure all student points are calculated
        
        Student creator = studentRepository.findById(creatorId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Ensure creator's points are updated
        if (creator.getTotalPoints() == null) {
            creator.updateTotalPoints();
            studentRepository.save(creator);
        }
        
        GroupEntity group = new GroupEntity();
        group.setCreator(creator);
        group.addMember(creator);
        group.calculateTotalPoints();
        
        return groupRepository.save(group);
    }
    
    @Transactional
    public boolean joinGroup(Long groupId, String studentId) {
        GroupEntity group = groupRepository.findById(groupId)
            .orElseThrow(() -> new RuntimeException("Group not found"));
        
        if (group.isFull()) {
            throw new RuntimeException("Group is full");
        }
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Ensure student's points are updated
        if (student.getTotalPoints() == null) {
            student.updateTotalPoints();
            studentRepository.save(student);
        }
        
        if (group.getMembers().contains(student)) {
            throw new RuntimeException("Student already in group");
        }
        
        group.addMember(student);
        group.calculateTotalPoints();
        groupRepository.save(group);
        
        return true;
    }
    
    @Transactional
    public boolean leaveGroup(Long groupId, String studentId) {
        GroupEntity group = groupRepository.findById(groupId)
            .orElseThrow(() -> new RuntimeException("Group not found"));
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        if (group.getCreator().getStudentId().equals(studentId)) {
            throw new RuntimeException("Creator cannot leave group");
        }
        
        group.removeMember(student);
        group.calculateTotalPoints();
        groupRepository.save(group);
        
        return true;
    }
    
    @Transactional
    public boolean submitRoomPreferences(Long groupId, List<Integer> preferences) {
        GroupEntity group = groupRepository.findById(groupId)
            .orElseThrow(() -> new RuntimeException("Group not found"));
        
        if (!group.canSubmitPreferences()) {
            throw new RuntimeException("Group must be full and have not submitted preferences yet");
        }
        
        if (!group.areValidPreferences(preferences)) {
            throw new RuntimeException("Invalid room preferences. Must be 4 unique valid room numbers (101-127, 201-227, 301-327, 401-427)");
        }
        
        group.setPreferences(preferences);
        group.setPreferencesSubmittedAt(LocalDateTime.now());
        groupRepository.save(group);
        
        return true;
    }
    
    @Transactional(readOnly = true)
    public List<GroupEntity> getGroupsByCreator(String studentId) {
        List<GroupEntity> groups = groupRepository.findByCreatorStudentId(studentId);
        // Ensure all members in these groups have updated points calculated in memory
        groups.forEach(group -> {
            group.getMembers().forEach(member -> {
                if (member.getTotalPoints() == null || member.getTotalPoints() == 0) {
                    member.updateTotalPoints();
                }
            });
            group.calculateTotalPoints();
        });
        return groups;
    }

    @Transactional(readOnly = true)
    public List<GroupEntity> getGroupsByMember(String studentId) {
        List<GroupEntity> groups = groupRepository.findByMemberStudentId(studentId);
        // Ensure all members in these groups have updated points calculated in memory
        groups.forEach(group -> {
            group.getMembers().forEach(member -> {
                if (member.getTotalPoints() == null || member.getTotalPoints() == 0) {
                    member.updateTotalPoints();
                }
            });
            group.calculateTotalPoints();
        });
        return groups;
    }    @Transactional(readOnly = true)
    public List<GroupEntity> getAllGroups() {
        return groupRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<GroupEntity> getGroupsReadyForAllocation() {
        return groupRepository.findGroupsReadyForAllocation();
    }
    
    @Transactional(readOnly = true)
    public Optional<GroupEntity> getGroupById(Long groupId) {
        return groupRepository.findById(groupId);
    }
    
    @Transactional(readOnly = true)
    public List<GroupEntity> getAvailableGroups() {
        // Return groups that are not full (have less than 4 members)
        List<GroupEntity> availableGroups = groupRepository.findAll().stream()
            .filter(group -> !group.isFull())
            .toList();
        
        // Ensure all members in these groups have updated points calculated in memory
        availableGroups.forEach(group -> {
            group.getMembers().forEach(member -> {
                if (member.getTotalPoints() == null || member.getTotalPoints() == 0) {
                    member.updateTotalPoints();
                }
            });
            group.calculateTotalPoints();
        });
        
        return availableGroups;
    }

    @Transactional(readOnly = true)
    public List<GroupEntity> getFullGroups() {
        // Return groups that have exactly 4 members
        List<GroupEntity> fullGroups = groupRepository.findAll().stream()
            .filter(GroupEntity::isFull)
            .toList();
        
        // Ensure all members in these groups have updated points calculated in memory
        fullGroups.forEach(group -> {
            group.getMembers().forEach(member -> {
                if (member.getTotalPoints() == null || member.getTotalPoints() == 0) {
                    member.updateTotalPoints();
                }
            });
            group.calculateTotalPoints();
        });
        
        return fullGroups;
    }    @Transactional(readOnly = true)
    public boolean isStudentInAnyGroup(String studentId) {
        List<GroupEntity> createdGroups = getGroupsByCreator(studentId);
        List<GroupEntity> memberGroups = getGroupsByMember(studentId);
        return !createdGroups.isEmpty() || !memberGroups.isEmpty();
    }
    
    private boolean isValidRoomNumber(Integer roomNumber) {
        if (roomNumber == null) return false;
        
        int room = roomNumber;
        int floor = room / 100;
        int roomNum = room % 100;
        
        // Valid room numbers: 101-127, 201-227, 301-327, 401-427
        return (floor >= 1 && floor <= 4) && (roomNum >= 1 && roomNum <= 27);
    }
}
