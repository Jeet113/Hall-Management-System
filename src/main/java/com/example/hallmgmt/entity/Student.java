package com.example.hallmgmt.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student implements UserDetails {
    
    @Id
    @Column(name = "student_id", length = 7)
    private String studentId;
    
    // New name fields
    @Column(name = "first_name", nullable = false, length = 100)
    @Pattern(regexp = "^[a-zA-Z\\s'-]{1,100}$", message = "First name must contain only letters, spaces, hyphens, and apostrophes")
    private String firstName;
    
    @Column(name = "middle_name", length = 100)
    @Pattern(regexp = "^[a-zA-Z\\s'-]{0,100}$", message = "Middle name must contain only letters, spaces, hyphens, and apostrophes")
    private String middleName;
    
    @Column(name = "last_name", nullable = false, length = 100)
    @Pattern(regexp = "^[a-zA-Z\\s'-]{1,100}$", message = "Last name must contain only letters, spaces, hyphens, and apostrophes")
    private String lastName;
    
    // Deprecated: Keep for backward compatibility during migration
    @Deprecated
    @Column(nullable = true) // Made nullable for migration safety
    private String name;
    
    @Column(nullable = false)
    private String address;
    
    @Column(name = "room_number")
    private String roomNumber;
    
    @Email
    @Column(name = "university_email", unique = true, nullable = false)
    private String universityEmail;
    
    @Pattern(regexp = "\\d{11}", message = "Phone must be exactly 11 digits")
    @Column(nullable = false)
    private String phone;
    
    @Column(nullable = false)
    private String password;
    
    @Column(name = "points_base")
    private Integer pointsBase;
    
    @Column(name = "dining_fee_points")
    private Integer diningFeePoints = 0;
    
    @Column(name = "total_points")
    private Integer totalPoints = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Payment> payments;
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Complaint> complaints;
    
    @OneToMany(mappedBy = "creator", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<GroupEntity> createdGroups;
    
    @ManyToMany(mappedBy = "members", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<GroupEntity> groups;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (pointsBase == null) {
            pointsBase = calculateBasePoints();
        }
    }
    
    private Integer calculateBasePoints() {
        if (studentId != null && studentId.length() >= 2) {
            String prefix = studentId.substring(0, 2);
            switch (prefix) {
                case "20": return 4;
                case "21": return 3;
                case "22": return 2;
                case "23": return 1;
                default: return 0;
            }
        }
        return 0;
    }
    
    public void updateTotalPoints() {
        int basePoints = (pointsBase != null) ? pointsBase : 0;
        int diningPoints = (diningFeePoints != null) ? diningFeePoints : 0;
        this.totalPoints = basePoints + diningPoints;
    }
    
    // Name utility methods
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        fullName.append(firstName != null ? firstName : "");
        
        if (middleName != null && !middleName.trim().isEmpty()) {
            fullName.append(" ").append(middleName);
        }
        
        if (lastName != null && !lastName.trim().isEmpty()) {
            fullName.append(" ").append(lastName);
        }
        
        return fullName.toString().trim();
    }
    
    public String getDisplayName() {
        return getFullName();
    }
    
    public String getFormalName() {
        // Returns "Last, First Middle" format
        StringBuilder formalName = new StringBuilder();
        
        if (lastName != null && !lastName.trim().isEmpty()) {
            formalName.append(lastName);
        }
        
        if (firstName != null && !firstName.trim().isEmpty()) {
            if (formalName.length() > 0) {
                formalName.append(", ");
            }
            formalName.append(firstName);
            
            if (middleName != null && !middleName.trim().isEmpty()) {
                formalName.append(" ").append(middleName);
            }
        }
        
        return formalName.toString();
    }
    
    // Backward compatibility method
    @Deprecated
    public String getName() {
        // For backward compatibility, return full name if old name field is null
        return (name != null && !name.trim().isEmpty()) ? name : getFullName();
    }
    
    @Deprecated
    public void setName(String name) {
        this.name = name;
        // Optionally split the name automatically for backward compatibility
        if (name != null && !name.trim().isEmpty() && 
            (firstName == null || firstName.trim().isEmpty())) {
            splitAndSetNameFields(name);
        }
    }
    
    private void splitAndSetNameFields(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return;
        }
        
        String[] parts = fullName.trim().split("\\s+");
        
        switch (parts.length) {
            case 1:
                this.firstName = parts[0];
                this.middleName = null;
                this.lastName = ""; // Set empty to avoid null constraint issues
                break;
            case 2:
                this.firstName = parts[0];
                this.middleName = null;
                this.lastName = parts[1];
                break;
            case 3:
                this.firstName = parts[0];
                this.middleName = parts[1];
                this.lastName = parts[2];
                break;
            default:
                // 4+ parts: first, combine middle parts, last
                this.firstName = parts[0];
                StringBuilder middle = new StringBuilder();
                for (int i = 1; i < parts.length - 1; i++) {
                    if (middle.length() > 0) middle.append(" ");
                    middle.append(parts[i]);
                }
                this.middleName = middle.length() > 0 ? middle.toString() : null;
                this.lastName = parts[parts.length - 1];
                break;
        }
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT"));
    }
    
    @Override
    public String getUsername() {
        return universityEmail;  // Use email as username for authentication
    }

    @Override
    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return universityEmail;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return true;
    }
}
