package com.example.hallmgmt.repository;

import com.example.hallmgmt.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, String> {
    
    Optional<Student> findByUniversityEmail(String email);
    
    List<Student> findByRoomNumber(String roomNumber);
    
    @Query("SELECT s FROM Student s WHERE s.roomNumber IS NULL")
    List<Student> findStudentsWithoutRoom();
    
    @Query("SELECT s FROM Student s WHERE s.roomNumber IN :roomNumbers")
    List<Student> findByRoomNumberIn(List<String> roomNumbers);
    
    boolean existsByUniversityEmail(String email);
    
    boolean existsByPhone(String phone);
    
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.studentId) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.universityEmail) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Student> searchStudents(String search);
}
