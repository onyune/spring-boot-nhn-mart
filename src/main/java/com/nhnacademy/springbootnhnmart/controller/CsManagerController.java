package com.nhnacademy.springbootnhnmart.controller;

import com.nhnacademy.springbootnhnmart.domain.Inquiry;
import com.nhnacademy.springbootnhnmart.domain.enums.InquiryStatus;
import com.nhnacademy.springbootnhnmart.dto.InquiryAnswerRegisterRequest;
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
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/cs/admin")
public class CsManagerController {
    private final InquiryAnswerService inquiryAnswerService;
    private final InquiryService inquiryService;

    @GetMapping
    public String inquiryNoAnswerList(Model model){
        List<Inquiry> inquiries = inquiryService.getInquiryByStatus(InquiryStatus.UNANSWERED);
        model.addAttribute("inquires", inquiries);
        return "/admin/inquires";
    }

    @GetMapping("/answer/{inquiryId}")
    public String inquiryAnswerForm(@PathVariable("inquiryId")Long inquiryId, Model model){
        Inquiry inquiry = inquiryService.getInquiry(inquiryId);
        model.addAttribute("inquiry", inquiry);
        return "/admin/inquiryForm";
    }

    @PostMapping("/answer/{inquiryId}")
    public String inquiryAnswer(@PathVariable("inquiryId")Long inquiryId,
                                @Valid @ModelAttribute InquiryAnswerRegisterRequest registerRequest,
                                BindingResult bindingResult,
                                @SessionAttribute("id")String managerId){
        if(bindingResult.hasErrors()){
            return "/admin/inquiryForm";
        }
        inquiryAnswerService.registerInquiryAnswer(inquiryId,managerId,registerRequest);
        return "redirect:/cs/admin";
    }
}
