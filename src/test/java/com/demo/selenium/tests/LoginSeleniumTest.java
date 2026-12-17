package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class LoginSeleniumTest extends SeleniumTestSupport {
    @Test
    @DisplayName("TC_SE_01 - Admin signs in and opens the service list")
    void loginSuccess() throws IOException {
        ServicesPage services = loginAsAdmin();

        assertEquals(baseUrl + "/services", driver.getCurrentUrl());
        assertEquals("Xin chào, admin", services.welcome());
        screenshot("TC_SE_01-login-success");
    }

    @Test
    @DisplayName("TC_SE_02 - Incorrect password leaves the user at login")
    void loginRejectsIncorrectPassword() {
        LoginPage login = new LoginPage(driver, baseUrl).visit();
        login.login("admin", "Wrong123");

        assertEquals("Tên đăng nhập hoặc mật khẩu không đúng", login.error());
        assertEquals(baseUrl + "/login", driver.getCurrentUrl());
    }
}
