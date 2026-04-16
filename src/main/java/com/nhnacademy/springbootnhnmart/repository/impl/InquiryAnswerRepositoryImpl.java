package com.nhnacademy.springbootnhnmart.repository.impl;

import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;
import com.nhnacademy.springbootnhnmart.repository.InquiryAnswerRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InquiryAnswerRepositoryImpl implements InquiryAnswerRepository {
    private final DataSource dataSource;
    @Override
    public long saveAnswer(long inquiryId, String managerId , InquiryAnswerRegisterRequest registerRequest) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "INSERT INTO inquiry_answers(inquiry_id, manager_id, answer_content) VALUES (?, ? ,?)";

        try(PreparedStatement psmt = connection.prepareStatement(sql)){
            psmt.setLong(1, inquiryId);
            psmt.setString(2, managerId);
            psmt.setString(3, registerRequest.answerContent());
            return psmt.executeUpdate();
        }catch (SQLException e){
            throw new RuntimeException(e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    @Override
    public InquiryAnswer findById(long inquiryId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "SELECT inquiry_id, manager_id, answer_content, created_at FROM inquiry_answers WHERE inquiry_id=?";

        try(PreparedStatement psmt = connection.prepareStatement(sql)){
            psmt.setLong(1, inquiryId);

            try(ResultSet rs = psmt.executeQuery()){
                if(rs.next()){
                    return InquiryAnswer.builder()
                            .managerId(rs.getString("manager_id"))
                            .answerContent(rs.getString("answer_content"))
                            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                            .inquiryId(rs.getLong("inquiry_id"))
                            .build();
                }
            }
        }catch(SQLException e){
            throw new RuntimeException(e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return null;
    }
}
