package com.example.hallmgmt.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "student_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_id")
    private Long groupId;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "creator_id", nullable = false)
    private Student creator;
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "student_group_members",
        joinColumns = @JoinColumn(name = "group_id"),
        inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    @Size(max = 4, message = "Group cannot have more than 4 members")
    private List<Student> members = new ArrayList<>();
    
    @ElementCollection
    @CollectionTable(name = "student_group_preferences", joinColumns = @JoinColumn(name = "group_id"))
    @Column(name = "room_number")
    @Size(max = 4, message = "Cannot have more than 4 room preferences")
    private List<Integer> preferences = new ArrayList<>();
    
    @Column(name = "total_points")
    private Integer totalPoints = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "preferences_submitted_at")
    private LocalDateTime preferencesSubmittedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public void addMember(Student student) {
        if (members.size() < 4) {
            members.add(student);
        }
    }
    
    public void removeMember(Student student) {
        members.remove(student);
    }
    
    public boolean isFull() {
        return members.size() >= 4;
    }
    
    public void calculateTotalPoints() {
        totalPoints = members.stream()
            .mapToInt(student -> student.getTotalPoints() != null ? student.getTotalPoints() : 0)
            .sum();
    }
    
    public boolean isValidRoomNumber(Integer roomNumber) {
        if (roomNumber == null) return false;
        
        int room = roomNumber;
        int floor = room / 100;
        int roomNum = room % 100;
        
        // Valid room numbers: 101-127, 201-227, 301-327, 401-427
        return (floor >= 1 && floor <= 4) && (roomNum >= 1 && roomNum <= 27);
    }
    
    public boolean areValidPreferences(List<Integer> roomPreferences) {
        if (roomPreferences == null || roomPreferences.size() != 4) {
            return false;
        }
        
        for (Integer room : roomPreferences) {
            if (!isValidRoomNumber(room)) {
                return false;
            }
        }
        
        // Check for duplicates
        return roomPreferences.stream().distinct().count() == 4;
    }
    
    public boolean canSubmitPreferences() {
        return isFull() && (preferencesSubmittedAt == null);
    }
}
