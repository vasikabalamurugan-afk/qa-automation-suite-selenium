package com.qa.suite.tests.ui;

import com.qa.suite.base.BaseUiTest;
import com.qa.suite.db.DbUtil;
import com.qa.suite.pages.InventoryPage;
import com.qa.suite.pages.LoginPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Tests")
@Feature("Login")
public class LoginUiTest extends BaseUiTest {

    /** One row of login test data. toString() is what Allure shows, so the password is never displayed. */
    public record LoginCase(String scenario, String username, String password,
                            boolean success, String expectedMessage) {
        @Override
        public String toString() {
            return scenario + " (user: " + username + ")";
        }
    }

    /** Test data comes from the DB, not hard-coded in the test. */
    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        List<Map<String, Object>> rows = DbUtil.query(
                "SELECT scenario, username, password, expected_result, expected_message FROM test_users ORDER BY id");
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> r = rows.get(i);
            data[i][0] = new LoginCase(
                    (String) r.get("scenario"),
                    (String) r.get("username"),
                    (String) r.get("password"),
                    "SUCCESS".equals(r.get("expected_result")),
                    (String) r.get("expected_message"));
        }
        return data;
    }

    @Story("Login with credentials from the database")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = "ui", dataProvider = "loginData", description = "Login scenario")
    public void loginScenarios(LoginCase loginCase) {
        Allure.getLifecycle().updateTestCase(t -> t.setName("Login: " + loginCase.scenario()));
        LoginPage login = new LoginPage(driver());

        if (loginCase.success()) {
            InventoryPage inventory = login.loginAs(loginCase.username(), loginCase.password());
            assertThat(inventory.getTitle()).isEqualTo("Products");
        } else {
            String error = login.attemptLogin(loginCase.username(), loginCase.password()).getErrorMessage();
            assertThat(error).containsIgnoringCase(loginCase.expectedMessage());
        }
    }

    @Story("Login validation messages")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "ui", description = "Login: empty password shows 'Password is required'")
    public void emptyPasswordShowsValidation() {
        String error = new LoginPage(driver()).attemptLogin("standard_user", "").getErrorMessage();
        assertThat(error).contains("Password is required");
    }
}