package com.example.hallmgmt.repository;

import com.example.hallmgmt.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, Long> {
    
    /**
     * Find all notices ordered by posted date (newest first)
     */
    @Query("SELECT n FROM Notice n LEFT JOIN FETCH n.postedBy ORDER BY n.postedAt DESC")
    List<Notice> findAllOrderByPostedAtDesc();
    
    /**
     * Search notices by keyword in title or description
     */
    @Query("SELECT n FROM Notice n LEFT JOIN FETCH n.postedBy WHERE " +
           "(LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(n.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY n.postedAt DESC")
    List<Notice> findByKeywordIgnoreCase(@Param("keyword") String keyword);
    
    /**
     * Find notice by ID with admin details
     */
    @Query("SELECT n FROM Notice n LEFT JOIN FETCH n.postedBy WHERE n.noticeId = :noticeId")
    Optional<Notice> findByIdWithAdmin(@Param("noticeId") Long noticeId);
    
    /**
     * Get latest N notices
     */
    @Query("SELECT n FROM Notice n LEFT JOIN FETCH n.postedBy ORDER BY n.postedAt DESC")
    List<Notice> findTopNotices();
    
    /**
     * Count total notices
     */
    @Query("SELECT COUNT(n) FROM Notice n")
    Long countTotalNotices();
}
