package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CategoryPage;
import pages.HomePage;
import pages.LoginPage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Test 7 – Sort by Name
 *
 * Steps:
 *  1. Login with valid credentials
 *  2. Click on "Phones & PDAs"
 *  3. Sort by Name "A - Z"
 *  4. Verify items are sorted alphabetically ascending
 *  5. Sort by Name "Z - A"
 *  6. Verify items are sorted alphabetically descending
 *  7. Logout
 */
@Feature("Sort")
public class SortTests extends BaseTest {

    @Test
    @Story("Test 7 – Sort by name A-Z and Z-A")
    @Description("Logs in, navigates to Phones & PDAs, sorts by name A-Z then Z-A, verifies alphabetical order, logs out")
    public void testSortByName() {

        // Step 1 – Login
        HomePage homePage = new HomePage(driver);
        homePage.goToLogin();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.get("valid.email"), config.get("valid.password"));
        Assert.assertTrue(loginPage.isLoggedIn(), "Login failed – cannot run sort test");

        // Step 2 – Navigate to Phones & PDAs
        homePage.goToPhonesAndPDAs();

        CategoryPage categoryPage = new CategoryPage(driver);

        // Step 3 – Sort by Name A-Z
        categoryPage.selectSortBy("Name (A - Z)");

        // Step 4 – Verify items are sorted alphabetically ascending
        List<String> namesAZ = categoryPage.getProductNames();
        List<String> expectedAZ = new ArrayList<>(namesAZ);
        expectedAZ.sort(String.CASE_INSENSITIVE_ORDER);
        Assert.assertEquals(namesAZ, expectedAZ,
                "Products should be sorted alphabetically A-Z but were: " + namesAZ);

        // Step 5 – Sort by Name Z-A
        categoryPage.selectSortBy("Name (Z - A)");

        // Step 6 – Verify items are sorted alphabetically descending
        List<String> namesZA = categoryPage.getProductNames();
        List<String> expectedZA = new ArrayList<>(namesZA);
        expectedZA.sort(Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        Assert.assertEquals(namesZA, expectedZA,
                "Products should be sorted alphabetically Z-A but were: " + namesZA);

        // Step 7 – Logout
        homePage.logout();
    }
}
