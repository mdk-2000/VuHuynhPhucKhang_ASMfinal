package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends ClinicPage {
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN = By.id("btn-login");
    private static final By ERROR = By.id("error-msg");
    private static final By SUCCESS = By.id("success-msg");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage visit() {
        open("/login");
        visible(USERNAME);
        return this;
    }

    public void login(String username, String password) {
        fill(USERNAME, username);
        fill(PASSWORD, password);
        click(LOGIN);
    }

    public String error() {
        return visible(ERROR).getText();
    }

    public String registrationMessage() {
        return visible(SUCCESS).getText();
    }
}
