package com.nhnacademy.springbootnhnmart.exception;

public class ForbiddenAccessException extends RuntimeException {
    public ForbiddenAccessException() {
        super("해당 페이지에 접근할 권한이 없습니다.");
    }
}
