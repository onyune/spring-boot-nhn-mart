package com.nhnacademy.springbootnhnmart.service;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import java.util.List;

public interface InquiryService {
    void registerInquiry(InquiryRegisterRequest inquiryRegisterRequest, String userId);
    Inquiry getInquiry(Long inquiryId);
    List<Inquiry> getInquiryByUserId(String userId);
    List<Inquiry> getInquiryByStatus(InquiryStatus status);
    List<Inquiry> getInquiryByCategory(Category category, String userId);
}
