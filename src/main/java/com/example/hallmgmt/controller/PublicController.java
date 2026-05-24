package com.example.hallmgmt.controller;

import com.example.hallmgmt.entity.Notice;
import com.example.hallmgmt.service.NoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {
    
    private final NoticeService noticeService;
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        log.info("🏥 Public health endpoint accessed successfully");
        return ResponseEntity.ok("Public endpoint is working! Time: " + java.time.LocalDateTime.now());
    }
    
    @GetMapping("/notices")
    public ResponseEntity<?> getAllNotices(@RequestParam(required = false) String search) {
        try {
            log.info("🔔 Public notices endpoint called with search: {}", search);
            log.info("🔍 Request received from: {}", 
                org.springframework.web.context.request.RequestContextHolder.currentRequestAttributes());
            
            List<Notice> notices;
            if (search != null && !search.trim().isEmpty()) {
                log.info("🔍 Searching notices with term: {}", search);
                notices = noticeService.searchNotices(search);
            } else {
                log.info("📋 Fetching all notices");
                notices = noticeService.getAllNotices();
            }
            
            log.info("✅ Successfully returning {} notices", notices.size());
            return ResponseEntity.ok(notices);
            
        } catch (Exception e) {
            log.error("❌ Error fetching public notices: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Error fetching notices: " + e.getMessage());
        }
    }
}