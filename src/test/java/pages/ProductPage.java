package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProductPage {

    private final WebDriver driver;

    private final By addToCartBtn      = By.id("button-cart");
    private final By deliveryDateInput = By.cssSelector("div.input-group.date input[type='text']");
    private final By successAlert      = By.cssSelector("div.alert-success");
    private final By productPriceEl    = By.cssSelector("#content .price-new, #content h2.price");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Set delivery date: {date}")
    public void setDeliveryDate(String date) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(deliveryDateInput));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value=''", input);
        input.sendKeys(date);
        ((JavascriptExecutor) driver).executeScript("arguments[0].blur()", input);
    }

    @Step("Click Add to Cart on product page")
    public void addToCart() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn)).click();
    }

    @Step("Get success alert message")
    public String getSuccessMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(successAlert));
        return driver.findElement(successAlert).getText().trim();
    }

    @Step("Get product unit price")
    public String getProductPrice() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productPriceEl));
        return driver.findElement(productPriceEl).getText().trim();
    }
}
