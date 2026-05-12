package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Covers all five accordion steps of the OpenCart checkout page
 * (for a logged-in user):
 *   1. Billing Address
 *   2. Shipping Address
 *   3. Delivery Method
 *   4. Payment Method
 *   5. Confirm Order
 * and the final order-success page.
 */
public class CheckoutPage {

    private final WebDriver driver;

    // ── Step 1 – Billing Address ──────────────────────────────────────────────
    private final By billingNewRadio  = By.xpath("//input[@name='payment_address'][@value='new']");
    private final By billingFirstName = By.id("input-payment-firstname");
    private final By billingLastName  = By.id("input-payment-lastname");
    private final By billingAddress1  = By.id("input-payment-address-1");
    private final By billingCity      = By.id("input-payment-city");
    private final By billingPostCode  = By.id("input-payment-postcode");
    private final By billingCountry   = By.id("input-payment-country");
    private final By billingZone      = By.id("input-payment-zone");
    private final By billingContinue  = By.id("button-payment-address");

    // ── Step 2 – Shipping Address ─────────────────────────────────────────────
    private final By shippingSection       = By.id("collapse-shipping-address");
    private final By shippingAddrDropdown  = By.cssSelector("#collapse-shipping-address select[name='address_id']");
    private final By shippingContinue      = By.id("button-shipping-address");

    // ── Step 3 – Delivery Method ──────────────────────────────────────────────
    private final By deliverySection   = By.id("collapse-shipping-method");
    private final By deliveryComment   = By.cssSelector("#collapse-shipping-method textarea[name='comment']");
    private final By deliveryContinue  = By.id("button-shipping-method");

    // ── Step 4 – Payment Method ───────────────────────────────────────────────
    private final By paymentSection    = By.id("collapse-payment-method");
    private final By termsCheckbox     = By.name("agree");
    private final By paymentContinue   = By.id("button-payment-method");

    // ── Step 5 – Confirm Order ────────────────────────────────────────────────
    private final By confirmSection    = By.id("collapse-checkout-confirm");
    private final By confirmProdNames  = By.cssSelector("#collapse-checkout-confirm tbody tr td:first-child a");
    private final By confirmUnitPrices = By.cssSelector("#collapse-checkout-confirm tbody tr td:nth-child(4)");
    private final By confirmTfootRows  = By.cssSelector("#collapse-checkout-confirm tfoot tr");
    private final By confirmBtn        = By.id("button-confirm");

    // ── Success page ──────────────────────────────────────────────────────────
    private final By successHeading    = By.xpath("//div[@id='content']/h1");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Billing ───────────────────────────────────────────────────────────────

    @Step("Select 'New Address' in billing section")
    public void selectNewBillingAddress() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Confirm we are on the checkout page before interacting
        wait.until(ExpectedConditions.presenceOfElementLocated(billingContinue));

        // Click "New Address" radio if it exists (only present when user has saved addresses)
        try {
            WebElement radio = driver.findElement(billingNewRadio);
            if (!radio.isSelected()) {
                // Set checked + fire jQuery change so OpenCart's handler reveals the form
                js.executeScript(
                    "arguments[0].checked = true;" +
                    "if (typeof $ !== 'undefined') { $(arguments[0]).trigger('change'); }" +
                    "else { arguments[0].click(); }",
                    radio);
            }
        } catch (Exception ignored) {
            // Radio absent means no saved addresses; form fields are already visible
        }

        // Force #payment-new fully open regardless of jQuery animation state
        js.executeScript(
            "var n = document.getElementById('payment-new');" +
            "if (n) {" +
            "  n.style.display = 'block';" +
            "  n.style.visibility = 'visible';" +
            "  n.style.height = 'auto';" +
            "  n.style.overflow = 'visible';" +
            "}");

