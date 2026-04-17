package com.nhnacademy.springbootnhnmart.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.nhnacademy.springbootnhnmart.domain.User;
import com.nhnacademy.springbootnhnmart.domain.enums.Role;
import com.nhnacademy.springbootnhnmart.dto.LoginRequest;
import com.nhnacademy.springbootnhnmart.service.UserService;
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
class LoginControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private LoginController loginController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(loginController).build();
    }

    @Test
    @DisplayName("로그인 폼 요청 (세션에 ID 존재) - /cs 리다이렉트")
    void loginForm_WithSessionId() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("id", "tester");

        mockMvc.perform(get("/login").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cs"));
    }

    @Test
    @DisplayName("로그인 폼 요청 (세션 없음) - 폼 뷰 반환")
    void loginForm_NoSession() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("loginForm"));
    }

    @Test
    @DisplayName("루트 경로 요청 - 폼 뷰 반환")
    void loginForm_RootPath() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("loginForm"));
    }

    @Test
    @DisplayName("로그인 폼 요청 (세션은 있으나 ID 없음) - 폼 뷰 반환")
    void loginForm_SessionWithoutId() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/login").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("loginForm"));
    }

    @Test
    @DisplayName("로그인 성공 (CS 관리자) - /cs/admin 리다이렉트")
    void doLogin_Success_Admin() throws Exception {
        User adminUser = new User("adminId", "pass", "관리자", Role.CS_ADMIN);
        when(userService.matches(any(LoginRequest.class))).thenReturn(true);
        when(userService.getUser("adminId")).thenReturn(adminUser);

        mockMvc.perform(post("/login")
                        .param("id", "adminId")
                        .param("password", "pass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cs/admin"));
    }

    @Test
    @DisplayName("로그인 성공 (일반 사용자) - /cs 리다이렉트")
    void doLogin_Success_User() throws Exception {
        User normalUser = new User("userId", "pass", "유저", Role.USER);
        when(userService.matches(any(LoginRequest.class))).thenReturn(true);
        when(userService.getUser("userId")).thenReturn(normalUser);

        mockMvc.perform(post("/login")
                        .param("id", "userId")
                        .param("password", "pass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cs"));
    }

    @Test
    @DisplayName("로그인 실패 - 에러 파라미터 리다이렉트")
    void doLogin_Fail() throws Exception {
        when(userService.matches(any(LoginRequest.class))).thenReturn(false);

        mockMvc.perform(post("/login")
                        .param("id", "wrongId")
                        .param("password", "wrongPass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @DisplayName("로그아웃 (기존 세션 있음) - 세션 만료 후 리다이렉트")
    void doLogout_WithSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("id", "tester");

        mockMvc.perform(get("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("로그아웃 (세션 없음) - 정상 리다이렉트")
    void doLogout_NoSession() throws Exception {
        mockMvc.perform(get("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}