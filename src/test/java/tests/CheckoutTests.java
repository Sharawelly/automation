package tests;

import base.BaseTest;
import configuration.ExcelUtils;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import java.util.UUID;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CategoryPage;
import pages.CheckoutPage;
import pages.HomePage;
import pages.LoginPage;
import pages.ProductPage;

import java.util.List;
import java.util.Map;

/**
 * Test 11 – Normal Checkout Process and Confirm Order
 *
 * All test data is loaded from   test-data/testData.xlsx  →  sheet "CheckoutData".
 * Run utils.TestDataCreator.main() once to (re)generate the Excel file.
 *
 * Steps:
 *  1.  Login with valid credentials
 *  2.  Go to MP3 Players → Show All MP3 Players
 *  3.  Add the primary product (productName) to cart
 *  4.  Verify success message contains the product name
 *  5.  Open mini-cart – verify product name and price are shown
 *  6.  Click "View Cart" – verify product appears in the full cart
 *  [Before step 7] If the product shows *** (out of stock) in the cart,
 *      log an Allure warning, remove it, and add the fallback product instead
 *  7.  Click "Checkout"
 *  8.  Select New Address and fill billing details
 *  9.  Verify billing Address 1 field is filled with the new address
 *  10. Click Continue on Billing; Shipping Address section opens
 *  11. Verify new address in Shipping dropdown; select it and click Continue
 *  12. Delivery Method section opens
 *  13. Add a comment and click Continue
 *  14a. Click Continue WITHOUT checking Terms & Conditions
 *  14b. Verify "Warning: You must agree to the Terms & Conditions!" appears
 *  14c. Check Terms & Conditions and click Continue
 *  15. Confirm Order shows product with the same price as in the cart
 *  16. Total includes the Flat Shipping Rate line
 *  17. Click "Confirm Order"
 *  18. "Your order has been placed!" displayed; cart shows 0 items
 *  19. Logout
 */
@Feature("Checkout")
public class CheckoutTests extends BaseTest {

    private static final String EXCEL_FILE  = "test-data/testData.xlsx";
    private static final String EXCEL_SHEET = "CheckoutData";

