package com.nhnacademy.springbootnhnmart.dto;

import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public record InquiryRegisterRequest(
        @NotBlank(message = "제목은 필수 입력 항목입니다.")
        @Size(min = 2, max = 200, message = "제목은 2~200자까지 가능합니다.")
        String title,

        @NotBlank(message="본문은 필수 입력 항목입니다.")
        @Size(max = 40000, message = "본문은 최대 40,000자까지 가능합니다.")
        String content,
        @NotNull(message = "문의 분류를 선택해주세요.")
        Category category,
        List<MultipartFile> files
){
}
