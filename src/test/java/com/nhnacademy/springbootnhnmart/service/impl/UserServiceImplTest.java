package com.nhnacademy.springbootnhnmart.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nhnacademy.springbootnhnmart.domain.User;
import com.nhnacademy.springbootnhnmart.dto.LoginRequest;
import com.nhnacademy.springbootnhnmart.exception.UserNotFoundException;
import com.nhnacademy.springbootnhnmart.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("유저 조회 성공")
    void getUser_Success() {
        User mockUser = mock(User.class);
        when(userRepository.findById("testId")).thenReturn(mockUser);

        User result = userService.getUser("testId");

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(mockUser);
        verify(userRepository).findById("testId");
    }

    @Test
    @DisplayName("유저 조회 실패 - ID가 null")
    void getUser_Fail_NullId() {
        assertThatThrownBy(() -> userService.getUser(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("userId");
    }

    @Test
    @DisplayName("유저 조회 실패 - 유저가 존재하지 않음")
    void getUser_Fail_NotFound() {
        when(userRepository.findById("testId")).thenReturn(null);

        assertThatThrownBy(() -> userService.getUser("testId"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("로그인 정보 일치")
    void matches_True() {
        LoginRequest request = new LoginRequest("testId", "testPass");
        when(userRepository.count("testId", "testPass")).thenReturn(1);

        boolean result = userService.matches(request);

        assertThat(result).isTrue();
        verify(userRepository).count("testId", "testPass");
    }

    @Test
    @DisplayName("로그인 정보 불일치")
    void matches_False() {
        LoginRequest request = new LoginRequest("testId", "testPass");
        when(userRepository.count("testId", "testPass")).thenReturn(0);

        boolean result = userService.matches(request);

        assertThat(result).isFalse();
        verify(userRepository).count("testId", "testPass");
    }
}