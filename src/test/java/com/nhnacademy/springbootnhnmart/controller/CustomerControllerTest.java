package com.nhnacademy.springbootnhnmart.controller;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import com.nhnacademy.springbootnhnmart.exception.ForbiddenAccessException;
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
class CustomerControllerTest {
    MockMvc mockMvc;
    @Mock
    InquiryService inquiryService;
    @Mock
    InquiryAnswerService inquiryAnswerService;
    @InjectMocks
    CustomerController customerController;
    MockHttpSession session;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerController).build();
        session = new MockHttpSession();
        session.setAttribute("id", "tester");
    }

    @Test
    @DisplayName("내 문의 목록 조회 성공 - 전체 카테고리")
    void inquiryList_AllCategory() throws Exception{
        List<Inquiry> mockInquiries = List.of(mock(Inquiry.class));
        when(inquiryService.getInquiryByUserId("tester")).thenReturn(mockInquiries);

        mockMvc.perform(get("/cs").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("inquiries"))
                .andExpect(view().name("myInquiry"));
    }

    @Test
    @DisplayName("내 문의 목록 조회 성공 - 특정 카테고리 검색")
    void inquiryList_WithCategory() throws Exception{
        List<Inquiry> mockInquiries = List.of(mock(Inquiry.class));
        when(inquiryService.getInquiryByCategory(Category.COMPLAINT, "tester")).thenReturn(mockInquiries);
        mockMvc.perform(get("/cs")
                .session(session)
                .param("category", "COMPLAINT"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("inquiries"))
                .andExpect(view().name("myInquiry"));
    }

    @Test
    @DisplayName("문의하기 폼 이동 성공")
    void inquiryForm() throws Exception{
        mockMvc.perform(post("/cs/inquiry")
                .session(session)
                .param("title", "문의 제목")
                .param("content", "문의 본문 내용")
                .param("category", "COMPLAINT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cs"));

        verify(inquiryService).registerInquiry(any(InquiryRegisterRequest.class),eq("tester"));
    }

    @Test
    @DisplayName("문의글 등록 실패 - 유효성 검사 에러 (제목 누락)")
    void inquiry_Fail_Validation() throws Exception{
        mockMvc.perform(post("/cs/inquiry")
                .session(session)
                .param("title", "1")
                .param("content", "문의 본문 내용")
                .param("category", "COMPLAINT"))
                .andExpect(status().isOk())
                .andExpect(view().name("inquiryForm"));
    }

    @Test
    @DisplayName("문의글 상세 조회 성공 - 답변 미완료 상태")
    void showInquiryDetail_Unanswered() throws Exception{
        Inquiry mockInquiry = mock(Inquiry.class);
        when(inquiryService.getInquiry(1L)).thenReturn(mockInquiry);
        when(mockInquiry.getAuthor()).thenReturn("tester");
        when(mockInquiry.getStatus()).thenReturn(InquiryStatus.UNANSWERED);

        mockMvc.perform(get("/cs/inquiry/1")
                .session(session))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("inquiry"))
                .andExpect(model().attributeDoesNotExist("inquiryAnswer"))
                .andExpect(view().name("inquiryDetail"));
    }

    @Test
    @DisplayName("문의글 상세 조회 성공 - 답변 완료 상태")
    void showInquiryDetail_Answered() throws Exception{
        Inquiry inquiry = mock(Inquiry.class);
        InquiryAnswer inquiryAnswer = mock(InquiryAnswer.class);
        when(inquiryService.getInquiry(1L)).thenReturn(inquiry);
        when(inquiry.getAuthor()).thenReturn("tester");
        when(inquiry.getStatus()).thenReturn(InquiryStatus.ANSWERED);
        when(inquiryAnswerService.getAnswer(1L)).thenReturn(inquiryAnswer);


        mockMvc.perform(get("/cs/inquiry/1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("inquiry"))
                .andExpect(model().attributeExists("inquiryAnswer"))
                .andExpect(view().name("inquiryDetail"));
    }

    @Test
    @DisplayName("문의글 상세 조회 실패 - 타인의 글 열람 시 권한 예외 발생")
    void showInquiryDetail_Fail_Forbidden() throws Exception{
        Inquiry mockInquiry = mock(Inquiry.class);
        when(inquiryService.getInquiry(1L)).thenReturn(mockInquiry);
        when(mockInquiry.getAuthor()).thenReturn("otherUser");

        assertThatThrownBy(()->mockMvc.perform(get("/cs/inquiry/1").session(session)))
                .hasCauseInstanceOf(ForbiddenAccessException.class);
    }
}