package com.example.hallmgmt.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentVerificationDTO {
    private Long paymentId;
    private String studentId;
    private String paymentType;
    private BigDecimal amount;
    private String monthOrInterval;
    private boolean verified;
    private String studentName;
    private String studentEmail;
    private LocalDateTime verificationDate;
}