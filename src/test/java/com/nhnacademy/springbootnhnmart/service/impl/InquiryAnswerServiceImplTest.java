package com.nhnacademy.springbootnhnmart.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;
import com.nhnacademy.springbootnhnmart.exception.InquiryAnswerNotFoundException;
import com.nhnacademy.springbootnhnmart.repository.InquiryAnswerRepository;
import com.nhnacademy.springbootnhnmart.repository.InquiryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InquiryAnswerServiceImplTest {
    @Mock
    InquiryRepository inquiryRepository;

    @Mock
    InquiryAnswerRepository inquiryAnswerRepository;

    @InjectMocks
    InquiryAnswerServiceImpl inquiryAnswerService;

    @Test
    @DisplayName("답변 등록 성공")
    void registerInquiryAnswer_Success() {
        InquiryAnswerRegisterRequest registerRequest = new InquiryAnswerRegisterRequest("답변");
        Inquiry mockInquiry = mock(Inquiry.class);
        when(inquiryRepository.findById(1L)).thenReturn(mockInquiry);
        when(mockInquiry.getStatus()).thenReturn(InquiryStatus.UNANSWERED);

        inquiryAnswerService.registerInquiryAnswer(1L, "adminId", registerRequest);
        verify(inquiryAnswerRepository).saveAnswer(1L,"adminId", registerRequest);
        verify(inquiryRepository).updateStatus(1L);
    }

    @Test
    @DisplayName("답변 등록 실패 - inquiryId가 null")
    void registerInquiryAnswer_Fail_NullInquiryId(){
        InquiryAnswerRegisterRequest registerRequest = new InquiryAnswerRegisterRequest("답변");
        assertThatThrownBy(()-> inquiryAnswerService.registerInquiryAnswer(null,"adminId", registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inquiryId");

    }

    @Test
    @DisplayName("답변 등록 실패 - managerId가 null")
    void registerInquiryAnswer_Fail_NullManagerId(){
        InquiryAnswerRegisterRequest registerRequest = new InquiryAnswerRegisterRequest("답변");
        assertThatThrownBy(()-> inquiryAnswerService.registerInquiryAnswer(1L,null, registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("managerId");

    }

    @Test
    @DisplayName("답변 등록 실패 - managerId가 빈 문자열")
    void registerInquiryAnswer_Fail_EmptyManagerId(){
        InquiryAnswerRegisterRequest registerRequest = new InquiryAnswerRegisterRequest("답변");
        assertThatThrownBy(()-> inquiryAnswerService.registerInquiryAnswer(1L," ", registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("managerId");

    }

    @Test
    @DisplayName("답변 등록 실패 - 문의글이 존재하지 않음")
    void registerInquiryAnswer_Fail_NotFoundInquiry(){
        InquiryAnswerRegisterRequest registerRequest = new InquiryAnswerRegisterRequest("답변");
        when(inquiryRepository.findById(1L)).thenReturn(null);
        assertThatThrownBy(()-> inquiryAnswerService.registerInquiryAnswer(1L,"adminId", registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("해당 문의글을 찾을 수 없습니다.");

    }
    @Test
    @DisplayName("답변 등록 실패 - 이미 답변이 완료된 문의글")
    void registerInquiryAnswer_Fail_AlreadyAnswered() {
        InquiryAnswerRegisterRequest request = new InquiryAnswerRegisterRequest("답변입니다.");
        Inquiry mockInquiry = mock(Inquiry.class);
        when(inquiryRepository.findById(1L)).thenReturn(mockInquiry);
        when(mockInquiry.getStatus()).thenReturn(InquiryStatus.ANSWERED);

        assertThatThrownBy(() -> inquiryAnswerService.registerInquiryAnswer(1L, "adminId", request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("이미 답변이 완료된 문의글입니다.");
    }

    @Test
    @DisplayName("답변 조회 성공")
    void getAnswer_Success() {
        InquiryAnswer mockAnswer = mock(InquiryAnswer.class);
        when(inquiryAnswerRepository.findById(1L)).thenReturn(mockAnswer);

        InquiryAnswer result = inquiryAnswerService.getAnswer(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(mockAnswer);
        verify(inquiryAnswerRepository).findById(1L);
    }

    @Test
    @DisplayName("답변 조회 실패 - inquiryId가 null")
    void getAnswer_Fail_NullInquiryId() {
        assertThatThrownBy(() -> inquiryAnswerService.getAnswer(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inquiryId");
    }

    @Test
    @DisplayName("답변 조회 실패 - 답변이 존재하지 않음")
    void getAnswer_Fail_NotFoundAnswer() {
        when(inquiryAnswerRepository.findById(1L)).thenReturn(null);

        assertThatThrownBy(() -> inquiryAnswerService.getAnswer(1L))
                .isInstanceOf(InquiryAnswerNotFoundException.class);
    }

}