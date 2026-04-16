package com.nhnacademy.springbootnhnmart.repository;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.InquiryFile;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface InquiryRepository {
    // 문의 글 저장
    long saveInquiryOnly(InquiryRegisterRequest inquiry, String userId);
    List<InquiryFile> saveFilesInquiry(long inquiryId, List<MultipartFile> files);

    // 문의 아이디로 해당 문의 찾기
    Inquiry findById(Long id);

    // 유저 아이디로 해당 유저의 문의 목록
    List<Inquiry> findByUserId(String userId);

    // <답변 안됨>과 같은 문의 상태로 찾고 가장 최근에 문의한 글이 상단에 위치
    List<Inquiry> findByStatusOrderByCreatedAtDesc(InquiryStatus status);

    // <카테고리> 로 찾기 가장 최근에 문의한 글이 상단에 위치
    List<Inquiry> findByCategoryOrderByCreatedAtDesc(Category category);
}
