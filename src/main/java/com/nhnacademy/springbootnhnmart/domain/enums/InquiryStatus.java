package com.nhnacademy.springbootnhnmart.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InquiryStatus {
    UNANSWERED("답변 미완료","UNANSWERED"),
    ANSWERED("답변 완료","ANSWERED");

    private final String name;
    private final String value;


}
