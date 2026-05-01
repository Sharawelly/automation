package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.SearchPage;

import java.util.List;

public class SearchTests extends BaseTest {

    @Test
    @Description("Verify basic search by product name 'Mac'")
    public void testBasicSearch() {
        HomePage homePage = new HomePage(driver);
        SearchPage searchPage = new SearchPage(driver);

        String searchTerm = "Mac";
        homePage.performSearch(searchTerm);

        List<String> results = searchPage.getSearchResultNames();
        Assert.assertFalse(results.isEmpty(), "No search results found for: " + searchTerm);
        for (String name : results) {
            Assert.assertTrue(name.toLowerCase().contains(searchTerm.toLowerCase()), 
                "Result '" + name + "' does not contain search term: " + searchTerm);
        }
    }

    @Test
    @Description("Verify search in subcategories for 'Apple Cinema 30'")
    public void testSearchInSubcategories() {
        HomePage homePage = new HomePage(driver);
        SearchPage searchPage = new SearchPage(driver);

        // Step 1-3: Search "Apple"
        homePage.performSearch("Apple");
        
        // Step 4-7: Choose "Components" and check subcategories
        searchPage.filterByCategory("Components");

        List<String> results = searchPage.getSearchResultNames();
        Assert.assertTrue(results.stream().anyMatch(n -> n.contains("Apple Cinema 30")), 
            "Expected product 'Apple Cinema 30' not found in filtered results.");
    }
}
