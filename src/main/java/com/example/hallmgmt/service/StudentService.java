package com.example.hallmgmt.service;

import com.example.hallmgmt.entity.Student;
import com.example.hallmgmt.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Student createStudent(Student student) {
        if (studentRepository.existsByUniversityEmail(student.getUniversityEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (studentRepository.existsByPhone(student.getPhone())) {
            throw new RuntimeException("Phone number already exists");
        }

        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.updateTotalPoints(); // Ensure points are calculated
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public Optional<Student> findByEmail(String email) {
        return studentRepository.findByUniversityEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<Student> findById(String studentId) {
        return studentRepository.findById(studentId);
    }

    @Transactional
    public Student updateStudent(Student student) {
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Student> getStudentsByRoom(String roomNumber) {
        return studentRepository.findByRoomNumber(roomNumber);
    }

    @Transactional(readOnly = true)
    public List<Student> getStudentsWithoutRoom() {
        return studentRepository.findStudentsWithoutRoom();
    }

    @Transactional
    public void updateStudentRoom(String studentId, String roomNumber) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        student.setRoomNumber(roomNumber);
        studentRepository.save(student);
    }

    @Transactional
    public void clearStudentRoom(String studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        student.setRoomNumber(null);
        studentRepository.save(student);
    }
    
    @Transactional(readOnly = true)
    public List<Student> searchStudents(String search) {
        return studentRepository.searchStudents(search);
    }

    @Transactional
    public void updateAllStudentsPoints() {
        List<Student> students = studentRepository.findAll();
        for (Student student : students) {
            student.updateTotalPoints();
        }
        studentRepository.saveAll(students);
    }
    
    @Transactional
    public Student ensureStudentPointsUpdated(Student student) {
        student.updateTotalPoints();
        return studentRepository.save(student);
    }
}
