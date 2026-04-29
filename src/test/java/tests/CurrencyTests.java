package tests;

import base.BaseTest;
import configuration.ExcelUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CategoryPage;
import pages.HomePage;
import pages.LoginPage;

/**
 * Test 5 – Change Currency
 *
 * Steps:
 *  1. Login with valid credentials
 *  2. Go to Desktops → Show All Desktops
 *  3. Verify default prices show "$"
 *  4. Change currency to € Euro
 *  5. Verify prices now show "€"
 *  6. Logout
 *
 * Data source: test-data/testData.xlsx  →  sheet "CurrencyData"
 * Columns: currencyCode | currencyName | expectedSymbol
 */
@Feature("Currency")
public class CurrencyTests extends BaseTest {

    @DataProvider(name = "currencyData")
    public Object[][] getCurrencyData() throws Exception {
        return ExcelUtils.getTestData("test-data/testData.xlsx", "CurrencyData");
    }

    @Test(dataProvider = "currencyData")
    @Story("Test 5 – Change currency and verify prices update")
    @Description("Logs in, navigates to Desktops, switches currency, and verifies price symbols change")
    public void testChangeCurrency(String currencyCode, String currencyName, String expectedSymbol) {

        // Step 1 – Login
        HomePage homePage = new HomePage(driver);
        homePage.goToLogin();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.get("valid.email"), config.get("valid.password"));
        Assert.assertTrue(loginPage.isLoggedIn(), "Login failed – cannot run currency test");

        // Step 2 – Go to Desktops → Show All Desktops
        homePage.goToDesktopsAll();

        CategoryPage categoryPage = new CategoryPage(driver);

        // Step 3 – Prices default to "$"
        Assert.assertTrue(
                categoryPage.pricesContainSymbol("$"),
                "Default prices should show USD ($) symbol"
        );

        // Step 4 – Change currency to the one from Excel (e.g. EUR → €)
        homePage.changeCurrency(currencyCode);

        // Step 5 – Prices must now show the expected symbol (e.g. "€")
        Assert.assertTrue(
                categoryPage.pricesContainSymbol(expectedSymbol),
                "Prices should show '" + expectedSymbol + "' after switching to " + currencyName
        );

        // Step 6 – Logout
        homePage.logout();
    }
}
