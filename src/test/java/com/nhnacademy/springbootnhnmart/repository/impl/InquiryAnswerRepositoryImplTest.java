package com.nhnacademy.springbootnhnmart.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;



@ExtendWith(MockitoExtension.class)
class InquiryAnswerRepositoryImplTest {
    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement psmt;

    @Mock
    private ResultSet rs;

    @InjectMocks
    private InquiryAnswerRepositoryImpl repository;

    @Test
    @DisplayName("답변 저장 성공")
    void saveAnswer_Success() throws Exception{
        InquiryAnswerRegisterRequest registerRequest = new InquiryAnswerRegisterRequest("answer content");
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeUpdate()).thenReturn(1);

        long result = repository.saveAnswer(1L,"admin", registerRequest);

        assertThat(result).isEqualTo(1L);
        verify(psmt).setLong(1, 1L);
        verify(psmt).setString(2,"admin");
        verify(psmt).setString(3, "answer content");
        verify(psmt).executeUpdate();
    }

    @Test
    @DisplayName("답변 저장 예외")
    void saveAnswer_Exception() throws Exception{
        InquiryAnswerRegisterRequest request = new InquiryAnswerRegisterRequest("answer content");
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(()-> repository.saveAnswer(1L,"admin", request))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("ID로 답변 조회 성공")
    void findByID_Success() throws Exception{
        LocalDateTime now = LocalDateTime.now();
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("manager_id")).thenReturn("admin");
        when(rs.getString("answer_content")).thenReturn("answer content");
        when(rs.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(now));
        when(rs.getLong("inquiry_id")).thenReturn(1L);

        InquiryAnswer answer = repository.findById(1L);

        assertThat(answer).isNotNull();
        assertThat(answer.getManagerId()).isEqualTo("admin");
        assertThat(answer.getAnswerContent()).isEqualTo("answer content");
        assertThat(answer.getCreatedAt()).isEqualTo(now);
        assertThat(answer.getInquiryId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("ID로 답변 조회 결과 없음")
    void findById_NotFound() throws Exception{
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        InquiryAnswer answer = repository.findById(1L);

        assertThat(answer).isNull();
    }

    @Test
    @DisplayName("Id로 답변 조회 예외")
    void findById_Exception() throws Exception{
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());
        assertThatThrownBy(()-> repository.findById(1L))
                .isInstanceOf(RuntimeException.class);
    }

}