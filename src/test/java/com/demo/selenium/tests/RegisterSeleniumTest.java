package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterSeleniumTest extends SeleniumTestSupport {
    @Test
    @DisplayName("TC_SE_03 - Register a new account and sign in")
    void registersAndLogsIn() {
        String username = "qa_" + dataSuffix();
        new RegisterPage(driver, baseUrl).visit()
                .register(username, username + "@example.test", "Pass1234", "Pass1234");

        LoginPage login = new LoginPage(driver, baseUrl);
        assertEquals("Đăng ký tài khoản thành công. Vui lòng đăng nhập.", login.registrationMessage());
        assertEquals(baseUrl + "/login?registered=true", driver.getCurrentUrl());
        login.login(username, "Pass1234");
        assertEquals("Xin chào, " + username, new ServicesPage(driver, baseUrl).welcome());
        assertEquals(baseUrl + "/services", driver.getCurrentUrl());
    }

    @Test
    @DisplayName("TC_SE_04 - Register rejects mismatching confirmation")
    void rejectsMismatchedConfirmation() {
        String username = "qa_" + dataSuffix();
        RegisterPage register = new RegisterPage(driver, baseUrl).visit();
        register.register(username, username + "@example.test", "Pass1234", "Other1234");

        assertEquals("Xác nhận mật khẩu không khớp", register.error());
        assertEquals(baseUrl + "/register", driver.getCurrentUrl());
    }
}
