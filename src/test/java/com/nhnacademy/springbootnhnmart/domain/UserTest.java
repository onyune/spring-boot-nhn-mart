package com.nhnacademy.springbootnhnmart.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.nhnacademy.springbootnhnmart.domain.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    @DisplayName("isCsAdmin() 메서드 - 관리자(CS_ADMIN)일 경우 true 반환")
    void isCsAdmin_True_WhenRoleIsCsAdmin() {

        User adminUser = new User("adminId", "adminPass", "관리자", Role.CS_ADMIN);

        boolean isAdmin = adminUser.isCsAdmin();

        assertThat(isAdmin).isTrue();
    }

    @Test
    @DisplayName("isCsAdmin() 메서드 - 일반 유저(USER)일 경우 false 반환")
    void isCsAdmin_False_WhenRoleIsUser() {
        User normalUser = new User("userId", "userPass", "일반유저", Role.USER);

        boolean isAdmin = normalUser.isCsAdmin();

        assertThat(isAdmin).isFalse();
    }
}