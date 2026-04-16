package com.nhnacademy.springbootnhnmart.domain;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
public class InquiryAnswer {
    private Long id;
    private String managerId;
    private String answerContent;
    private LocalDateTime createdAt;
    private Long inquiryId;

    @Builder
    public InquiryAnswer(String managerId, String answerContent, LocalDateTime createdAt, Long inquiryId) {
        this.managerId = managerId;
        this.answerContent = answerContent;
        this.createdAt = createdAt;
        this.inquiryId = inquiryId;
    }
}
