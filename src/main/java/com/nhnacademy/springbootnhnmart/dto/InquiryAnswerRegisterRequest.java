package com.nhnacademy.springbootnhnmart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InquiryAnswerRegisterRequest(
        @NotBlank(message="본문은 필수 입력 항목입니다.")
        @Size(max = 40000, message = "본문은 최대 40,000자까지 가능합니다.")
        String answerContent
) {
}
