package com.nhnacademy.springbootnhnmart.service.impl;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;
import com.nhnacademy.springbootnhnmart.exception.InquiryAnswerNotFoundException;
import com.nhnacademy.springbootnhnmart.repository.InquiryAnswerRepository;
import com.nhnacademy.springbootnhnmart.repository.InquiryRepository;
import com.nhnacademy.springbootnhnmart.service.InquiryAnswerService;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor

public class InquiryAnswerServiceImpl implements InquiryAnswerService {
    private final InquiryRepository inquiryRepository;
    private final InquiryAnswerRepository inquiryAnswerRepository;

    @Transactional
    @Override
    public void registerInquiryAnswer(Long inquiryId, String managerId, InquiryAnswerRegisterRequest registerRequest) {
        validation(inquiryId, "inquiryId");
        validation(managerId, "managerId");

        Inquiry inquiry = inquiryRepository.findById(inquiryId);
        if (inquiry == null) {
            throw new IllegalArgumentException("해당 문의글을 찾을 수 없습니다.");
        }
        if (inquiry.getStatus() == InquiryStatus.ANSWERED) {
            throw new IllegalStateException("이미 답변이 완료된 문의글입니다.");
        }

        inquiryAnswerRepository.saveAnswer(inquiryId,managerId,registerRequest);
        inquiryRepository.updateStatus(inquiryId);
    }

    @Transactional(readOnly = true)
    @Override
    public InquiryAnswer getAnswer(Long inquiryId) {
        validation(inquiryId, "inquiryId");
        InquiryAnswer inquiryAnswer = inquiryAnswerRepository.findById(inquiryId);
        if(Objects.isNull(inquiryAnswer)){
            throw new InquiryAnswerNotFoundException(inquiryId);
        }
        return inquiryAnswer;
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
