package tests;

import base.BaseTest;
import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CategoryPage;
import pages.CheckoutPage;
import pages.HomePage;

public class CheckoutTests extends BaseTest {

    @Test
    @Description("Complete checkout as a guest with iPod Shuffle")
    public void testGuestCheckout() {
        HomePage homePage = new HomePage(driver);
        CategoryPage categoryPage = new CategoryPage(driver);
        CartPage cartPage = new CartPage(driver);
        CheckoutPage checkoutPage = new CheckoutPage(driver);

        // 1-6: MP3 Players -> Show All -> Add iPod Shuffle
        homePage.goToMP3PlayersAll();
        categoryPage.addProductToCart("iPod Shuffle");
        
        // 7-8: Go to cart and then checkout
        categoryPage.goToCart();
        cartPage.proceedToCheckout();

        // 9-14: Complete checkout steps as guest
        checkoutPage.selectGuestCheckout();
        checkoutPage.fillBillingDetails(
            "John", "Doe", "john.doe@example.com", "0123456789",
            "123 Street", "Cairo", "12345"
        );
        checkoutPage.completeCheckoutSteps();

        // 15-18: Verify success
        String successMsg = checkoutPage.getOrderSuccessMessage();
        Assert.assertEquals(successMsg, "Your order has been placed!", "Order was not placed successfully.");
    }
}
