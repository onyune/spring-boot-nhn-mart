package com.nhnacademy.springbootnhnmart.domain;

import java.util.List;
import lombok.Getter;

@Getter
public class InquiryFile {
    private Long id;
    private String originalFileName;
    private String base64Data;

    public InquiryFile(Long id, String originalFileName, String base64Data) {
        validateImageExtension(originalFileName);
        this.id = id;
        this.originalFileName = originalFileName;
        this.base64Data = base64Data;
    }
    private void validateImageExtension(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        if (!List.of("gif", "jpg", "jpeg", "png").contains(extension)) {
            throw new IllegalArgumentException("이미지 파일(gif, jpg, jpeg, png)만 업로드 가능합니다.");
        }
    }
}
