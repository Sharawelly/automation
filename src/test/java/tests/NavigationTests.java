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
 * Test 6 – Check Breadcrumb and Left Side Menu
 *
 * Steps:
 *  1. Login with valid credentials
 *  2. Click on "Tablets" in the navigation
 *  3. Verify the last breadcrumb item is "Tablets"
 *  4. Verify "Tablets" is highlighted in the left side menu
 *  5. Logout
 *
 * Data source: test-data/testData.xlsx  →  sheet "NavigationData"
 * Columns: category | expectedBreadcrumb
 */
@Feature("Navigation")
public class NavigationTests extends BaseTest {

    @DataProvider(name = "navigationData")
    public Object[][] getNavigationData() throws Exception {
        return ExcelUtils.getTestData("test-data/testData.xlsx", "NavigationData");
    }

    @Test(dataProvider = "navigationData")
    @Story("Test 6 – Breadcrumb and left side menu highlight")
    @Description("Logs in, navigates to a category, and checks breadcrumb + active left menu item")
    public void testBreadcrumbAndLeftMenu(String category, String expectedBreadcrumb) {

        // Step 1 – Login
        HomePage homePage = new HomePage(driver);
        homePage.goToLogin();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.get("valid.email"), config.get("valid.password"));
        Assert.assertTrue(loginPage.isLoggedIn(), "Login failed – cannot run navigation test");

        // Step 2 – Click on the category (e.g. "Tablets")
        if ("Tablets".equalsIgnoreCase(category)) {
            homePage.goToTablets();
        }

        CategoryPage categoryPage = new CategoryPage(driver);

        // Step 3 – Last breadcrumb must be the category name
        String actualBreadcrumb = categoryPage.getLastBreadcrumbText();
        Assert.assertEquals(
                actualBreadcrumb, expectedBreadcrumb,
                "Breadcrumb last item mismatch"
        );

        // Step 4 – Category must be highlighted in the left side menu
        Assert.assertTrue(
                categoryPage.isLeftMenuItemActive(category),
                "'" + category + "' should be highlighted in the left side menu"
        );

        // Step 5 – Logout
        homePage.logout();
    }
}
