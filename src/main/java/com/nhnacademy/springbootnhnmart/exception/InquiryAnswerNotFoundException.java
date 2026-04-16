package com.nhnacademy.springbootnhnmart.exception;

public class InquiryAnswerNotFoundException extends RuntimeException {
    public InquiryAnswerNotFoundException(Long inquiryId) {
        super("해당 문의글에 대한 답변을 찾을 수 없습니다 ID: "+ inquiryId);
    }
}
