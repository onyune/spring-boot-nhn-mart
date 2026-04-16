package com.nhnacademy.springbootnhnmart.repository;

import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;

public interface InquiryAnswerRepository {
    long saveAnswer(long inquiryId, String managerId , InquiryAnswerRegisterRequest registerRequest);
    InquiryAnswer findById(long inquiryId);
}
