package com.nhnacademy.springbootnhnmart.interceptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nhnacademy.springbootnhnmart.exception.ForbiddenAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

class AuthCheckInterceptorTest {

    private AuthCheckInterceptor interceptor;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        interceptor = new AuthCheckInterceptor();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    @DisplayName("세션이 아예 없을 때 - 로그인 페이지로 리다이렉트")
    void preHandle_NoSession() throws Exception {
        boolean result = interceptor.preHandle(request, response, null);

        assertThat(result).isFalse();
        assertThat(response.getRedirectedUrl()).isEqualTo("/login");
    }

    @Test
    @DisplayName("세션은 있지만 isAdmin 속성이 없을 때 - 로그인 페이지로 리다이렉트")
    void preHandle_NoIsAdminAttribute() throws Exception {
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);

        boolean result = interceptor.preHandle(request, response, null);

        assertThat(result).isFalse();
        assertThat(response.getRedirectedUrl()).isEqualTo("/login");
    }

    @Test
    @DisplayName("isAdmin 속성이 false일 때 (일반 유저) - 권한 예외 발생")
    void preHandle_NotAdmin() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("isAdmin", false);
        request.setSession(session);

        assertThatThrownBy(() -> interceptor.preHandle(request, response, null))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    @Test
    @DisplayName("isAdmin 속성이 true일 때 (관리자) - 정상 통과")
    void preHandle_IsAdmin() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("isAdmin", true);
        request.setSession(session);

        boolean result = interceptor.preHandle(request, response, null);

        assertThat(result).isTrue();
    }
}