package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import pages.SearchPage;

import java.util.List;

/**
 * Test 8 – Search by Name
 * Test 9 – Search in Subcategories
 *
 * Test 8 Steps:
 *  1. Login with valid credentials
 *  2. Enter a keyword in the search input (e.g. "Mac")
 *  3. Click "Search"
 *  4. Verify all displayed product names contain the search keyword
 *  5. Logout
 *
 * Test 9 Steps:
 *  1. Login with valid credentials
 *  2. Click on "Search" icon
 *  3. Enter "Apple" in Search Keyword
 *  4. Choose "Components" category
 *  5. Click Search – verify no products found
 *  6. Check "Search in subcategories"
 *  7. Click Search – verify "Apple Cinema 30" is displayed
 *  8. Logout
 */
@Feature("Search")
public class SearchTests extends BaseTest {

    @DataProvider(name = "searchData")
    public Object[][] getSearchData() {
        return new Object[][] {
            { "Mac" }
        };
    }

    @Test(dataProvider = "searchData")
    @Story("Test 8 – Search by name and verify results")
    @Description("Logs in, searches for a keyword, verifies all result product names contain that keyword, logs out")
    public void testSearchByName(String keyword) {

        // Step 1 – Login
        HomePage homePage = new HomePage(driver);
        homePage.goToLogin();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.get("valid.email"), config.get("valid.password"));
        Assert.assertTrue(loginPage.isLoggedIn(), "Login failed – cannot run search test");

        // Step 2 & 3 – Enter keyword and click Search
        homePage.searchFor(keyword);

        // Step 4 – All displayed product names must contain the keyword
        SearchPage searchPage = new SearchPage(driver);
        List<String> results = searchPage.getProductNames();

        Assert.assertFalse(results.isEmpty(),
                "Search for '" + keyword + "' returned no results");

        for (String name : results) {
            Assert.assertTrue(
                    name.toLowerCase().contains(keyword.toLowerCase()),
                    "Product '" + name + "' does not contain search keyword '" + keyword + "'"
            );
        }

        // Step 5 – Logout
        homePage.logout();
    }

    @Test
    @Story("Test 9 – Search in subcategories")
    @Description("Logs in, searches 'Apple' in Components, confirms no results, enables subcategory search, confirms 'Apple Cinema 30' appears, logs out")
    public void testSearchInSubcategories() {

        // Step 1 – Login
        HomePage homePage = new HomePage(driver);
        homePage.goToLogin();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(config.get("valid.email"), config.get("valid.password"));
        Assert.assertTrue(loginPage.isLoggedIn(), "Login failed – cannot run subcategory search test");

        // Step 2 – Click on Search icon (opens search page)
        homePage.goToSearchPage(config.get("url"));

        SearchPage searchPage = new SearchPage(driver);

        // Step 3 – Enter "Apple" as search keyword
        searchPage.enterKeyword("Apple");

        // Step 4 – Choose "Components" category
        searchPage.selectCategory("Components");

        // Step 5 – Search and verify no products found
        searchPage.clickSearch();
        Assert.assertTrue(searchPage.isNoResultsDisplayed(),
                "Expected no results when searching 'Apple' in 'Components' without subcategories");

        // Step 6 – Check "Search in subcategories"
        searchPage.checkSearchInSubcategories();

        // Step 7 – Search again and verify "Apple Cinema 30" is displayed
        searchPage.clickSearch();
        List<String> subcatResults = searchPage.getProductNames();
        Assert.assertTrue(
                subcatResults.stream().anyMatch(n -> n.toLowerCase().contains("apple cinema 30")),
                "'Apple Cinema 30' should appear in results but found: " + subcatResults);

        // Step 8 – Logout
        homePage.logout();
    }
}
