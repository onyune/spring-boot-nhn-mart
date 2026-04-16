package com.nhnacademy.springbootnhnmart.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler({UserNotFoundException.class, InquiryNotFoundException.class, InquiryAnswerNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notfound(Exception e , Model model){
        model.addAttribute("exception", e.getMessage());
        model.addAttribute("errorCode", HttpStatus.NOT_FOUND.value());
        return "error";
    }

    @ExceptionHandler({IllegalArgumentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badRequest(IllegalArgumentException ex, Model model){
        model.addAttribute("exception", ex.getMessage());
        model.addAttribute("errorCode", HttpStatus.BAD_REQUEST.value());
        return "error";
    }
    @ExceptionHandler(ForbiddenAccessException.class)
    public String handleForbiddenAccess(ForbiddenAccessException e, Model model) {
        log.warn("권한 예외 발생: {}", e.getMessage());

        model.addAttribute("exception", e.getMessage());
        model.addAttribute("errorCode", HttpStatus.FORBIDDEN.value());
        return "error";
    }
    @ExceptionHandler(Exception.class)
    public String handleAllExceptions(Exception e, Model model) {
        log.error("서버 내부 오류 발생!", e);
        model.addAttribute("exception", e);
        model.addAttribute("errorCode", HttpStatus.INTERNAL_SERVER_ERROR.value());
        return "error";
    }
}
