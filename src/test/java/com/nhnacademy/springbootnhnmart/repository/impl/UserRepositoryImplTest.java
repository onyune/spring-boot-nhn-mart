package com.nhnacademy.springbootnhnmart.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nhnacademy.springbootnhnmart.domain.User;
import com.nhnacademy.springbootnhnmart.domain.enums.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserRepositoryImplTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement psmt;

    @Mock
    private ResultSet rs;

    @InjectMocks
    private UserRepositoryImpl repository;

    @Test
    @DisplayName("ID로 유저 조회 성공")
    void findById_Success() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("id")).thenReturn("testId");
        when(rs.getString("password")).thenReturn("testPass");
        when(rs.getString("name")).thenReturn("tester");
        when(rs.getString("role")).thenReturn("USER");

        User user = repository.findById("testId");

        assertThat(user).isNotNull();
        assertThat(user.id()).isEqualTo("testId");
        assertThat(user.password()).isEqualTo("testPass");
        assertThat(user.name()).isEqualTo("tester");
        assertThat(user.role()).isEqualTo(Role.USER);
        verify(psmt).setString(1, "testId");
    }

    @Test
    @DisplayName("ID로 유저 조회 결과 없음")
    void findById_NotFound() throws Exception{
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        User user = repository.findById("testID");

        assertThat(user).isNull();
    }

    @Test
    @DisplayName("ID로 유저 조회 예외")
    void findById_Exception() throws Exception{
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(()-> repository.findById("testId"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("유저 ID와 비밀번호 매칭 성공")
    void count_Success() throws Exception{
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getInt(1)).thenReturn(1);

        int count = repository.count("testId", "testPass");

        assertThat(count).isEqualTo(1);
        verify(psmt).setString(1, "testId");
        verify(psmt).setString(2, "testPass");
    }

    @Test
    @DisplayName("유저 ID와 비밀번호 매칭 실패")
    void count_NotFound() throws Exception{
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        int count = repository.count("testId", "wrongPass");

        assertThat(count).isEqualTo(0);
    }

    @Test
    @DisplayName("유저 카운트 조회 예외")
    void count_Exception() throws Exception{
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(()-> repository.count("testId", "testPass"))
                .isInstanceOf(RuntimeException.class);
    }
}