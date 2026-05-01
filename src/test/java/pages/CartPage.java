package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CartPage {

    private final WebDriver driver;

    private final By checkoutButton = By.linkText("Checkout");
    private final By cartItems      = By.cssSelector("#content table tbody tr");

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Check if cart is empty")
    public boolean isCartEmpty() {
        return driver.findElements(cartItems).isEmpty();
    }

    @Step("Proceed to checkout")
    public void proceedToCheckout() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
    }
}
