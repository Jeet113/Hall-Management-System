package com.example.hallmgmt.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class StudentSignupRequest {
    @NotBlank(message = "Student ID is required")
    @Size(min = 7, max = 7, message = "Student ID must be exactly 7 characters")
    @Pattern(regexp = "^[0-9]{7}$", message = "Student ID must contain only digits")
    private String studentId;
    
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s'-]{1,100}$", message = "First name must contain only letters, spaces, hyphens, and apostrophes")
    private String firstName;
    
    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s'-]*$", message = "Middle name must contain only letters, spaces, hyphens, and apostrophes")
    private String middleName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s'-]{1,100}$", message = "Last name must contain only letters, spaces, hyphens, and apostrophes")
    private String lastName;
    
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;
    
    @Size(max = 10, message = "Room number must not exceed 10 characters")
    private String roomNumber;
    
    @NotBlank(message = "University email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String universityEmail;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "\\d{11}", message = "Phone must be exactly 11 digits")
    private String phone;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 255, message = "Password must be between 8 and 255 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", 
             message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character")
    private String password;
    
    // Backward compatibility - deprecated
    @Deprecated
    private String name;
    
    // Helper methods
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
    
    // Validation helper
    public boolean hasValidNames() {
        return firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty();
    }
}
