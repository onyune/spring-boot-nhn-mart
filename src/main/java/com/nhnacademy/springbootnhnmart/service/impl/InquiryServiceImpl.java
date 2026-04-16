package com.nhnacademy.springbootnhnmart.service.impl;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import com.nhnacademy.springbootnhnmart.exception.InquiryNotFoundException;
import com.nhnacademy.springbootnhnmart.repository.InquiryRepository;
import com.nhnacademy.springbootnhnmart.service.InquiryService;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryServiceImpl implements InquiryService {
    private final InquiryRepository inquiryRepository;

    @Transactional
    @Override
    public void registerInquiry(InquiryRegisterRequest inquiryRegisterRequest, String userId) {
        validation(userId, "userId");
        long inquiryId = inquiryRepository.saveInquiryOnly(inquiryRegisterRequest, userId);
        if (inquiryRegisterRequest.files() != null && !inquiryRegisterRequest.files().isEmpty()) {
            inquiryRepository.saveFilesInquiry(inquiryId, inquiryRegisterRequest.files());
        }
    }

    @Override
    public Inquiry getInquiry(Long inquiryId) {
        validation(inquiryId, "inquiryId");
        Inquiry inquiry = inquiryRepository.findById(inquiryId);
        if(Objects.isNull(inquiry)){
            throw new InquiryNotFoundException(inquiryId);
        }
        return inquiry;
    }

    @Override
    public List<Inquiry> getInquiryByUserId(String userId) {
        validation(userId, "userId");

        return inquiryRepository.findByUserId(userId);
    }

    @Override
    public List<Inquiry> getInquiryByStatus(InquiryStatus status) {
        validation(status, "status");

        return inquiryRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    public List<Inquiry> getInquiryByCategory(Category category, String userId) {
        validation(category, "category");
        return inquiryRepository.findByCategoryOrderByCreatedAtDesc(category, userId);
    }

    private void validation(Object object, String validateName){
        if (object == null) {
            throw new IllegalArgumentException(validateName + "이/가 null 입니다.");
        }

        if (object instanceof String str && !StringUtils.hasText(str)) {
            throw new IllegalArgumentException(validateName + "이/가 비어있습니다.");
        }
    }
}
