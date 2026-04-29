package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomePage {

    private final WebDriver driver;

    // ── Top navigation – My Account dropdown ─────────────────────────────────
    private final By myAccount      = By.xpath("//span[text()='My Account']");
    private final By registerLink   = By.linkText("Register");
    private final By loginLink      = By.linkText("Login");
    private final By logoutLink     = By.linkText("Logout");

    // ── Top bar – Currency dropdown ───────────────────────────────────────────
    private final By currencyToggle = By.xpath("//form[@id='form-currency']//button");

    // ── Main navigation bar ───────────────────────────────────────────────────
    private final By desktopsMenu       = By.partialLinkText("Desktops");
    private final By showAllDesktops    = By.xpath("//a[contains(text(),'Show All') and contains(text(),'Desktop')]");
    private final By tabletsLink        = By.xpath("//nav[@id='menu']//a[text()='Tablets']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Auth navigation ───────────────────────────────────────────────────────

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

    @Step("Click Tablets in navigation")
    public void goToTablets() {
        driver.findElement(tabletsLink).click();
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
