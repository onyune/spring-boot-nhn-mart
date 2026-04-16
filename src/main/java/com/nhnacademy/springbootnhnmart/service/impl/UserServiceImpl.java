package com.nhnacademy.springbootnhnmart.service.impl;

import com.nhnacademy.springbootnhnmart.domain.User;
import com.nhnacademy.springbootnhnmart.dto.LoginRequest;
import com.nhnacademy.springbootnhnmart.exception.UserNotFoundException;
import com.nhnacademy.springbootnhnmart.repository.UserRepository;
import com.nhnacademy.springbootnhnmart.service.UserService;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User getUser(String userId) {
        if(Objects.isNull(userId)){
            throw new IllegalArgumentException("userId가 null 입니다.");
        }
        User user = userRepository.findById(userId);
        if(Objects.isNull(user)){
            throw new UserNotFoundException(userId);
        }
        return user;
    }

    @Override
    public boolean matches(LoginRequest loginRequest) {
        return userRepository.count(loginRequest.id(), loginRequest.password()) > 0;
    }
}
