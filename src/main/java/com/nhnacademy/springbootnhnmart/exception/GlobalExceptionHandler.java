package com.nhnacademy.springbootnhnmart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({UserNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notfound(UserNotFoundException e , Model model){
        model.addAttribute("exception", e);
        model.addAttribute("errorCode", HttpStatus.NOT_FOUND.value());
        return "error";
    }
}
