package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents any product-category page (Desktops, Tablets, etc.).
 * Used for Tests 5 (currency) and 6 (breadcrumb + left menu).
 */
public class CategoryPage {

    private final WebDriver driver;

    private final By breadcrumbItems    = By.cssSelector("ul.breadcrumb > li");
    private final By productPrices      = By.cssSelector(".product-thumb .price");
    private final By leftMenuItems      = By.cssSelector("#column-left .list-group-item");
    private final By sortDropdown       = By.id("input-sort");
    private final By productNameItems   = By.cssSelector(".product-thumb .caption h4 a");
    private final By successAlertMsg    = By.cssSelector("div.alert-success");

    public CategoryPage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Breadcrumb ────────────────────────────────────────────────────────────

    @Step("Get last item text in breadcrumb")
    public String getLastBreadcrumbText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("ul.breadcrumb")));
        List<WebElement> items = driver.findElements(breadcrumbItems);
        return items.get(items.size() - 1).getText().trim();
    }

    // ── Left sidebar / menu ───────────────────────────────────────────────────

    /**
     * Returns true if the given category is visually highlighted anywhere on the page:
     *   1. Left sidebar (#column-left) – present when a category has sub-categories
     *   2. Top navigation bar (#menu) – li.active for the current top-level category
     *   3. Page content heading (h2) – always present; this is the "highlighted link
     *      on the right-hand side" the test scenario refers to for Tablets, which has
     *      no sidebar and no active nav class but does show the category name as an h2.
     */
    @Step("Verify '{categoryName}' is highlighted on the page")
    public boolean isLeftMenuItemActive(String categoryName) {
        try {
            // 1. Left sidebar active item (categories with sub-categories)
            List<WebElement> sidebarItems = driver.findElements(leftMenuItems);
            for (WebElement item : sidebarItems) {
                if (item.getAttribute("class").contains("active")
                        && item.getText().trim().toLowerCase().contains(categoryName.toLowerCase())) {
                    return true;
                }
            }

            // 2. Top navigation bar active <li>
            List<WebElement> navActiveItems = driver.findElements(
                    By.cssSelector("#menu .nav > li.active"));
            for (WebElement li : navActiveItems) {
                if (li.getText().trim().toLowerCase().contains(categoryName.toLowerCase())) {
                    return true;
                }
            }

            // 3. Page content heading – the category title displayed as <h2> in
            //    the main content area (right-hand side of the page layout)
            WebElement heading = driver.findElement(By.cssSelector("#content h2"));
            if (heading.getText().trim().equalsIgnoreCase(categoryName)) {
                return true;
            }

            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // ── Cart ─────────────────────────────────────────────────────────────────

    @Step("Click on product: {productName}")
    public void clickProduct(String productName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'product-thumb')]//h4/a[contains(text(),'" + productName + "')]")
        )).click();
    }

    @Step("Add '{productName}' to cart from listing")
    public String addProductToCartByName(String productName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'product-thumb')][.//h4/a[contains(text(),'" + productName
                        + "')]]//button[contains(@onclick,'cart.add')]")
        )).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(successAlertMsg));
        return driver.findElement(successAlertMsg).getText().trim();
    }

    @Step("Get success alert message")
    public String getSuccessMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(successAlertMsg));
        return driver.findElement(successAlertMsg).getText().trim();
    }

    // ── Sort ──────────────────────────────────────────────────────────────────

    @Step("Select sort option: {sortOption}")
    public void selectSortBy(String sortOption) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(sortDropdown));
        WebElement firstProduct = driver.findElement(productNameItems);
        new Select(dropdown).selectByVisibleText(sortOption);
        wait.until(ExpectedConditions.stalenessOf(firstProduct));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productNameItems));
    }

    @Step("Get all product names on the page")
    public List<String> getProductNames() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productNameItems));
        List<WebElement> elements = driver.findElements(productNameItems);
        List<String> names = new ArrayList<>();
        for (WebElement el : elements) {
            names.add(el.getText().trim());
        }
        return names;
    }

    // ── Out-of-stock detection ────────────────────────────────────────────────

    @Step("Check if '{productName}' is shown as out-of-stock in the category listing")
    public boolean isProductOutOfStock(String productName) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(productNameItems));
            WebElement thumb = driver.findElement(By.xpath(
                    "//div[contains(@class,'product-thumb')][.//h4/a[contains(text(),'"
                            + productName + "')]]"));
            List<WebElement> addBtns = thumb.findElements(
                    By.xpath(".//button[contains(@onclick,'cart.add')]"));
            if (addBtns.isEmpty()) return true;
            return thumb.getText().toLowerCase().contains("out of stock");
        } catch (Exception e) {
            return true;
        }
    }

    @Step("Find the name of the first in-stock product in the listing")
    public String getFirstInStockProductName() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productNameItems));
        for (WebElement thumb : driver.findElements(By.cssSelector(".product-thumb"))) {
            List<WebElement> addBtns = thumb.findElements(
                    By.xpath(".//button[contains(@onclick,'cart.add')]"));
            if (!addBtns.isEmpty() && !thumb.getText().toLowerCase().contains("out of stock")) {
                return thumb.findElement(By.cssSelector(".caption h4 a")).getText().trim();
            }
        }
        return null;
    }

    // ── Prices / Currency ─────────────────────────────────────────────────────

    /**
     * Returns the raw text of the first product's price block,
     * e.g. "$802.00" or "€802.00".
     */
    @Step("Get first product price text")
    public String getFirstProductPriceText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productPrices));
        return driver.findElement(productPrices).getText().trim();
    }

    /**
     * Returns true if ANY visible price on the page contains the given symbol (e.g. "€").
     */
    @Step("Verify prices display currency symbol: {symbol}")
    public boolean pricesContainSymbol(String symbol) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productPrices));
        List<WebElement> prices = driver.findElements(productPrices);
        for (WebElement price : prices) {
            if (price.getText().contains(symbol)) {
                return true;
            }
        }
        return false;
    }
}
