package tests;

import base.BaseTest;
import configuration.ExcelUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AccountPage;
import pages.HomePage;
import pages.RegisterPage;

/**
 * Test 1 – Registration without errors
 * Test 2 – Registration with errors (missing fields + short password)
 *
 * Data source: test-data/testData.xlsx  →  sheet "RegistrationData"
 * Columns: testType | firstName | lastName | emailPrefix | telephone | password | confirmPassword | expected
 */
@Feature("User Registration")
public class RegistrationTests extends BaseTest {

    @DataProvider(name = "registrationData")
    public Object[][] getRegistrationData() throws Exception {
        return ExcelUtils.getTestData("test-data/testData.xlsx", "RegistrationData");
    }

    @Test(dataProvider = "registrationData")
    @Story("Register a new user account")
    @Description("Reads registration data from Excel and asserts the correct outcome per testType")
    public void testRegistration(String testType,
                                 String firstName, String lastName,
                                 String emailPrefix,
                                 String telephone,
                                 String password, String confirmPassword,
                                 String expected) {

        HomePage homePage = new HomePage(driver);
        homePage.goToRegister();

        RegisterPage registerPage = new RegisterPage(driver);

        if ("validReg".equalsIgnoreCase(testType)) {
            testValidRegistration(homePage, registerPage,
                    firstName, lastName, emailPrefix, telephone, password, confirmPassword);

        } else if ("missingFields".equalsIgnoreCase(testType)) {
            testMissingFieldsRegistration(registerPage, firstName, lastName);

        } else if ("shortPassword".equalsIgnoreCase(testType)) {
            testShortPasswordRegistration(registerPage,
                    firstName, lastName, emailPrefix, telephone, password, confirmPassword);
        }
    }

    // ── Test 1: Registration without errors ───────────────────────────────────

    @Story("Test 1 – Successful registration")
    private void testValidRegistration(HomePage homePage, RegisterPage registerPage,
                                       String firstName, String lastName,
                                       String emailPrefix, String telephone,
                                       String password, String confirmPassword) {

        // Build unique email so repeat runs never hit "already registered"
        String uniqueEmail = emailPrefix + System.currentTimeMillis() + "@test.com";

        registerPage.enterFirstName(firstName);
        registerPage.enterLastName(lastName);
        registerPage.enterEmail(uniqueEmail);
        registerPage.enterTelephone(telephone);
        registerPage.enterPassword(password);
        registerPage.confirmPassword(confirmPassword);
        registerPage.acceptPrivacyPolicy();
        registerPage.clickContinue();

        AccountPage accountPage = new AccountPage(driver);

        // Step 5: "Your Account Has Been Created!" message
        Assert.assertTrue(
                accountPage.isRegistrationSuccessful(),
                "Registration success message not found"
        );

        // Step 6: LogOut must appear in My Account menu
        Assert.assertTrue(
                accountPage.isLogoutAvailable(),
                "Logout should be visible in My Account menu after successful registration"
        );

        // Step 7: Log out
        homePage.logout();
    }

    // ── Test 2a: Registration with missing required fields ────────────────────

    @Story("Test 2a – Registration with missing fields shows validation errors")
    private void testMissingFieldsRegistration(RegisterPage registerPage,
                                               String firstName, String lastName) {

        // Fill only First Name and Last Name, leave everything else empty
        registerPage.enterFirstName(firstName);
        registerPage.enterLastName(lastName);
        registerPage.clickContinue();

        // Required-field errors must appear
        Assert.assertTrue(
                registerPage.hasRequiredFieldErrors(),
                "Validation errors should appear for missing required fields"
        );
    }

    // ── Test 2b: Registration with short password ─────────────────────────────

    @Story("Test 2b – Short password shows password-length error")
    private void testShortPasswordRegistration(RegisterPage registerPage,
                                               String firstName, String lastName,
                                               String emailPrefix, String telephone,
                                               String password, String confirmPassword) {

        String uniqueEmail = emailPrefix + System.currentTimeMillis() + "@test.com";

        registerPage.enterFirstName(firstName);
        registerPage.enterLastName(lastName);
        registerPage.enterEmail(uniqueEmail);
        registerPage.enterTelephone(telephone);
        registerPage.enterPassword(password);           // e.g. "ab" (only 2 chars)
        registerPage.confirmPassword(confirmPassword);
        registerPage.acceptPrivacyPolicy();
        registerPage.clickContinue();

        Assert.assertTrue(
                registerPage.hasPasswordLengthError(),
                "Expected 'Password must be between 4 and 20 characters' error"
        );
    }
}
