package com.nhnacademy.springbootnhnmart.repository.impl;

import com.nhnacademy.springbootnhnmart.domain.User;
import com.nhnacademy.springbootnhnmart.domain.enums.Role;
import com.nhnacademy.springbootnhnmart.repository.UserRepository;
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
public class UserRepositoryImpl implements UserRepository {
    private final DataSource dataSource;

    @Override
    public User findById(String id) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "SELECT id, password ,name, role FROM users WHERE id=?";
        try(PreparedStatement psmt = connection.prepareStatement(sql)){
            psmt.setString(1, id);
            try(ResultSet rs = psmt.executeQuery()){
                while(rs.next()){
                    return new User(rs.getString("id"),
                            rs.getString("password"),
                            rs.getString("name"),
                            Role.valueOf(rs.getString("role")));
                }
            }
        }catch (SQLException e){
            throw new RuntimeException(e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return null;
    }

    @Override
    public int count(String id, String password) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        String sql = "SELECT COUNT(*) FROM users WHERE id=? AND password=?";

        try(PreparedStatement psmt = connection.prepareStatement(sql)){
            psmt.setString(1, id);
            psmt.setString(2, password);
            try(ResultSet rs = psmt.executeQuery()){
                if(rs.next()){
                    return rs.getInt(1);
                }
            }
        }catch (SQLException e){
            throw new RuntimeException(e);
        }finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        return 0;
    }
}
