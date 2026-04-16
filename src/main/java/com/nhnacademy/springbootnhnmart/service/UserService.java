package com.nhnacademy.springbootnhnmart.service;

import com.nhnacademy.springbootnhnmart.domain.User;
import com.nhnacademy.springbootnhnmart.dto.LoginRequest;

public interface UserService {
    User getUser(String userId);
    boolean matches(LoginRequest loginRequest);
}
