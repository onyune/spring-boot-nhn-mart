package com.nhnacademy.springbootnhnmart.repository.impl;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.InquiryFile;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import com.nhnacademy.springbootnhnmart.repository.InquiryRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

@Repository
@RequiredArgsConstructor
public class InquiryRepositoryImpl implements InquiryRepository {
    private final DataSource dataSource;

    @Override
    public long saveInquiryOnly(InquiryRegisterRequest inquiry, String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "INSERT INTO inquiries(title, category, content, author_id, status) VALUES (?,?,?,?,?)";

        try (PreparedStatement psmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            psmt.setString(1, inquiry.title());
            psmt.setString(2, inquiry.category().name());
            psmt.setString(3, inquiry.content());
            psmt.setString(4, userId);
            psmt.setString(5, InquiryStatus.UNANSWERED.name());
            psmt.executeUpdate();

            try (ResultSet rs = psmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
            throw new SQLException("ID 생성 실패");
        } catch (SQLException e) {
            throw new RuntimeException("문의글 DB 저장 실패", e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public void saveFilesInquiry(long inquiryId, List<MultipartFile> files) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "INSERT INTO inquiry_files(inquiry_id, file_name, file_data) VALUES(?,?,?)";

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;

                String originalFilename = file.getOriginalFilename();
                String base64String = Base64.getEncoder().encodeToString(file.getBytes());

                psmt.setLong(1, inquiryId);
                psmt.setString(2, originalFilename);
                psmt.setString(3, base64String);
                psmt.addBatch();

            }
            psmt.executeBatch();

        } catch (SQLException | java.io.IOException e) {
            throw new RuntimeException("파일 DB 저장 실패", e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }


    @Override
    public Inquiry findById(Long id) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "SELECT i.id AS inquiry_id, i.title, i.category, i.content, i.author_id, i.status, i.created_at, "
                + "f.id AS file_id, f.file_name, f.file_data "
                + "FROM inquiries i "
                + "LEFT JOIN inquiry_files f ON i.id = f.inquiry_id "
                + "WHERE i.id = ?";

        Map<Long, Inquiry> inquiryMap = new LinkedHashMap<>();

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setLong(1, id);
            try (ResultSet rs = psmt.executeQuery()) {
                extractInquiryData(rs, inquiryMap);
            }
        } catch (SQLException e) {
            throw new RuntimeException("문의글 조회 중 오류가 발생했습니다.", e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return inquiryMap.isEmpty() ? null : inquiryMap.values().iterator().next();
    }

    @Override
    public List<Inquiry> findByUserId(String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "SELECT i.id AS inquiry_id, i.title, i.category, i.content, i.author_id, i.status, i.created_at, "
                + "f.id AS file_id, f.file_name, f.file_data "
                + "FROM inquiries i "
                + "LEFT JOIN inquiry_files f ON i.id = f.inquiry_id "
                + "WHERE i.author_id = ? "
                + "ORDER BY i.created_at DESC";

        Map<Long, Inquiry> inquiryMap = new LinkedHashMap<>();

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setString(1, userId);
            try (ResultSet rs = psmt.executeQuery()) {
                extractInquiryData(rs, inquiryMap);
            }
        } catch (SQLException e) {
            throw new RuntimeException("문의글 조회 중 오류가 발생했습니다.", e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return new ArrayList<>(inquiryMap.values());
    }

    @Override
    public List<Inquiry> findByStatusOrderByCreatedAtDesc(InquiryStatus status) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "SELECT i.id AS inquiry_id, i.title, i.category, i.content, i.author_id, i.status, i.created_at, "
                + "f.id AS file_id, f.file_name, f.file_data "
                + "FROM inquiries i "
                + "LEFT JOIN inquiry_files f ON i.id = f.inquiry_id "
                + "WHERE i.status = ? "
                + "ORDER BY i.created_at DESC";

        Map<Long, Inquiry> inquiryMap = new LinkedHashMap<>();

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setString(1, status.name());

            try (ResultSet rs = psmt.executeQuery()) {
                extractInquiryData(rs, inquiryMap);
            }
        } catch (SQLException e) {
            throw new RuntimeException("문의글 조회 중 오류가 발생했습니다.", e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return new ArrayList<>(inquiryMap.values());
    }

    @Override
    public List<Inquiry> findByCategoryOrderByCreatedAtDesc(Category category, String userId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "SELECT i.id AS inquiry_id, i.title, i.category, i.content, i.author_id, i.status, i.created_at, "
                + "f.id AS file_id, f.file_name, f.file_data "
                + "FROM inquiries i "
                + "LEFT JOIN inquiry_files f ON i.id = f.inquiry_id "
                + "WHERE i.category = ? AND i.author_id=?"
                + "ORDER BY i.created_at DESC";

        Map<Long, Inquiry> inquiryMap = new LinkedHashMap<>();

        try (PreparedStatement psmt = connection.prepareStatement(sql)) {
            psmt.setString(1, category.name());
            psmt.setString(2, userId);

            try (ResultSet rs = psmt.executeQuery()) {
                extractInquiryData(rs, inquiryMap);
            }
        } catch (SQLException e) {
            throw new RuntimeException("문의글 조회 중 오류가 발생했습니다.", e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return new ArrayList<>(inquiryMap.values());
    }
    @Override
    public void updateStatus(Long inquiryId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "UPDATE inquiries SET status=? WHERE id=?";

        try(PreparedStatement psmt=connection.prepareStatement(sql) ){
            psmt.setString(1, InquiryStatus.ANSWERED.name());
            psmt.setLong(2, inquiryId);
            psmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    private void extractInquiryData(ResultSet rs, Map<Long, Inquiry> inquiryMap) throws SQLException {
        while (rs.next()) {
            Long inquiryId = rs.getLong("inquiry_id");
            Inquiry inquiry = inquiryMap.get(inquiryId);

            if (inquiry == null) {
                inquiry = Inquiry.builder()
                        .id(inquiryId)
                        .title(rs.getString("title"))
                        .category(Category.valueOf(rs.getString("category")))
                        .content(rs.getString("content"))
                        .author(rs.getString("author_id"))
                        .status(InquiryStatus.valueOf(rs.getString("status")))
                        .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                        .files(new ArrayList<>())
                        .build();
                inquiryMap.put(inquiryId, inquiry);
            }

            long fileId = rs.getLong("file_id");
            if (!rs.wasNull()) {
                InquiryFile file = new InquiryFile(
                        fileId,
                        rs.getString("file_name"),
                        rs.getString("file_data")
                );
                inquiry.addFile(file);
            }
        }
    }


}
