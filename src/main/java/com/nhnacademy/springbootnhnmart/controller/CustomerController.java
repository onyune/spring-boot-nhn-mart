package com.nhnacademy.springbootnhnmart.controller;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.InquiryAnswer;
import com.nhnacademy.springbootnhnmart.domain.enums.Category;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryRegisterRequest;
import com.nhnacademy.springbootnhnmart.exception.ForbiddenAccessException;
import com.nhnacademy.springbootnhnmart.service.InquiryAnswerService;
import com.nhnacademy.springbootnhnmart.service.InquiryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

@RequiredArgsConstructor
@Controller
@Slf4j
@RequestMapping("/cs")
public class CustomerController {
    private final InquiryService inquiryService;
    private final InquiryAnswerService inquiryAnswerService;

    @GetMapping
    public String inquiryList(@SessionAttribute("id")String userId,
                              @RequestParam(value = "category",required = false) String category,
                              Model model) {

        List<Inquiry> myInquiryList;
        if(category==null){
            myInquiryList=inquiryService.getInquiryByUserId(userId);
        }else{
            Category categoryObject = Category.valueOf(category);
            myInquiryList= inquiryService.getInquiryByCategory(categoryObject, userId);
        }
        model.addAttribute("inquiries", myInquiryList);
        return "myInquiry";
    }

    @GetMapping("/inquiry")
    public String inquiryForm(Model model) {
        model.addAttribute("categories", Category.values());
        return "inquiryForm";
    }

    @PostMapping("/inquiry")
    public String inquiry(@SessionAttribute("id")String userId,
                          @Valid @ModelAttribute InquiryRegisterRequest inquiryRegisterRequest,
                          BindingResult bindingResult) {
        if(bindingResult.hasErrors()){
            return "inquiryForm";
        }
        inquiryService.registerInquiry(inquiryRegisterRequest, userId);
        return "redirect:/cs";
    }

    @GetMapping("/inquiry/{inquiryId}")
    public String showInquiryDetail(@SessionAttribute("id")String userId, @PathVariable Long inquiryId, Model model) {

        Inquiry inquiry = inquiryService.getInquiry(inquiryId);
        if(!inquiry.getAuthor().equals(userId)){
            throw new ForbiddenAccessException();
        }
        model.addAttribute("inquiry", inquiry);

        if(inquiry.getStatus() == InquiryStatus.ANSWERED){
            InquiryAnswer inquiryAnswer = inquiryAnswerService.getAnswer(inquiryId);
            model.addAttribute("inquiryAnswer", inquiryAnswer);
        }

        return "inquiryDetail";
    }


}
