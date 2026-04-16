package com.nhnacademy.springbootnhnmart.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Category {
    COMPLAINT("불만 접수","COMPLAINT"),
    SUGGESTION("제안","SUGGESTION"),
    REFUND_EXCHANGE("환불/교환", "REFUND_EXCHANGE"),
    COMPLIMENT("칭찬해요","COMPLIMENT"),
    ETC("기타 문의","ETC");

    private final String name;
    private final String value;

}
