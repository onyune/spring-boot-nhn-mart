package com.nhnacademy.springbootnhnmart.service;

import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;

public interface InquiryAnswerService {
    void registerInquiryAnswer(Long inquiryId, String managerId , InquiryAnswerRegisterRequest registerRequest);
    InquiryAnswer getAnswer(Long inquiryId);
}
