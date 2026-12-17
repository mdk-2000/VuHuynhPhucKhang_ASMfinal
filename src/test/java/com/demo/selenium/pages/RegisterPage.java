package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends ClinicPage {
    private static final By USERNAME = By.id("username");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By CONFIRM = By.id("confirmPassword");
    private static final By REGISTER = By.id("btn-register");
    private static final By ERROR = By.id("error-msg");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage visit() {
        open("/register");
        visible(USERNAME);
        return this;
    }

    public void register(String username, String email, String password, String confirmation) {
        fill(USERNAME, username);
        fill(EMAIL, email);
        fill(PASSWORD, password);
        fill(CONFIRM, confirmation);
        click(REGISTER);
    }

    public String error() {
        return visible(ERROR).getText();
    }
}
