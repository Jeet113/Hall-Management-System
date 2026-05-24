package com.example.hallmgmt.dto;

import com.example.hallmgmt.entity.Student;
import lombok.Data;

@Data
public class StudentDTO {
    private String studentId;
    private String name;
    private String universityEmail;
    private String roomNumber;
    private Integer pointsBase;

    public static StudentDTO fromEntity(Student student) {
        StudentDTO dto = new StudentDTO();
        dto.setStudentId(student.getStudentId());
        dto.setName(student.getName());
        dto.setUniversityEmail(student.getUniversityEmail());
        dto.setRoomNumber(student.getRoomNumber());
        dto.setPointsBase(student.getPointsBase());
        return dto;
    }
}