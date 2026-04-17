package com.nhnacademy.springbootnhnmart.controller;

import com.nhnacademy.springbootnhnmart.domain.User;
import com.nhnacademy.springbootnhnmart.dto.LoginRequest;
import com.nhnacademy.springbootnhnmart.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class LoginController {
    private final UserService userService;

    @GetMapping({"/login", "/"})
    public String loginForm(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if(session!=null && session.getAttribute("id")!=null){
            return "redirect:/cs";
        }
        return "loginForm";
    }

    @PostMapping("/login")
    public String doLogin(@ModelAttribute LoginRequest loginRequest,
                          HttpServletRequest request) {
        if (userService.matches(loginRequest)) {
            User user = userService.getUser(loginRequest.id());
            HttpSession session = request.getSession(true);
            session.setAttribute("id", loginRequest.id());
            session.setAttribute("isAdmin", user.isCsAdmin());
            if(user.isCsAdmin()){
                return "redirect:/cs/admin";
            }
            return "redirect:/cs";
        } else {
            return "redirect:/login?error";
        }
    }

    @GetMapping("/logout")
    public String doLogout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login";
    }
}
