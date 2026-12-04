package com.qa.suite.pages;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BTN = By.id("login-button");
    private static final By ERROR = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage enterCredentials(String user, String pass) {
        type(USERNAME, user);
        type(PASSWORD, pass);
        return this;
    }

    // Allure.step (not @Step) so the password is never printed as a step parameter.
    public InventoryPage loginAs(String user, String pass) {
        return Allure.step("Log in as '" + user + "'", () -> {
            enterCredentials(user, pass);
            click(LOGIN_BTN);
            return new InventoryPage(driver);
        });
    }

    /** For negative flows: stays on the login page. */
    public LoginPage attemptLogin(String user, String pass) {
        return Allure.step("Attempt login as '" + user + "'", () -> {
            enterCredentials(user, pass);
            click(LOGIN_BTN);
            return this;
        });
    }

    @Step("Read login error message")
    public String getErrorMessage() {
        return text(ERROR);
    }
}
