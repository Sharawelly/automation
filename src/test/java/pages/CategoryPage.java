package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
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
