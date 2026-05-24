package com.example.hallmgmt.service;

import com.example.hallmgmt.entity.Admin;
import com.example.hallmgmt.entity.Notice;
import com.example.hallmgmt.repository.NoticeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeService {
    
    private final NoticeRepository noticeRepository;
    
    /**
     * Create a new notice
     */
    @Transactional
    public Notice createNotice(String title, String description, Admin postedBy) {
        log.info("Creating new notice with title: {}", title);
        
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Notice title cannot be empty");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Notice description cannot be empty");
        }
        if (postedBy == null) {
            throw new IllegalArgumentException("Admin is required to post notice");
        }
        
        Notice notice = new Notice();
        notice.setTitle(title.trim());
        notice.setDescription(description.trim());
        notice.setPostedBy(postedBy);
        notice.setPostedAt(LocalDateTime.now());
        
        Notice savedNotice = noticeRepository.save(notice);
        log.info("Successfully created notice with ID: {}", savedNotice.getNoticeId());
        
        return savedNotice;
    }
    
    /**
     * Get all notices ordered by posting date (newest first)
     */
    @Transactional(readOnly = true)
    public List<Notice> getAllNotices() {
        log.debug("Fetching all notices");
        List<Notice> notices = noticeRepository.findAllOrderByPostedAtDesc();
        log.debug("Found {} notices", notices.size());
        return notices;
    }
    
    /**
     * Search notices by keyword
     */
    @Transactional(readOnly = true)
    public List<Notice> searchNotices(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            log.debug("Empty search keyword, returning all notices");
            return getAllNotices();
        }
        
        String searchTerm = keyword.trim();
        log.debug("Searching notices with keyword: {}", searchTerm);
        
        List<Notice> notices = noticeRepository.findByKeywordIgnoreCase(searchTerm);
        log.debug("Found {} notices matching keyword: {}", notices.size(), searchTerm);
        
        return notices;
    }
    
    /**
     * Get notice by ID with admin details
     */
    @Transactional(readOnly = true)
    public Optional<Notice> getNoticeById(Long noticeId) {
        log.debug("Fetching notice with ID: {}", noticeId);
        
        if (noticeId == null) {
            log.warn("Notice ID is null");
            return Optional.empty();
        }
        
        Optional<Notice> notice = noticeRepository.findByIdWithAdmin(noticeId);
        log.debug("Notice found: {}", notice.isPresent());
        
        return notice;
    }
    
    /**
     * Update existing notice
     */
    @Transactional
    public Notice updateNotice(Long noticeId, String title, String description) {
        log.info("Updating notice with ID: {}", noticeId);
        
        if (noticeId == null) {
            throw new IllegalArgumentException("Notice ID cannot be null");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Notice title cannot be empty");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Notice description cannot be empty");
        }
        
        Notice notice = noticeRepository.findById(noticeId)
            .orElseThrow(() -> new RuntimeException("Notice not found with ID: " + noticeId));
        
        notice.setTitle(title.trim());
        notice.setDescription(description.trim());
        
        Notice updatedNotice = noticeRepository.save(notice);
        log.info("Successfully updated notice with ID: {}", noticeId);
        
        return updatedNotice;
    }
    
    /**
     * Delete notice by ID
     */
    @Transactional
    public void deleteNotice(Long noticeId) {
        log.info("Deleting notice with ID: {}", noticeId);
        
        if (noticeId == null) {
            throw new IllegalArgumentException("Notice ID cannot be null");
        }
        
        if (!noticeRepository.existsById(noticeId)) {
            throw new RuntimeException("Notice not found with ID: " + noticeId);
        }
        
        noticeRepository.deleteById(noticeId);
        log.info("Successfully deleted notice with ID: {}", noticeId);
    }
    
    /**
     * Get total notice count
     */
    @Transactional(readOnly = true)
    public Long getTotalNoticeCount() {
        Long count = noticeRepository.countTotalNotices();
        log.debug("Total notice count: {}", count);
        return count;
    }
    
    /**
     * Get latest notices (for dashboard)
     */
    @Transactional(readOnly = true)
    public List<Notice> getLatestNotices(int limit) {
        log.debug("Fetching latest {} notices", limit);
        List<Notice> allNotices = noticeRepository.findTopNotices();
        
        // Limit the results manually since we're using JOIN FETCH
        return allNotices.stream()
                .limit(limit)
                .toList();
    }
}
