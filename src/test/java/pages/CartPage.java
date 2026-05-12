package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class CartPage {

    private final WebDriver driver;

    private final By cartTable      = By.cssSelector("#content table.table");
    private final By cartItemNames  = By.cssSelector("#content table tbody tr td:nth-child(2) > a");
    // Totals are in a second separate table (no tfoot); last row of that table = Grand Total
    private final By grandTotalCell = By.xpath("(//div[@id='content']//table)[last()]//tr[last()]/td[last()]");

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Open shopping cart page")
    public void open(String baseUrl) {
        String base = baseUrl.contains("index.php")
                ? baseUrl.substring(0, baseUrl.indexOf("index.php"))
                : (baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
        driver.get(base + "index.php?route=checkout/cart");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(cartTable));
    }

    @Step("Get all cart item names")
    public List<String> getCartItemNames() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemNames));
        List<WebElement> links = driver.findElements(cartItemNames);
        List<String> names = new ArrayList<>();
        for (WebElement el : links) names.add(el.getText().trim());
        return names;
    }

    @Step("Check cart contains product: {productName}")
    public boolean containsProduct(String productName) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemNames));
            for (WebElement el : driver.findElements(cartItemNames)) {
                if (el.getText().trim().toLowerCase().contains(productName.toLowerCase())) return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Step("Check if product '{productName}' is out of stock in cart")
    public boolean isProductOutOfStock(String productName) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemNames));
            for (WebElement row : driver.findElements(By.cssSelector("#content table tbody tr"))) {
                WebElement nameEl = row.findElement(By.cssSelector("td:nth-child(2) > a"));
                if (nameEl.getText().trim().toLowerCase().contains(productName.toLowerCase())) {
                    WebElement tdEl = row.findElement(By.cssSelector("td:nth-child(2)"));
                    return tdEl.getText().contains("***");
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Step("Check product '{productName}' has option containing: {optionText}")
    public boolean productHasOption(String productName, String optionText) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemNames));
            for (WebElement row : driver.findElements(By.cssSelector("#content table tbody tr"))) {
                WebElement nameEl = row.findElement(By.cssSelector("td:nth-child(2) > a"));
                if (nameEl.getText().trim().toLowerCase().contains(productName.toLowerCase())) {
                    for (WebElement opt : row.findElements(By.cssSelector("td:nth-child(2) small"))) {
                        if (opt.getText().trim().toLowerCase().contains(optionText.toLowerCase())) return true;
                    }
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Step("Get unit price of product: {productName}")
    public String getUnitPriceOf(String productName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemNames));
        for (WebElement row : driver.findElements(By.cssSelector("#content table tbody tr"))) {
            try {
                WebElement nameEl = row.findElement(By.cssSelector("td:nth-child(2) > a"));
                if (nameEl.getText().trim().toLowerCase().contains(productName.toLowerCase())) {
                    return row.findElement(By.cssSelector("td:nth-child(5)")).getText().trim();
                }
            } catch (Exception ignored) {}
        }
        return "";
    }

    @Step("Remove '{productName}' from the shopping cart")
    public void removeProduct(String productName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemNames));
        for (WebElement row : driver.findElements(By.cssSelector("#content table tbody tr"))) {
            try {
                WebElement nameEl = row.findElement(By.cssSelector("td:nth-child(2) > a"));
                if (nameEl.getText().trim().toLowerCase().contains(productName.toLowerCase())) {
                    WebElement removeBtn = row.findElement(
                            By.xpath(".//button[contains(@onclick,'cart.remove')]"));
                    removeBtn.click();
                    wait.until(ExpectedConditions.stalenessOf(removeBtn));
                    return;
                }
            } catch (Exception ignored) {}
        }
    }

    @Step("Clear all items from cart")
    public void clearCart() {
        String currentUrl = driver.getCurrentUrl();
        String base = currentUrl.contains("index.php")
                ? currentUrl.substring(0, currentUrl.indexOf("index.php"))
                : (currentUrl.endsWith("/") ? currentUrl : currentUrl + "/");
        driver.get(base + "index.php?route=checkout/cart");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        while (true) {
            List<WebElement> btns = driver.findElements(
                    By.xpath("//button[contains(@onclick,'cart.remove')]"));
            if (btns.isEmpty()) break;
            WebElement btn = btns.get(0);
            js.executeScript("arguments[0].click();", btn);
            try { wait.until(ExpectedConditions.stalenessOf(btn)); } catch (Exception ignored) {}
        }
    }

    @Step("Click Checkout button")
    public void clickCheckout() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href,'checkout/checkout')] | //a[text()='Checkout']")
        )).click();
        wait.until(ExpectedConditions.urlContains("checkout"));
    }

    @Step("Get cart grand total")
    public String getCartTotal() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(grandTotalCell));
        return driver.findElement(grandTotalCell).getText().trim();
    }

    @Step("Get sum of all per-item totals")
    public double getSumOfItemTotals() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartItemNames));
        double sum = 0;
        for (WebElement row : driver.findElements(By.cssSelector("#content table tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 6) {
                sum += parsePrice(cells.get(cells.size() - 1).getText().trim());
            }
        }
        return sum;
    }

    public double getTotalAsDouble() {
        return parsePrice(getCartTotal());
    }

    private double parsePrice(String priceText) {
        String cleaned = priceText.replaceAll("[^\\d.]", "");
        return cleaned.isEmpty() ? 0.0 : Double.parseDouble(cleaned);
    }
}
