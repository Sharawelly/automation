package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.Allure;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CategoryPage;
import pages.HomePage;
import pages.LoginPage;
import pages.ProductPage;

/**
 * Test 10 – Add Items to Shopping Cart
 *
 * Steps:
 *  1.  Login with valid credentials
 *  2.  Click on "Tablets"
 *  3.  Add "Samsung Galaxy Tab 10.1" to the cart
 *  4.  Verify success message contains the product name
 *  5.  Open shopping cart – verify Samsung Galaxy Tab 10.1 is present with a price
 *  6.  Navigate to Laptops & Notebooks
 *  7.  Open "HP LP3065" product page; set delivery date; add to cart;
 *       verify success message
 *  8.  Open shopping cart – verify HP LP3065 is present and delivery date is shown
 *  9.  Verify cart Total equals the sum of individual item totals
 *  10. Logout
 */
@Feature("Shopping Cart")
public class ShoppingCartTests extends BaseTest {

    private static final String TABLET_NAME   = "Samsung Galaxy Tab 10.1";
    private static final String LAPTOP_NAME   = "HP LP3065";
    private static final String DELIVERY_DATE = "2026-11-26";

    @Test
    @Story("Test 10 – Add items to cart and verify totals")
    @Description("Adds Samsung Galaxy Tab 10.1 and HP LP3065 (with delivery date) to the cart, verifies each item appears in the cart, and checks the grand total equals the sum of item totals")
    public void testAddItemsToCart() {

        HomePage homePage      = new HomePage(driver);
        LoginPage loginPage    = new LoginPage(driver);
        CategoryPage catPage   = new CategoryPage(driver);
        CartPage cartPage      = new CartPage(driver);
        ProductPage productPage = new ProductPage(driver);

        // Step 1 – Login
        homePage.goToLogin();
        loginPage.login(config.get("valid.email"), config.get("valid.password"));
        Assert.assertTrue(loginPage.isLoggedIn(), "Login failed");

        // Step 2 – Navigate to Tablets
        homePage.goToTablets();

        // Step 3 – Add Samsung Galaxy Tab 10.1 to cart from the category listing
        String tabletMsg = catPage.addProductToCartByName(TABLET_NAME);

        // Step 4 – Verify success message mentions the product
        Assert.assertTrue(tabletMsg.contains(TABLET_NAME),
                "Success message should mention '" + TABLET_NAME + "' but was: " + tabletMsg);

        // Step 5 – Open cart and verify tablet is present with a non-empty price
        cartPage.open(config.get("url"));
        Assert.assertTrue(cartPage.containsProduct(TABLET_NAME),
                "Cart should contain '" + TABLET_NAME + "' after adding it");
        
        if (cartPage.isProductOutOfStock(TABLET_NAME)) {
            Allure.step("⚠️ WARNING: Product '" + TABLET_NAME + "' is marked as out of stock (***) in the cart.");
        }
        String tabletPrice = cartPage.getUnitPriceOf(TABLET_NAME);
        Assert.assertFalse(tabletPrice.isEmpty(),
                "Unit price for '" + TABLET_NAME + "' should not be empty in cart");

        // Step 6 – Navigate to Laptops & Notebooks
        homePage.goToLaptopsAll();

        // Step 7 – Click HP LP3065, set delivery date, add to cart
        catPage.clickProduct(LAPTOP_NAME);
        productPage.setDeliveryDate(DELIVERY_DATE);
        productPage.addToCart();
        String laptopMsg = productPage.getSuccessMessage();
        Assert.assertTrue(laptopMsg.contains(LAPTOP_NAME),
                "Success message should mention '" + LAPTOP_NAME + "' but was: " + laptopMsg);

        // Step 8 – Open cart and verify HP LP3065 is present with its delivery date
        cartPage.open(config.get("url"));
        Assert.assertTrue(cartPage.containsProduct(LAPTOP_NAME),
                "Cart should contain '" + LAPTOP_NAME + "'");
                
        if (cartPage.isProductOutOfStock(LAPTOP_NAME)) {
            Allure.step("⚠️ WARNING: Product '" + LAPTOP_NAME + "' is marked as out of stock (***) in the cart.");
        }
        Assert.assertTrue(cartPage.productHasOption(LAPTOP_NAME, DELIVERY_DATE),
                "Cart should show delivery date '" + DELIVERY_DATE + "' for '" + LAPTOP_NAME + "'");

        // Step 9 – Verify grand total equals the sum of individual item totals
        double sumOfItems = cartPage.getSumOfItemTotals();
        double grandTotal = cartPage.getTotalAsDouble();
        Assert.assertEquals(grandTotal, sumOfItems, 0.01,
                "Cart grand total (" + grandTotal + ") should equal sum of item totals (" + sumOfItems + ")");

        // Step 10 – Logout
        homePage.logout();
    }
}
