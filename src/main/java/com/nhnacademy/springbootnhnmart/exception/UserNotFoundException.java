package com.nhnacademy.springbootnhnmart.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String id) {
        super("ID: "+id+"를 가진 유저가 존재하지 않습니다.");
    }
}
