package com.example.hallmgmt.service;

import com.example.hallmgmt.entity.GroupEntity;
import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.repository.GroupRepository;
import com.example.hallmgmt.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomAllocationService {
    
    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final NoticeService noticeService;
    private final com.example.hallmgmt.repository.AdminRepository adminRepository;
    
    @Transactional
    public Map<String, Object> allocateRooms() {
        log.info("🏠 Starting room allocation process...");
        
        try {
            // Get all groups ready for allocation (already sorted by points desc, submission time asc)
            List<GroupEntity> groups = groupRepository.findGroupsReadyForAllocation();
            if (groups == null) {
                groups = new ArrayList<>();
            }
            
            Set<String> availableRooms = new HashSet<>(generateAvailableRooms());
            if (availableRooms == null) {
                availableRooms = new HashSet<>();
            }
            
            // Track allocation results
            Map<Long, String> groupAllocations = new HashMap<>();
            Map<String, List<GroupEntity>> roomConflicts = new HashMap<>();
            List<String> allocationLog = new ArrayList<>();
            
            log.info("📊 Found {} groups ready for allocation", groups.size());
            log.info("🏠 Available rooms: {}", availableRooms.size());
            
            allocationLog.add(String.format("🏠 Started allocation process at %s", java.time.LocalDateTime.now()));
            allocationLog.add(String.format("📊 Found %d groups ready for allocation", groups.size()));
            allocationLog.add(String.format("🏠 Available rooms: %d", availableRooms.size()));
            
            if (groups.isEmpty()) {
                allocationLog.add("⚠️ No groups found ready for allocation!");
                log.warn("⚠️ No groups ready for allocation");
                
                Map<String, Object> result = new HashMap<>();
                result.put("totalGroups", 0);
                result.put("successfulAllocations", 0);
                result.put("allocationLog", allocationLog);
                result.put("conflicts", roomConflicts);
                result.put("message", "No groups ready for allocation");
                return result;
            }
            
            if (availableRooms.isEmpty()) {
                allocationLog.add("❌ No available rooms for allocation!");
                log.error("❌ No available rooms for allocation");
                
                Map<String, Object> result = new HashMap<>();
                result.put("totalGroups", groups.size());
                result.put("successfulAllocations", 0);
                result.put("allocationLog", allocationLog);
                result.put("conflicts", roomConflicts);
                result.put("error", "No available rooms");
                return result;
            }
            
            // Phase 1: Handle creator's current room preferences with conflict resolution
            handleCreatorCurrentRoomPreferences(groups, availableRooms, groupAllocations, roomConflicts, allocationLog);
            
            // Phase 2: Allocate remaining groups by priority (already sorted)
            allocateRemainingGroups(groups, availableRooms, groupAllocations, allocationLog);
            
            // Phase 3: Update database with allocations
            int successfulAllocations = updateStudentRoomsFromAllocations(groupAllocations);
            
            // Phase 4: Post allocation notice
            postAllocationNotice(successfulAllocations, groups.size());
            
            // Return allocation summary
            Map<String, Object> result = new HashMap<>();
            result.put("totalGroups", groups.size());
            result.put("successfulAllocations", successfulAllocations);
            result.put("allocationLog", allocationLog);
            result.put("conflicts", roomConflicts);
            
            log.info("✅ Room allocation completed: {}/{} groups allocated", successfulAllocations, groups.size());
            return result;
            
        } catch (Exception e) {
            log.error("❌ Room allocation failed with exception: {}", e.getMessage(), e);
            
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("totalGroups", 0);
            errorResult.put("successfulAllocations", 0);
            errorResult.put("allocationLog", List.of("❌ Allocation failed: " + e.getMessage()));
            errorResult.put("conflicts", new HashMap<>());
            errorResult.put("error", e.getMessage());
            errorResult.put("exception", e.getClass().getSimpleName());
            
            return errorResult; // Return error result instead of throwing exception
        }
    }
    
    /**
     * Phase 1: Handle creator's current room preferences with conflict resolution
     */
    private void handleCreatorCurrentRoomPreferences(
            List<GroupEntity> groups, 
            Set<String> availableRooms,
            Map<Long, String> groupAllocations,
            Map<String, List<GroupEntity>> roomConflicts,
            List<String> allocationLog) {
        
        log.info("🎯 Phase 1: Handling creator current room preferences...");
        
        // Find groups where creator's current room is in preferences
        for (GroupEntity group : groups) {
            if (groupAllocations.containsKey(group.getGroupId())) {
                continue; // Already allocated
            }
            
            // Validate group data
            if (!isValidGroup(group)) {
                continue;
            }
            
            String creatorCurrentRoom = group.getCreator().getRoomNumber();
            if (creatorCurrentRoom != null && 
                creatorCurrentRoom.matches("\\d+") && // Validate it's a number
                group.getPreferences().contains(Integer.parseInt(creatorCurrentRoom)) &&
                availableRooms.contains(creatorCurrentRoom)) {
                
                // Check for conflicts (multiple groups wanting the same room)
                roomConflicts.computeIfAbsent(creatorCurrentRoom, k -> new ArrayList<>()).add(group);
            }
        }
        
        // Resolve conflicts based on points (higher points win)
        for (Map.Entry<String, List<GroupEntity>> conflict : roomConflicts.entrySet()) {
            String room = conflict.getKey();
            List<GroupEntity> conflictingGroups = conflict.getValue();
            
            if (conflictingGroups.size() == 1) {
                // No conflict, allocate directly
                GroupEntity group = conflictingGroups.get(0);
                groupAllocations.put(group.getGroupId(), room);
                availableRooms.remove(room);
                allocationLog.add(String.format("✅ Group %d (Creator: %s) allocated to current room %s (%d points)", 
                    group.getGroupId(), group.getCreator().getName(), room, group.getTotalPoints()));
                log.info("✅ Direct allocation - Group {} to room {} (creator's current)", group.getGroupId(), room);
            } else {
                // Conflict resolution by points
                GroupEntity winner = conflictingGroups.stream()
                    .max(Comparator.comparing(GroupEntity::getTotalPoints)
                        .thenComparing(g -> g.getPreferencesSubmittedAt()))
                    .orElse(null);
                
                if (winner != null) {
                    groupAllocations.put(winner.getGroupId(), room);
                    availableRooms.remove(room);
                    allocationLog.add(String.format("🏆 CONFLICT RESOLVED - Group %d (Creator: %s) won room %s with %d points", 
                        winner.getGroupId(), winner.getCreator().getName(), room, winner.getTotalPoints()));
                    
                    // Log losing groups
                    for (GroupEntity loser : conflictingGroups) {
                        if (!loser.equals(winner)) {
                            allocationLog.add(String.format("❌ Group %d (Creator: %s) lost room %s (%d points < %d points)", 
                                loser.getGroupId(), loser.getCreator().getName(), room, 
                                loser.getTotalPoints(), winner.getTotalPoints()));
                        }
                    }
                    
                    log.info("🏆 Conflict resolved - Group {} won room {} with {} points over {} other groups", 
                        winner.getGroupId(), room, winner.getTotalPoints(), conflictingGroups.size() - 1);
                }
            }
        }
    }
    
    /**
     * Phase 2: Allocate remaining groups by priority order
     */
    private void allocateRemainingGroups(
            List<GroupEntity> groups,
            Set<String> availableRooms,
            Map<Long, String> groupAllocations,
            List<String> allocationLog) {
        
        log.info("🎯 Phase 2: Allocating remaining groups by priority...");
        
        for (GroupEntity group : groups) {
            if (groupAllocations.containsKey(group.getGroupId())) {
                continue; // Already allocated in Phase 1
            }
            
            // Validate group data
            if (!isValidGroup(group)) {
                continue;
            }
            
            String allocatedRoom = null;
            
            // Try to allocate from preferences in order
            for (Integer preference : group.getPreferences()) {
                String roomStr = preference.toString();
                if (availableRooms.contains(roomStr)) {
                    allocatedRoom = roomStr;
                    break;
                }
            }
            
            // If no preference available, allocate any available room
            if (allocatedRoom == null && !availableRooms.isEmpty()) {
                allocatedRoom = availableRooms.iterator().next();
                allocationLog.add(String.format("⚠️ Group %d (Creator: %s) allocated to non-preference room %s (%d points)", 
                    group.getGroupId(), group.getCreator().getName(), allocatedRoom, group.getTotalPoints()));
            }
            
            if (allocatedRoom != null) {
                groupAllocations.put(group.getGroupId(), allocatedRoom);
                availableRooms.remove(allocatedRoom);
                
                if (group.getPreferences().contains(Integer.parseInt(allocatedRoom))) {
                    int preferenceRank = group.getPreferences().indexOf(Integer.parseInt(allocatedRoom)) + 1;
                    allocationLog.add(String.format("✅ Group %d (Creator: %s) allocated to preference #%d room %s (%d points)", 
                        group.getGroupId(), group.getCreator().getName(), preferenceRank, allocatedRoom, group.getTotalPoints()));
                    log.info("✅ Group {} allocated to preference #{} room {} ({} points)", 
                        group.getGroupId(), preferenceRank, allocatedRoom, group.getTotalPoints());
                }
            } else {
                allocationLog.add(String.format("❌ Group %d (Creator: %s) could not be allocated - no rooms available (%d points)", 
                    group.getGroupId(), group.getCreator().getName(), group.getTotalPoints()));
                log.warn("❌ Group {} could not be allocated - no rooms available", group.getGroupId());
            }
        }
    }
    
    /**
     * Phase 3: Update database with room allocations
     */
    private int updateStudentRoomsFromAllocations(Map<Long, String> groupAllocations) {
        log.info("🎯 Phase 3: Updating student room assignments in database...");
        
        int successfulAllocations = 0;
        
        for (Map.Entry<Long, String> allocation : groupAllocations.entrySet()) {
            Long groupId = allocation.getKey();
            String roomNumber = allocation.getValue();
            
            Optional<GroupEntity> groupOpt = groupRepository.findById(groupId);
            if (groupOpt.isPresent()) {
                GroupEntity group = groupOpt.get();
                
                if (group.getMembers() == null || group.getMembers().isEmpty()) {
                    log.warn("⚠️ Group {} has no members, skipping room update", groupId);
                    continue;
                }
                
                for (Student student : group.getMembers()) {
                    if (student != null) {
                        student.setRoomNumber(roomNumber);
                        studentRepository.save(student);
                        log.debug("📝 Updated student {} room to {}", student.getStudentId(), roomNumber);
                    } else {
                        log.warn("⚠️ Null student found in group {}", groupId);
                    }
                }
                successfulAllocations++;
                log.info("✅ Updated {} students in group {} to room {}", 
                    group.getMembers().size(), groupId, roomNumber);
            } else {
                log.warn("⚠️ Group {} not found when updating room assignments", groupId);
            }
        }
        
        return successfulAllocations;
    }
    
    /**
     * Phase 4: Post allocation notice in separate transaction
     */
    private void postAllocationNotice(int successfulAllocations, int totalGroups) {
        try {
            // 📢 Post allocation notice in separate transaction
            postAllocationNoticeAsync(totalGroups, successfulAllocations);
            log.info("📢 Posted allocation notice: {}/{} groups allocated", successfulAllocations, totalGroups);
        } catch (Exception e) {
            log.error("❌ Failed to post allocation notice: {}", e.getMessage());
        }
    }
    
    /**
     * Generate list of available rooms (not currently occupied)
     */
    private List<String> generateAvailableRooms() {
        List<String> rooms = new ArrayList<>();
        
        // Generate room numbers: 101-127, 201-227, 301-327, 401-427
        for (int floor = 1; floor <= 4; floor++) {
            for (int room = 1; room <= 27; room++) {
                rooms.add(String.valueOf(floor * 100 + room));
            }
        }
        
        // Remove occupied rooms
        Set<String> occupiedRooms = studentRepository.findAll().stream()
            .map(Student::getRoomNumber)
            .filter(room -> room != null)
            .collect(Collectors.toSet());
        
        rooms.removeAll(occupiedRooms);
        
        log.info("🏠 Generated {} available rooms out of {} total rooms", rooms.size(), 4 * 27);
        return rooms;
    }
    
    /**
     * Clear all room assignments (for testing/reset purposes)
     */
    @Transactional
    public Map<String, Object> clearAllRoomAssignments() {
        log.info("🧹 Clearing all room assignments...");
        
        try {
            List<Student> students = studentRepository.findAll();
            int clearedCount = 0;
            
            for (Student student : students) {
                if (student.getRoomNumber() != null) {
                    student.setRoomNumber(null);
                    studentRepository.save(student);
                    clearedCount++;
                }
            }
            
            // Post notice about clearing (in separate transaction)
            postClearNoticeAsync(clearedCount);
            
            log.info("✅ Cleared room assignments for {} students", clearedCount);
            
            Map<String, Object> result = new HashMap<>();
            result.put("clearedCount", clearedCount);
            result.put("totalStudents", students.size());
            result.put("message", String.format("Successfully cleared room assignments for %d students", clearedCount));
            
            return result;
            
        } catch (Exception e) {
            log.error("❌ Clear room assignments failed with exception: {}", e.getMessage(), e);
            
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("clearedCount", 0);
            errorResult.put("totalStudents", 0);
            errorResult.put("error", e.getMessage());
            errorResult.put("message", "Failed to clear room assignments: " + e.getMessage());
            
            return errorResult;
        }
    }
    
    /**
     * Post allocation notice in separate transaction to avoid rollback issues
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void postAllocationNoticeAsync(int totalGroups, int successfulAllocations) {
        try {
            String noticeTitle = "Room Allocation Completed";
            String noticeDescription = String.format(
                "🏠 Room allocation has been completed successfully!\n\n" +
                "📊 Results:\n" +
                "• Total Groups: %d\n" +
                "• Successfully Allocated: %d\n" +
                "• Success Rate: %.1f%%\n\n" +
                "📝 Please check your student dashboard for your assigned room.",
                totalGroups, 
                successfulAllocations,
                totalGroups > 0 ? (successfulAllocations * 100.0 / totalGroups) : 0.0
            );
            
            com.example.hallmgmt.entity.Admin systemAdmin = adminRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No admin found for system notices"));
            noticeService.createNotice(noticeTitle, noticeDescription, systemAdmin);
            log.info("📢 Posted allocation notice: {}/{} groups allocated", successfulAllocations, totalGroups);
        } catch (Exception e) {
            log.error("❌ Failed to post allocation notice: {}", e.getMessage());
        }
    }

    /**
     * Post clear notice in separate transaction to avoid rollback issues
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void postClearNoticeAsync(int clearedCount) {
        try {
            com.example.hallmgmt.entity.Admin systemAdmin = adminRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No admin found for system notices"));
            noticeService.createNotice(
                "Room Assignments Cleared",
                String.format("All room assignments have been cleared by administration.\n\n" +
                    "📊 %d students were moved out of their rooms.\n\n" +
                    "🏠 New room allocation will be conducted soon.\n" +
                    "📝 Please ensure your group preferences are submitted before the next allocation.", 
                    clearedCount),
                systemAdmin
            );
        } catch (Exception e) {
            log.error("❌ Failed to post clear notice: {}", e.getMessage());
        }
    }
    
    /**
     * Validate group data integrity
     */
    private boolean isValidGroup(GroupEntity group) {
        if (group == null) {
            return false;
        }
        
        if (group.getCreator() == null) {
            log.warn("⚠️ Group {} has null creator", group.getGroupId());
            return false;
        }
        
        if (group.getMembers() == null || group.getMembers().isEmpty()) {
            log.warn("⚠️ Group {} has no members", group.getGroupId());
            return false;
        }
        
        if (group.getPreferences() == null || group.getPreferences().isEmpty()) {
            log.warn("⚠️ Group {} has no preferences", group.getGroupId());
            return false;
        }
        
        if (group.getTotalPoints() == null) {
            log.warn("⚠️ Group {} has null total points", group.getGroupId());
            return false;
        }
        
        return true;
    }
    
    /**
     * Debug method to check allocation status and identify issues
     */
    public Map<String, Object> debugAllocationStatus() {
        Map<String, Object> debug = new HashMap<>();
        
        try {
            // Get all groups
            List<GroupEntity> allGroups = groupRepository.findAll();
            List<GroupEntity> readyGroups = groupRepository.findGroupsReadyForAllocation();
        
        debug.put("totalGroups", allGroups.size());
        debug.put("readyGroups", readyGroups.size());
        
        // Analyze groups
        List<Map<String, Object>> groupDetails = new ArrayList<>();
        for (GroupEntity group : allGroups) {
            Map<String, Object> groupInfo = new HashMap<>();
            groupInfo.put("groupId", group.getGroupId());
            groupInfo.put("creatorName", group.getCreator().getName());
            groupInfo.put("creatorRoom", group.getCreator().getRoomNumber());
            groupInfo.put("memberCount", group.getMembers().size());
            groupInfo.put("totalPoints", group.getTotalPoints());
            groupInfo.put("hasPreferences", group.getPreferencesSubmittedAt() != null);
            groupInfo.put("preferences", group.getPreferences());
            groupInfo.put("createdAt", group.getCreatedAt());
            groupInfo.put("preferencesSubmittedAt", group.getPreferencesSubmittedAt());
            
            // Calculate points manually to verify
            int calculatedPoints = group.getMembers().stream()
                .mapToInt(student -> student.getTotalPoints() != null ? student.getTotalPoints() : 0)
                .sum();
            groupInfo.put("calculatedPoints", calculatedPoints);
            groupInfo.put("pointsMatch", group.getTotalPoints().equals(calculatedPoints));
            
            groupDetails.add(groupInfo);
        }
        
        debug.put("groupDetails", groupDetails);
        
        // Check available rooms
        List<String> availableRooms = generateAvailableRooms();
        debug.put("availableRooms", availableRooms.size());
        debug.put("roomList", availableRooms.subList(0, Math.min(10, availableRooms.size()))); // First 10 rooms
        
            // Check students
            List<Student> allStudents = studentRepository.findAll();
            long studentsWithRooms = allStudents.stream().filter(s -> s.getRoomNumber() != null).count();
            debug.put("totalStudents", allStudents.size());
            debug.put("studentsWithRooms", studentsWithRooms);
            debug.put("studentsWithoutRooms", allStudents.size() - studentsWithRooms);
            
            return debug;
            
        } catch (Exception e) {
            log.error("❌ Debug allocation status failed: {}", e.getMessage(), e);
            
            Map<String, Object> errorDebug = new HashMap<>();
            errorDebug.put("error", e.getMessage());
            errorDebug.put("totalGroups", 0);
            errorDebug.put("readyGroups", 0);
            errorDebug.put("totalStudents", 0);
            errorDebug.put("message", "Debug failed: " + e.getMessage());
            
            return errorDebug;
        }
    }
}
