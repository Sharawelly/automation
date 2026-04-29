package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AccountPage {

    private final WebDriver driver;

    private final By successHeader  = By.xpath("//h1[text()='Your Account Has Been Created!']");
    private final By myAccountSpan  = By.xpath("//span[text()='My Account']");
    private final By logoutLink     = By.linkText("Logout");

    public AccountPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Verify 'Your Account Has Been Created!' message is shown")
    public boolean isRegistrationSuccessful() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(successHeader));
            return driver.findElement(successHeader).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Clicks the 'My Account' dropdown and checks that 'Logout' is present,
     * which confirms the user is logged in after registration.
     */
    @Step("Verify Logout option exists in My Account menu")
    public boolean isLogoutAvailable() {
        try {
            driver.findElement(myAccountSpan).click();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.visibilityOfElementLocated(logoutLink));
            return driver.findElement(logoutLink).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
