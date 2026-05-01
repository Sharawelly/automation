package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class RegisterPage {

    private final WebDriver driver;

    private final By firstNameField    = By.id("input-firstname");
    private final By lastNameField     = By.id("input-lastname");
    private final By emailField        = By.id("input-email");
    private final By telephoneField    = By.id("input-telephone");
    private final By passwordField     = By.id("input-password");
    private final By confirmPassField  = By.id("input-confirm");
    private final By privacyPolicy     = By.name("agree");
    private final By continueBtn       = By.xpath("//input[@value='Continue']");
    private final By validationErrors  = By.cssSelector(".text-danger");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Enter first name: {value}")
    public void enterFirstName(String value) {
        driver.findElement(firstNameField).sendKeys(value);
    }

    @Step("Enter last name: {value}")
    public void enterLastName(String value) {
        driver.findElement(lastNameField).sendKeys(value);
    }

    @Step("Enter email: {value}")
    public void enterEmail(String value) {
        driver.findElement(emailField).sendKeys(value);
    }

    @Step("Enter telephone: {value}")
    public void enterTelephone(String value) {
        driver.findElement(telephoneField).sendKeys(value);
    }

    @Step("Enter password")
    public void enterPassword(String value) {
        driver.findElement(passwordField).sendKeys(value);
    }

    @Step("Confirm password")
    public void confirmPassword(String value) {
        driver.findElement(confirmPassField).sendKeys(value);
    }

    @Step("Accept privacy policy")
    public void acceptPrivacyPolicy() {
        driver.findElement(privacyPolicy).click();
    }

    @Step("Click Continue to submit registration")
    public void clickContinue() {
        driver.findElement(continueBtn).click();
    }

    // ── Validation helpers ────────────────────────────────────────────────────

    @Step("Check if required-field validation errors are displayed")
    public boolean hasRequiredFieldErrors() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.visibilityOfElementLocated(validationErrors));
            List<WebElement> errors = driver.findElements(validationErrors);
            return !errors.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Check if password length error is displayed")
    public boolean hasPasswordLengthError() {
        List<WebElement> errors = driver.findElements(validationErrors);
        for (WebElement error : errors) {
            String text = error.getText();
            if (text.contains("Password must be between 4 and 20 characters")) {
                return true;
            }
        }
        return false;
    }

    @Step("Get all validation error messages")
    public List<WebElement> getValidationErrors() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.visibilityOfElementLocated(validationErrors));
        return driver.findElements(validationErrors);
    }
}
