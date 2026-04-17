package com.nhnacademy.springbootnhnmart.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;
import com.nhnacademy.springbootnhnmart.service.InquiryAnswerService;
import com.nhnacademy.springbootnhnmart.service.InquiryService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CsManagerControllerTest {
    MockMvc mockMvc;

    @Mock
    InquiryAnswerService inquiryAnswerService;

    @Mock
    InquiryService inquiryService;

    @InjectMocks
    CsManagerController csManagerController;

    @BeforeEach
    void setUp(){
        mockMvc = MockMvcBuilders.standaloneSetup(csManagerController).build();
    }

    @Test
    @DisplayName("미답변 문의 목록 조회 성공")
    void inquiryNoAnswerList() throws Exception{
        List<Inquiry> mockInquires = List.of(mock(Inquiry.class));
        when(inquiryService.getInquiryByStatus(InquiryStatus.UNANSWERED)).thenReturn(mockInquires);

        mockMvc.perform(get("/cs/admin"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("inquires"))
                .andExpect(view().name("/admin/inquires"));
    }

    @Test
    @DisplayName("답변 작성 폼 이동 성공")
    void inquiryAnswerForm() throws Exception{
        Inquiry mockInquiry = mock(Inquiry.class);
        when(inquiryService.getInquiry(1L)).thenReturn(mockInquiry);

        mockMvc.perform(get("/cs/admin/answer/1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("inquiry"))
                .andExpect(view().name("/admin/inquiryForm"));
    }

    @Test
    @DisplayName("답변 등록 성공 - 관리자 메인 리다이렉트")
    void inquiryAnswer_Success() throws Exception{
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("id","adminId");

        mockMvc.perform(post("/cs/admin/answer/1")
                .session(session)
                .param("answerContent", "정상적인 답변 내용입니다."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cs/admin"));

        verify(inquiryAnswerService).registerInquiryAnswer(eq(1L),eq("adminId"), any(InquiryAnswerRegisterRequest.class));
    }
    @Test
    @DisplayName("답변 등록 실패 - 유효성 검사 에러 (본문 누락)")
    void inquiryAnswer_Fail_Validation() throws Exception{
        MockHttpSession session = new MockHttpSession();

        session.setAttribute("id", "adminId");

        mockMvc.perform(post("/cs/admin/answer/1")
                .session(session)
                .param("answerContent", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("/admin/inquiryForm"));
    }
}