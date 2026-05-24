package com.example.hallmgmt.repository;

import com.example.hallmgmt.entity.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<GroupEntity, Long> {
    
    @Query("SELECT g FROM GroupEntity g WHERE g.creator.studentId = :studentId")
    List<GroupEntity> findByCreatorStudentId(String studentId);
    
    @Query("SELECT g FROM GroupEntity g JOIN g.members m WHERE m.studentId = :studentId")
    List<GroupEntity> findByMemberStudentId(String studentId);
    
    @Query("SELECT g FROM GroupEntity g WHERE g.preferencesSubmittedAt IS NOT NULL ORDER BY g.totalPoints DESC, g.preferencesSubmittedAt ASC")
    List<GroupEntity> findGroupsReadyForAllocation();
    
    @Query("SELECT g FROM GroupEntity g WHERE g.preferencesSubmittedAt IS NULL")
    List<GroupEntity> findGroupsWithoutPreferences();
    
    @Query("SELECT g FROM GroupEntity g WHERE SIZE(g.members) = 4 AND g.preferencesSubmittedAt IS NULL")
    List<GroupEntity> findFullGroupsWithoutPreferences();
    
    @Query("SELECT g FROM GroupEntity g WHERE SIZE(g.members) < 4")
    List<GroupEntity> findAvailableGroups();
}