    @Test
    @Story("Test 11 – Normal Checkout and Confirm Order")
    @Description("Reads all test data from CheckoutData sheet. Adds the primary product via MP3 Players; "
            + "if it is out of stock (***) in the cart, logs an Allure warning and substitutes the "
            + "fallback product. Completes all 19 steps including T&C warning validation and order confirmation.")
    public void testNormalCheckoutAndConfirmOrder() throws Exception {

        // ── Load test data from Excel ─────────────────────────────────────────
        Map<String, String> data = ExcelUtils.getDataAsMap(EXCEL_FILE, EXCEL_SHEET);

        String productName     = data.get("productName");
        String fallbackProduct = data.get("fallbackProduct");
        String firstName       = data.get("firstName");
        String lastName        = data.get("lastName");
        String address1        = data.get("address1");
        String city            = data.get("city");
        String postCode        = data.get("postCode");
        String country         = data.get("country");
        String region          = data.get("region");
        String deliveryComment = data.get("deliveryComment");
        String tcWarning       = data.get("tcWarning");

        // ── Page objects ──────────────────────────────────────────────────────
        HomePage homePage     = new HomePage(driver);
        LoginPage loginPage   = new LoginPage(driver);
        CategoryPage catPage  = new CategoryPage(driver);
        CartPage cartPage     = new CartPage(driver);
        CheckoutPage checkout = new CheckoutPage(driver);

        // Step 1 – Login
        homePage.goToLogin();
        loginPage.login(config.get("valid.email"), config.get("valid.password"));
        Assert.assertTrue(loginPage.isLoggedIn(), "Login failed");

        // Clear any leftover cart items from previous runs
        cartPage.clearCart();

        // Step 2 – Navigate to MP3 Players → Show All MP3 Players
        homePage.goToMP3PlayersAll();

        // Step 3 – Add primary product to cart
        String successMsg = catPage.addProductToCartByName(productName);

        // Step 4 – Verify success message contains the product name
        Assert.assertTrue(successMsg.contains(productName),
                "Success message should mention '" + productName + "' but was: " + successMsg);

        // Step 5 – Open mini-cart; verify product name and price are shown
        homePage.openMiniCart();
        List<String> miniCartNames = homePage.getMiniCartProductNames();
        Assert.assertTrue(
                miniCartNames.stream().anyMatch(n -> n.toLowerCase().contains(productName.toLowerCase())),
                "Mini-cart should show '" + productName + "' but found: " + miniCartNames);
        String miniCartPrice = homePage.getMiniCartPriceText(productName);
        Assert.assertFalse(miniCartPrice.isEmpty(),
                "Mini-cart should display a price for '" + productName + "'");

        // Step 6 – Click "View Cart"; verify product appears in the full cart
        homePage.clickViewCart();
        Assert.assertTrue(cartPage.containsProduct(productName),
                "Full cart should contain '" + productName + "'");

        // ── Before Step 7: remove any product marked as out of stock (***) ──
        String activeProduct = productName;
        if (cartPage.isProductOutOfStock(productName)) {
            String warnUuid = UUID.randomUUID().toString();
            Allure.getLifecycle().startStep(warnUuid, new StepResult()
                    .setName("⚠ WARNING: '" + productName + "' is out of stock (*** in cart). "
                            + "Removing it and substituting with fallback product '" + fallbackProduct + "'.")
                    .setStatus(Status.BROKEN));
            Allure.getLifecycle().stopStep(warnUuid);

            cartPage.removeProduct(productName);
            homePage.searchFor(fallbackProduct);
            catPage.clickProduct(fallbackProduct);
            ProductPage productPage = new ProductPage(driver);
            productPage.addToCart();
            homePage.openMiniCart();
            homePage.clickViewCart();
            activeProduct = fallbackProduct;
            Assert.assertTrue(cartPage.containsProduct(activeProduct),
                    "Cart should contain '" + activeProduct + "' after substitution");
        }

        String cartUnitPrice = cartPage.getUnitPriceOf(activeProduct);
        Assert.assertFalse(cartUnitPrice.isEmpty(),
                "Cart unit price for '" + activeProduct + "' should not be empty");

        // Step 7 – Click Checkout
        cartPage.clickCheckout();

        // Step 8 – Select New Address and fill billing details
        checkout.selectNewBillingAddress();
        checkout.fillBillingAddress(firstName, lastName, address1, city, postCode, country, region);

        // Step 9 – Verify billing Address 1 field is populated with the new address
        Assert.assertEquals(checkout.getBillingAddress1Value(), address1,
                "Billing Address 1 field should contain '" + address1 + "'");

        // Step 10 – Click Continue on Billing; Shipping Address section opens
        checkout.clickBillingContinue();

        // Step 11 – Shipping: verify new address in dropdown, select it, click Continue
        List<String> shippingOptions = checkout.getShippingAddressOptions();
        Assert.assertFalse(shippingOptions.isEmpty(),
                "Shipping address dropdown should have at least one option after new address was added");
        Assert.assertTrue(shippingOptions.stream().anyMatch(opt -> opt.contains(address1)),
                "Shipping dropdown should contain '" + address1 + "' but options were: " + shippingOptions);
        checkout.selectShippingAddressContaining(address1);
        checkout.clickShippingContinue();

        // Steps 12 & 13 – Delivery Method: add comment and click Continue
        checkout.addDeliveryComment(deliveryComment);
        checkout.clickDeliveryMethodContinue();

        // Step 14a – Click Continue WITHOUT checking Terms & Conditions
        checkout.clickPaymentContinueWithoutTerms();

        // Step 14b – Verify "Warning: You must agree to the Terms & Conditions!" warning appears
        String warningText = checkout.getPaymentWarningText();
        Assert.assertTrue(warningText.contains(tcWarning),
                "Expected T&C warning containing '" + tcWarning + "' but got: '" + warningText + "'");

        // Step 14c – Check Terms & Conditions and click Continue
        checkout.agreeToTerms();
        checkout.clickPaymentContinue();

        // Step 15 – Confirm Order: product name and price must match the cart
        final String expectedProduct = activeProduct;
        List<String> confirmNames  = checkout.getConfirmProductNames();
        List<String> confirmPrices = checkout.getConfirmUnitPrices();
        Assert.assertTrue(
                confirmNames.stream().anyMatch(n -> n.toLowerCase().contains(expectedProduct.toLowerCase())),
                "Confirm Order should list '" + expectedProduct + "' but found: " + confirmNames);
        Assert.assertTrue(
                confirmPrices.stream().anyMatch(p -> p.equals(cartUnitPrice)),
                "Confirm Order price should match cart price '" + cartUnitPrice
                        + "' but found: " + confirmPrices);

        // Step 16 – Total includes the Flat Shipping Rate line
        Assert.assertTrue(checkout.hasFlatShippingRate(),
                "Confirm Order totals should include a 'Flat Shipping Rate' line");
        String confirmTotal = checkout.getConfirmTotal();
        Assert.assertFalse(confirmTotal.isEmpty(), "Confirm Order grand total should not be empty");

        // Step 17 – Click Confirm Order
        checkout.clickConfirmOrder();

        // Step 18 – "Your order has been placed!" displayed; cart shows 0 items
        Assert.assertTrue(checkout.isOrderPlaced(),
                "Expected 'Your order has been placed!' message after confirming the order");
        String cartSummary = homePage.getCartSummaryText();
        Assert.assertTrue(cartSummary.contains("0 item"),
                "Cart should show 0 items after the order is placed, but was: " + cartSummary);

        // Step 19 – Logout
        homePage.logout();
    }
}
