package com.nhnacademy.springbootnhnmart.repository.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class InquiryRepositoryImplTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement psmt;

    @Mock
    private ResultSet rs;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private InquiryRepositoryImpl repository;

    @Test
    @DisplayName("단일 문의글 저장 성공")
    void saveInquiryOnly_Success() throws Exception {
        InquiryRegisterRequest request = new InquiryRegisterRequest("test", "test content", Category.COMPLAINT, null);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(psmt);
        when(psmt.getGeneratedKeys()).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getLong(1)).thenReturn(100L);

        long id = repository.saveInquiryOnly(request, "user1");

        assertThat(id).isEqualTo(100L);
        verify(psmt).executeUpdate();
    }

    @Test
    @DisplayName("문의글 저장 시 생성 키 반환 실패 예외")
    void saveInquiryOnly_FailGeneratedKeys() throws Exception {
        InquiryRegisterRequest request = new InquiryRegisterRequest("test", "test content", Category.COMPLAINT, null);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(psmt);
        when(psmt.getGeneratedKeys()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        assertThatThrownBy(() -> repository.saveInquiryOnly(request, "user1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("문의글 DB 저장 실패");
    }

    @Test
    @DisplayName("문의글 저장 중 SQL 예외")
    void saveInquiryOnly_SQLException() throws Exception {
        InquiryRegisterRequest request = new InquiryRegisterRequest("test", "test", Category.COMPLAINT, null);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenThrow(new SQLException());

        assertThatThrownBy(() -> repository.saveInquiryOnly(request, "user1"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("파일 저장 성공")
    void saveFilesInquiry_Success() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(multipartFile.isEmpty()).thenReturn(false);
        when(multipartFile.getOriginalFilename()).thenReturn("test.png");
        when(multipartFile.getBytes()).thenReturn("dummy data".getBytes());

        repository.saveFilesInquiry(1L, List.of(multipartFile));

        verify(psmt).addBatch();
        verify(psmt).executeBatch();
    }

    @Test
    @DisplayName("빈 파일 저장 시도 시 무시")
    void saveFilesInquiry_EmptyFile_Ignored() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(multipartFile.isEmpty()).thenReturn(true);

        repository.saveFilesInquiry(1L, List.of(multipartFile));

        verify(psmt, never()).addBatch();
    }

    @Test
    @DisplayName("파일 저장 중 예외")
    void saveFilesInquiry_Exception() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(multipartFile.isEmpty()).thenReturn(false);
        when(multipartFile.getBytes()).thenThrow(new IOException());

        assertThatThrownBy(() -> repository.saveFilesInquiry(1L, List.of(multipartFile)))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("ID로 문의글 조회 (파일 없음)")
    void findById_Found_NoFile() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        stubResultSetForInquiry(1L, false);

        Inquiry inquiry = repository.findById(1L);

        assertThat(inquiry).isNotNull();
        assertThat(inquiry.getId()).isEqualTo(1L);
        assertThat(inquiry.getFiles()).isEmpty();
    }

    @Test
    @DisplayName("ID로 문의글 조회 (다중 파일 포함)")
    void findById_Found_WithMultipleFiles() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, true, false);

        when(rs.getLong("inquiry_id")).thenReturn(1L);
        when(rs.getString("title")).thenReturn("title");
        when(rs.getString("category")).thenReturn("COMPLAINT");
        when(rs.getString("content")).thenReturn("content");
        when(rs.getString("author_id")).thenReturn("user1");
        when(rs.getString("status")).thenReturn("UNANSWERED");
        when(rs.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        when(rs.getLong("file_id")).thenReturn(10L, 11L);
        when(rs.wasNull()).thenReturn(false);
        when(rs.getString("file_name")).thenReturn("a.png", "b.png");
        when(rs.getString("file_data")).thenReturn("base1", "base2");

        Inquiry inquiry = repository.findById(1L);

        assertThat(inquiry).isNotNull();
        assertThat(inquiry.getFiles()).hasSize(2);
    }

    @Test
    @DisplayName("ID로 문의글 조회 실패 (결과 없음)")
    void findById_NotFound() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        Inquiry inquiry = repository.findById(1L);

        assertThat(inquiry).isNull();
    }

    @Test
    @DisplayName("ID로 문의글 조회 중 예외")
    void findById_Exception() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(() -> repository.findById(1L))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("사용자 ID로 문의글 목록 조회 성공")
    void findByUserId_Success() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        stubResultSetForInquiry(1L, true);

        List<Inquiry> result = repository.findByUserId("user1");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("사용자 ID로 문의글 목록 조회 중 예외")
    void findByUserId_Exception() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(() -> repository.findByUserId("user1"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("상태로 문의글 목록 조회 성공")
    void findByStatusOrderByCreatedAtDesc_Success() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        stubResultSetForInquiry(1L, false);

        List<Inquiry> result = repository.findByStatusOrderByCreatedAtDesc(InquiryStatus.UNANSWERED);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("상태로 문의글 목록 조회 중 예외")
    void findByStatusOrderByCreatedAtDesc_Exception() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(() -> repository.findByStatusOrderByCreatedAtDesc(InquiryStatus.UNANSWERED))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("카테고리와 사용자 ID로 문의글 목록 조회 성공")
    void findByCategoryOrderByCreatedAtDesc_Success() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);
        when(psmt.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(true, false);
        stubResultSetForInquiry(1L, false);

        List<Inquiry> result = repository.findByCategoryOrderByCreatedAtDesc(Category.COMPLAINT, "user1");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("카테고리와 사용자 ID로 조회 중 예외")
    void findByCategoryOrderByCreatedAtDesc_Exception() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(() -> repository.findByCategoryOrderByCreatedAtDesc(Category.COMPLAINT, "user1"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("상태 업데이트 성공")
    void updateStatus_Success() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(psmt);

        repository.updateStatus(1L);

        verify(psmt).executeUpdate();
    }

    @Test
    @DisplayName("상태 업데이트 중 예외")
    void updateStatus_Exception() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException());

        assertThatThrownBy(() -> repository.updateStatus(1L))
                .isInstanceOf(RuntimeException.class);
    }

    private void stubResultSetForInquiry(long inquiryId, boolean hasFile) throws SQLException {
        when(rs.getLong("inquiry_id")).thenReturn(inquiryId);
        when(rs.getString("title")).thenReturn("test title");
        when(rs.getString("category")).thenReturn("COMPLAINT");
        when(rs.getString("content")).thenReturn("test content");
        when(rs.getString("author_id")).thenReturn("user1");
        when(rs.getString("status")).thenReturn("UNANSWERED");
        when(rs.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        when(rs.getLong("file_id")).thenReturn(hasFile ? 10L : 0L);
        when(rs.wasNull()).thenReturn(!hasFile);
        if (hasFile) {
            when(rs.getString("file_name")).thenReturn("image.png");
            when(rs.getString("file_data")).thenReturn("base64data");
        }
    }
}