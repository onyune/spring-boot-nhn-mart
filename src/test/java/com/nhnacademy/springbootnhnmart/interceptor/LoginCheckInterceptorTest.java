package com.nhnacademy.springbootnhnmart.interceptor;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

class LoginCheckInterceptorTest {

    private LoginCheckInterceptor interceptor;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        interceptor = new LoginCheckInterceptor();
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
    @DisplayName("세션은 있지만 id 속성이 없을 때 - 로그인 페이지로 리다이렉트")
    void preHandle_NoIdAttribute() throws Exception {
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);

        boolean result = interceptor.preHandle(request, response, null);

        assertThat(result).isFalse();
        assertThat(response.getRedirectedUrl()).isEqualTo("/login");
    }

    @Test
    @DisplayName("세션에 id 속성이 있을 때 (로그인 상태) - 정상 통과")
    void preHandle_LoggedIn() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("id", "tester");
        request.setSession(session);

        boolean result = interceptor.preHandle(request, response, null);

        assertThat(result).isTrue();
    }
}