package com.nhnacademy.springbootnhnmart.exception;

public class InquiryNotFoundException extends RuntimeException {
    public InquiryNotFoundException(Long inquiryId) {
        super("해당 ID의 문의글을 찾을 수 없습니다. ID: "+ inquiryId);
    }
}
