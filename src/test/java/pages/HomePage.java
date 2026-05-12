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

public class HomePage {

    private final WebDriver driver;

    // ── Top navigation – My Account dropdown ─────────────────────────────────
    private final By myAccount      = By.xpath("//span[text()='My Account']");
    private final By registerLink   = By.linkText("Register");
    private final By loginLink      = By.linkText("Login");
    private final By logoutLink     = By.linkText("Logout");

    // ── Search bar ───────────────────────────────────────────────────────────
    private final By searchInput  = By.name("search");
    private final By searchButton = By.cssSelector("#search button");

    // ── Top bar – Currency dropdown ───────────────────────────────────────────
    private final By currencyToggle = By.xpath("//form[@id='form-currency']//button");

    // ── Main navigation bar ───────────────────────────────────────────────────
    private final By desktopsMenu       = By.partialLinkText("Desktops");
    private final By showAllDesktops    = By.xpath("//a[contains(text(),'Show All') and contains(text(),'Desktop')]");
    private final By laptopsMenu        = By.partialLinkText("Laptops");
    private final By showAllLaptops     = By.xpath("//a[contains(text(),'Show All') and contains(text(),'Laptop')]");
    private final By tabletsLink        = By.xpath("//nav[@id='menu']//a[text()='Tablets']");
    private final By phonesPDAsLink     = By.xpath("//nav[@id='menu']//a[contains(text(),'Phones')]");
    private final By mp3Menu            = By.partialLinkText("MP3 Players");
    private final By showAllMp3         = By.xpath("//a[contains(text(),'Show All') and contains(text(),'MP3')]");

    // ── Mini-cart (top-right cart button) ─────────────────────────────────────
    private final By cartBtn            = By.cssSelector("#cart > button");
    private final By miniCartDropdown   = By.cssSelector("#cart ul.dropdown-menu");
    private final By miniCartNameLinks  = By.cssSelector("#cart ul.dropdown-menu table td a");
    private final By viewCartLink       = By.xpath("//div[@id='cart']//a[contains(.,'View Cart')]");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Auth navigation ───────────────────────────────────────────────────────

    @Step("Open search page")
    public void goToSearchPage(String baseUrl) {
        String base = baseUrl.contains("index.php")
                ? baseUrl.substring(0, baseUrl.indexOf("index.php"))
                : (baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
        driver.get(base + "index.php?route=product/search");
    }

    @Step("Search for: {keyword}")
    public void searchFor(String keyword) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.clear();
        input.sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    @Step("Navigate to Register page")
    public void goToRegister() {
        driver.findElement(myAccount).click();
        driver.findElement(registerLink).click();
    }

    @Step("Navigate to Login page")
    public void goToLogin() {
        driver.findElement(myAccount).click();
        driver.findElement(loginLink).click();
    }

    @Step("Logout of the system")
    public void logout() {
        try {
            // Dropdown might already be open
            driver.findElement(logoutLink).click();
        } catch (Exception e) {
            driver.findElement(myAccount).click();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.elementToBeClickable(logoutLink)).click();
        }
    }

    // ── Category navigation ───────────────────────────────────────────────────

    @Step("Go to Desktops → Show All Desktops")
    public void goToDesktopsAll() {
        driver.findElement(desktopsMenu).click();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(showAllDesktops)).click();
    }

    @Step("Go to Laptops & Notebooks → Show All")
    public void goToLaptopsAll() {
        driver.findElement(laptopsMenu).click();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(showAllLaptops)).click();
    }

    @Step("Click Tablets in navigation")
    public void goToTablets() {
        driver.findElement(tabletsLink).click();
    }

    @Step("Click Phones & PDAs in navigation")
    public void goToPhonesAndPDAs() {
        driver.findElement(phonesPDAsLink).click();
    }

    @Step("Go to MP3 Players → Show All MP3 Players")
    public void goToMP3PlayersAll() {
        driver.findElement(mp3Menu).click();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(showAllMp3)).click();
    }

    // ── Mini-cart ─────────────────────────────────────────────────────────────

    @Step("Open mini-cart dropdown")
    public void openMiniCart() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Dismiss any success/info alert that may overlay the cart button
        try {
            WebElement alert = driver.findElement(By.cssSelector("div.alert .close, .alert-success .close"));
            if (alert.isDisplayed()) alert.click();
        } catch (Exception ignored) {}

        // Wait for the alert to clear, then click the cart button via JS to bypass any residual overlay
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.alert-success")));
        } catch (Exception ignored) {}

        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(cartBtn));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(miniCartDropdown));
    }

    @Step("Get product names shown in mini-cart")
    public List<String> getMiniCartProductNames() {
        List<WebElement> links = driver.findElements(miniCartNameLinks);
        List<String> names = new ArrayList<>();
        for (WebElement el : links) names.add(el.getText().trim());
        return names;
    }

    @Step("Get mini-cart price text for '{productName}'")
    public String getMiniCartPriceText(String productName) {
        for (WebElement row : driver.findElements(
                By.cssSelector("#cart ul.dropdown-menu table tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 3
                    && cells.get(1).getText().toLowerCase().contains(productName.toLowerCase())) {
                return cells.get(2).getText().trim();
            }
        }
        return "";
    }

    @Step("Click 'View Cart' in mini-cart")
    public void clickViewCart() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(viewCartLink)).click();
    }

    @Step("Get cart summary button text (e.g. '1 item(s) - $182.00')")
    public String getCartSummaryText() {
        return driver.findElement(cartBtn).getText().trim();
    }

    // ── Currency ──────────────────────────────────────────────────────────────

    /**
     * @param currencyCode e.g. "EUR", "GBP", "USD"
     */
    @Step("Change currency to {currencyCode}")
    public void changeCurrency(String currencyCode) {
        driver.findElement(currencyToggle).click();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@name='" + currencyCode + "']"))).click();
    }
}
