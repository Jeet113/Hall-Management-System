package com.example.hallmgmt.dto;

import com.example.hallmgmt.entity.GroupEntity;
import com.example.hallmgmt.entity.Student;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class GroupDTO {
    private Long groupId;
    private StudentDTO creator;
    private List<StudentDTO> members;
    private List<Integer> preferences;
    private Integer totalPoints;
    private LocalDateTime createdAt;
    private LocalDateTime preferencesSubmittedAt;

    @Data
    public static class StudentDTO {
        private String studentId;
        private String name;
        private String universityEmail;
        private Integer totalPoints;
    }

    public static GroupDTO fromEntity(GroupEntity group) {
        GroupDTO dto = new GroupDTO();
        dto.setGroupId(group.getGroupId());
        dto.setCreator(convertToStudentDTO(group.getCreator()));
        dto.setMembers(group.getMembers().stream()
                .map(GroupDTO::convertToStudentDTO)
                .collect(Collectors.toList()));
        dto.setPreferences(group.getPreferences());
        dto.setTotalPoints(group.getTotalPoints());
        dto.setCreatedAt(group.getCreatedAt());
        dto.setPreferencesSubmittedAt(group.getPreferencesSubmittedAt());
        return dto;
    }

    private static StudentDTO convertToStudentDTO(Student student) {
        StudentDTO dto = new StudentDTO();
        dto.setStudentId(student.getStudentId());
        dto.setName(student.getName());
        dto.setUniversityEmail(student.getUniversityEmail());
        dto.setTotalPoints(student.getTotalPoints());
        return dto;
    }
}