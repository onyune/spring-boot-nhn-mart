package com.nhnacademy.springbootnhnmart.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import com.nhnacademy.springbootnhnmart.exception.InquiryNotFoundException;
import com.nhnacademy.springbootnhnmart.repository.InquiryRepository;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class InquiryServiceImplTest {

    @Mock
    private InquiryRepository inquiryRepository;

    @InjectMocks
    private InquiryServiceImpl inquiryService;

    @Test
    @DisplayName("문의글 등록 성공 - 첨부파일 없음")
    void registerInquiry_Success_NoFiles() {
        InquiryRegisterRequest request = new InquiryRegisterRequest("제목", "본문", Category.COMPLAINT, null);
        when(inquiryRepository.saveInquiryOnly(any(InquiryRegisterRequest.class), anyString())).thenReturn(1L);

        inquiryService.registerInquiry(request, "tester");

        verify(inquiryRepository).saveInquiryOnly(request, "tester");
        verify(inquiryRepository, never()).saveFilesInquiry(anyLong(), any());
    }

    @Test
    @DisplayName("문의글 등록 성공 - 첨부파일 있음")
    void registerInquiry_Success_WithFiles() {
        MultipartFile file = mock(MultipartFile.class);
        List<MultipartFile> files = List.of(file);
        InquiryRegisterRequest request = new InquiryRegisterRequest("제목", "본문", Category.COMPLAINT, files);
        when(inquiryRepository.saveInquiryOnly(any(InquiryRegisterRequest.class), anyString())).thenReturn(1L);

        inquiryService.registerInquiry(request, "tester");

        verify(inquiryRepository).saveInquiryOnly(request, "tester");
        verify(inquiryRepository).saveFilesInquiry(1L, files);
    }

    @Test
    @DisplayName("문의글 등록 실패 - userId가 null일 때 예외 발생")
    void registerInquiry_Fail_NullUserId() {
        InquiryRegisterRequest request = new InquiryRegisterRequest("제목", "본문", Category.COMPLAINT, null);

        assertThatThrownBy(() -> inquiryService.registerInquiry(request, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("userId");
    }

    @Test
    @DisplayName("문의글 등록 실패 - userId가 빈 문자열일 때 예외 발생")
    void registerInquiry_Fail_EmptyUserId() {
        InquiryRegisterRequest request = new InquiryRegisterRequest("제목", "본문", Category.COMPLAINT, null);

        assertThatThrownBy(() -> inquiryService.registerInquiry(request, "   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("userId");
    }

    @Test
    @DisplayName("단일 문의글 조회 성공")
    void getInquiry_Success() {
        Inquiry mockInquiry = mock(Inquiry.class);
        when(inquiryRepository.findById(1L)).thenReturn(mockInquiry);

        Inquiry result = inquiryService.getInquiry(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(mockInquiry);
        verify(inquiryRepository).findById(1L);
    }

    @Test
    @DisplayName("단일 문의글 조회 실패 - 존재하지 않는 ID")
    void getInquiry_Fail_NotFound() {
        when(inquiryRepository.findById(1L)).thenReturn(null);

        assertThatThrownBy(() -> inquiryService.getInquiry(1L))
                .isInstanceOf(InquiryNotFoundException.class);
    }

    @Test
    @DisplayName("단일 문의글 조회 실패 - inquiryId가 null일 때 예외 발생")
    void getInquiry_Fail_NullId() {
        assertThatThrownBy(() -> inquiryService.getInquiry(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inquiryId");
    }

    @Test
    @DisplayName("사용자 ID로 문의글 목록 조회 성공")
    void getInquiryByUserId_Success() {
        List<Inquiry> inquiries = List.of(mock(Inquiry.class));
        when(inquiryRepository.findByUserId("tester")).thenReturn(inquiries);

        List<Inquiry> result = inquiryService.getInquiryByUserId("tester");

        assertThat(result).hasSize(1);
        verify(inquiryRepository).findByUserId("tester");
    }

    @Test
    @DisplayName("사용자 ID로 문의글 목록 조회 실패 - userId가 null일 때")
    void getInquiryByUserId_Fail_NullUserId() {
        assertThatThrownBy(() -> inquiryService.getInquiryByUserId(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("userId");
    }

    @Test
    @DisplayName("상태로 문의글 목록 조회 성공")
    void getInquiryByStatus_Success() {
        List<Inquiry> inquiries = List.of(mock(Inquiry.class));
        when(inquiryRepository.findByStatusOrderByCreatedAtDesc(InquiryStatus.UNANSWERED)).thenReturn(inquiries);

        List<Inquiry> result = inquiryService.getInquiryByStatus(InquiryStatus.UNANSWERED);

        assertThat(result).hasSize(1);
        verify(inquiryRepository).findByStatusOrderByCreatedAtDesc(InquiryStatus.UNANSWERED);
    }

    @Test
    @DisplayName("상태로 문의글 목록 조회 실패 - status가 null일 때")
    void getInquiryByStatus_Fail_NullStatus() {
        assertThatThrownBy(() -> inquiryService.getInquiryByStatus(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("status");
    }

    @Test
    @DisplayName("카테고리로 문의글 목록 조회 성공")
    void getInquiryByCategory_Success() {
        List<Inquiry> inquiries = List.of(mock(Inquiry.class));
        when(inquiryRepository.findByCategoryOrderByCreatedAtDesc(Category.COMPLAINT, "tester")).thenReturn(inquiries);

        List<Inquiry> result = inquiryService.getInquiryByCategory(Category.COMPLAINT, "tester");

        assertThat(result).hasSize(1);
        verify(inquiryRepository).findByCategoryOrderByCreatedAtDesc(Category.COMPLAINT, "tester");
    }

    @Test
    @DisplayName("카테고리로 문의글 목록 조회 실패 - category가 null일 때")
    void getInquiryByCategory_Fail_NullCategory() {
        assertThatThrownBy(() -> inquiryService.getInquiryByCategory(null, "tester"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("category");
    }
}