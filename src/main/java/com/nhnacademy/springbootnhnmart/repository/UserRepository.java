package com.nhnacademy.springbootnhnmart.repository;

import com.nhnacademy.springbootnhnmart.domain.User;

public interface UserRepository {
    User findById(String id);
    int count(String id, String password);
}
