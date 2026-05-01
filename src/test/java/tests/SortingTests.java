package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CategoryPage;
import pages.HomePage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SortingTests extends BaseTest {

    @Test
    @Description("Verify that products can be sorted by name (A - Z)")
    public void testSortByNameAZ() {
        HomePage homePage = new HomePage(driver);
        CategoryPage categoryPage = new CategoryPage(driver);

        homePage.goToPhones();
        
        categoryPage.selectSortOption("Name (A - Z)");

        List<String> productNames = categoryPage.getProductNames();
        List<String> sortedNames = new ArrayList<>(productNames);
        sortedNames.sort(String.CASE_INSENSITIVE_ORDER);

        Assert.assertEquals(productNames, sortedNames, "Products are not sorted correctly by name (A-Z)");
    }

    @Test
    @Description("Verify that products can be sorted by name (Z - A)")
    public void testSortByNameZA() {
        HomePage homePage = new HomePage(driver);
        CategoryPage categoryPage = new CategoryPage(driver);

        homePage.goToPhones();
        
        categoryPage.selectSortOption("Name (Z - A)");

        List<String> productNames = categoryPage.getProductNames();
        List<String> sortedNames = new ArrayList<>(productNames);
        sortedNames.sort(String.CASE_INSENSITIVE_ORDER.reversed());

        Assert.assertEquals(productNames, sortedNames, "Products are not sorted correctly by name (Z-A)");
    }
}
