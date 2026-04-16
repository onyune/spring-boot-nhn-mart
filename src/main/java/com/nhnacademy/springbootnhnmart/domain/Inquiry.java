package com.nhnacademy.springbootnhnmart.domain;

import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
public class Inquiry {
    private Long id;
    private String title;
    private Category category;
    private String content;
    private LocalDateTime createdAt;
    private InquiryStatus status;

    private String author; // 작성자 아이디
    private List<InquiryFile> files = new ArrayList<>();
    private InquiryAnswer answer;

    @Builder
    public Inquiry(Long id, String title, String content, Category category, String author, InquiryStatus status, LocalDateTime createdAt, List<InquiryFile> files) {
        this.title=title;
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.author = author;
        this.status = status;
        this.createdAt = createdAt;
        this.files = new ArrayList<>(files);
    }

    public void setAnswer(InquiryAnswer answer){
        this.answer=answer;
        this.status=InquiryStatus.ANSWERED;
    }
    public void addFile (InquiryFile file){
        this.files.add(file);
    }
}
