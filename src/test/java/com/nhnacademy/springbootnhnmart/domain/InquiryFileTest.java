package com.nhnacademy.springbootnhnmart.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class InquiryFileTest {
    @ParameterizedTest
    @ValueSource(strings = {"image.png", "photo.jpg", "picture.jpeg", "animation.gif", "UPPERCASE.PNG", "mix.JpG"})
    void validateImageExtension_Success(String validFileName) {
        assertThatCode(() -> new InquiryFile(1L, validFileName, "dummyBase64Data"))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"document.pdf", "text.txt", "script.js", "archive.zip", "execute.exe", "no_extension"})
    void validateImageExtension_Fail(String invalidFileName) {
        assertThatThrownBy(() -> new InquiryFile(1L, invalidFileName, "dummyBase64Data"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("이미지 파일(gif, jpg, jpeg, png)만 업로드 가능합니다.");
    }


}