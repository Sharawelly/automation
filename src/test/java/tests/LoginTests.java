package tests;

import base.BaseTest;
import configuration.ExcelUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;

/**
 * Test 3 – Valid Login
 * Test 4 – Invalid Login
 *
 * Data source: test-data/testData.xlsx  →  sheet "LoginData"
 * Columns:  email | password | expected
 */
@Feature("User Authentication")
public class LoginTests extends BaseTest {

    @DataProvider(name = "loginData")
    public Object[][] getLoginData() throws Exception {
        return ExcelUtils.getTestData("test-data/testData.xlsx", "LoginData");
    }

    @Test(dataProvider = "loginData")
    @Story("Login with valid and invalid credentials")
    @Description("Reads email/password/expected from Excel and asserts the correct outcome")
    public void testLogin(String email, String password, String expected) {

        HomePage homePage = new HomePage(driver);
        homePage.goToLogin();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(email, password);

        if ("valid".equalsIgnoreCase(expected)) {
            // Test 3 – user should be redirected to My Account page
            Assert.assertTrue(
                    loginPage.isLoggedIn(),
                    "Expected successful login for: " + email
            );

            // Clean up: log out after successful login
            homePage.logout();

        } else {
            // Test 4 – wrong credentials must show the warning message
            String errorMsg = loginPage.getErrorMessage();
            Assert.assertTrue(
                    errorMsg.contains("Warning: No match for E-Mail Address and/or Password."),
                    "Expected error message for invalid login. Actual: " + errorMsg
            );
        }
    }
}