        wait.until(ExpectedConditions.visibilityOfElementLocated(billingFirstName));
    }

    @Step("Fill billing address form")
    public void fillBillingAddress(String firstName, String lastName, String address1,
                                   String city, String postCode, String country, String region) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        fillField(billingFirstName, firstName);
        fillField(billingLastName, lastName);
        fillField(billingAddress1, address1);
        fillField(billingCity, city);
        fillField(billingPostCode, postCode);

        // Select country; also fire jQuery change so OpenCart's AJAX zone-loader triggers
        // even if the dropdown was already at this value
        WebElement countryEl = wait.until(ExpectedConditions.elementToBeClickable(billingCountry));
        new Select(countryEl).selectByVisibleText(country);
        js.executeScript("$(arguments[0]).trigger('change');", countryEl);

        // Wait until the exact zone/region text is present in the dropdown options
        // (avoids the race where stale options from a previous country satisfy size > 1)
        wait.until(d -> {
            try {
                for (WebElement opt : d.findElement(billingZone).findElements(By.tagName("option"))) {
                    if (opt.getText().trim().equalsIgnoreCase(region)) return true;
                }
                return false;
            } catch (Exception e) {
                return false;
            }
        });

        new Select(driver.findElement(billingZone)).selectByVisibleText(region);
    }

    @Step("Get current value of billing Address 1 field")
    public String getBillingAddress1Value() {
        return driver.findElement(billingAddress1).getAttribute("value");
    }

    @Step("Click Continue on Billing Address")
    public void clickBillingContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(billingContinue)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(shippingSection));
    }

    // ── Shipping Address ──────────────────────────────────────────────────────

    @Step("Get shipping address dropdown options")
    public List<String> getShippingAddressOptions() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<String> options = new ArrayList<>();
        try {
            Select select = new Select(
                    wait.until(ExpectedConditions.presenceOfElementLocated(shippingAddrDropdown)));
            for (WebElement opt : select.getOptions()) {
                options.add(opt.getText().trim());
            }
        } catch (Exception ignored) {}
        return options;
    }

    @Step("Click Continue on Shipping Address")
    public void clickShippingContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(shippingContinue)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(deliverySection));
    }

    // ── Delivery Method ───────────────────────────────────────────────────────

    @Step("Add delivery comment: {comment}")
    public void addDeliveryComment(String comment) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement area = wait.until(ExpectedConditions.elementToBeClickable(deliveryComment));
        area.clear();
        area.sendKeys(comment);
    }

    @Step("Click Continue on Delivery Method")
    public void clickDeliveryMethodContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(deliveryContinue)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(paymentSection));
    }

    // ── Payment Method ────────────────────────────────────────────────────────

    @Step("Agree to Terms & Conditions")
    public void agreeToTerms() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement cb = wait.until(ExpectedConditions.elementToBeClickable(termsCheckbox));
        if (!cb.isSelected()) cb.click();
    }

    @Step("Click Continue on Payment Method")
    public void clickPaymentContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.elementToBeClickable(paymentContinue)).click();
        // Wait for the Confirm Order section to expand: the confirm button becoming
        // clickable is the clearest signal that the accordion has fully opened
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtn));
    }

    // ── Confirm Order ─────────────────────────────────────────────────────────

    @Step("Get product names in Confirm Order table")
    public List<String> getConfirmProductNames() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmProdNames));
        List<String> names = new ArrayList<>();
        for (WebElement el : driver.findElements(confirmProdNames))
            names.add(el.getText().trim());
        return names;
    }

    @Step("Get unit prices in Confirm Order table")
    public List<String> getConfirmUnitPrices() {
        List<String> prices = new ArrayList<>();
        for (WebElement el : driver.findElements(confirmUnitPrices))
            prices.add(el.getText().trim());
        return prices;
    }

    @Step("Check Flat Shipping Rate row is present in Confirm Order totals")
    public boolean hasFlatShippingRate() {
        for (WebElement row : driver.findElements(confirmTfootRows)) {
            if (row.getText().toLowerCase().contains("flat shipping rate")) return true;
        }
        return false;
    }

    @Step("Get grand total from Confirm Order table")
    public String getConfirmTotal() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmSection));
        List<WebElement> rows = driver.findElements(confirmTfootRows);
        WebElement lastRow = rows.get(rows.size() - 1);
        List<WebElement> tds = lastRow.findElements(By.tagName("td"));
        return tds.get(tds.size() - 1).getText().trim();
    }

    @Step("Click Confirm Order button")
    public void clickConfirmOrder() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtn)).click();
        // Wait for navigation to the success page (handles both direct nav and JS redirect)
        wait.until(ExpectedConditions.urlContains("checkout/success"));
    }

    // ── Success page ──────────────────────────────────────────────────────────

    @Step("Check 'Your order has been placed!' message is shown")
    public boolean isOrderPlaced() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.visibilityOfElementLocated(successHeading));
            // Case-insensitive: OpenCart 1.5.x uses lowercase, 2.x uses Title Case
            return driver.findElement(successHeading).getText()
                         .toLowerCase().contains("your order has been placed");
        } catch (Exception e) {
            return false;
        }
    }

    // ── Shipping Address – select by address text ─────────────────────────────

    @Step("Select shipping address containing: {text}")
    public void selectShippingAddressContaining(String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            Select select = new Select(wait.until(
                    ExpectedConditions.presenceOfElementLocated(shippingAddrDropdown)));
            for (WebElement opt : select.getOptions()) {
                if (opt.getText().contains(text)) {
                    select.selectByVisibleText(opt.getText());
                    return;
                }
            }
        } catch (Exception ignored) {
            // Dropdown absent → only one address (already selected)
        }
    }

    // ── Payment Method – T&C warning ──────────────────────────────────────────

    @Step("Click Continue on Payment Method WITHOUT checking Terms & Conditions")
    public void clickPaymentContinueWithoutTerms() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement cb = wait.until(ExpectedConditions.elementToBeClickable(termsCheckbox));
        if (cb.isSelected()) {
            cb.click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(paymentContinue)).click();
    }

    @Step("Get warning/alert message in the payment section")
    public String getPaymentWarningText() {
        By warningLocator = By.cssSelector(".alert-danger, .alert-warning");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(warningLocator));
            return driver.findElement(warningLocator).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private void fillField(By locator, String value) {
        WebElement el = driver.findElement(locator);
        el.clear();
        el.sendKeys(value);
    }
}
