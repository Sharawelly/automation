package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CategoryPage;
import pages.HomePage;
import pages.CartPage;

public class CartTests extends BaseTest {

    @Test
    @Description("Add Samsung Tab and HP Laptop to cart with delivery date change")
    public void testAddMultipleProductsToCart() {
        HomePage homePage = new HomePage(driver);
        CategoryPage categoryPage = new CategoryPage(driver);
        CartPage cartPage = new CartPage(driver);

        // 1-5: Tablets -> Samsung Galaxy Tab 10.1
        homePage.goToTablets();
        categoryPage.addProductToCart("Samsung Galaxy Tab 10.1");
        Assert.assertTrue(categoryPage.getSuccessMessage().contains("Samsung Galaxy Tab 10.1"), "Samsung Tab not added to cart");

        // 6-7: Laptops -> HP LP3065 (with delivery date)
        homePage.goToLaptopsAll();
        // Clicking HP LP3065 specifically to get to the options page
        driver.findElement(org.openqa.selenium.By.linkText("HP LP3065")).click();
        categoryPage.setDeliveryDateAndAddToCart("2024-12-31");
        
        Assert.assertTrue(categoryPage.getSuccessMessage().contains("HP LP3065"), "HP Laptop not added to cart");

        // 8-9: Open cart and check
        categoryPage.goToCart();
        Assert.assertFalse(cartPage.isCartEmpty(), "Cart should not be empty");
    }

    @Test
    @Description("Add item to comparison and navigate to comparison page")
    public void testProductComparison() {
        HomePage homePage = new HomePage(driver);
        CategoryPage categoryPage = new CategoryPage(driver);

        homePage.goToTablets();
        categoryPage.addProductToCompare("Samsung Galaxy Tab 10.1");

        String successMsg = categoryPage.getSuccessMessage();
        Assert.assertTrue(successMsg.contains("Success"), "Comparison success message not found.");
        
        categoryPage.goToComparison();
        Assert.assertTrue(driver.getTitle().contains("Product Comparison"), "Did not navigate to Comparison page.");
    }
}
