package com.nhnacademy.springbootnhnmart.interceptor;

import com.nhnacademy.springbootnhnmart.exception.ForbiddenAccessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthCheckInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("isAdmin") == null) {
            response.sendRedirect("/login");
            return false;
        }
        boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        if (!isAdmin) {
            throw new ForbiddenAccessException();
        }
        return true;
    }
}
