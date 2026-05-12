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

public class SearchPage {

    private final WebDriver driver;

    private final By keywordInput     = By.id("input-search");
    private final By categoryDropdown = By.cssSelector("select[name='category_id']");
    private final By subCategoryCheck = By.cssSelector("input[name='sub_category']");
    private final By searchSubmitBtn  = By.id("button-search");
    private final By noResultsMessage = By.xpath("//div[@id='content']//p[contains(text(),'There is no product')]");
    private final By productNameItems = By.cssSelector(".product-thumb h4 a");

    public SearchPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Enter search keyword: {keyword}")
    public void enterKeyword(String keyword) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(keywordInput));
        input.clear();
        input.sendKeys(keyword);
    }

    @Step("Select category: {category}")
    public void selectCategory(String category) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(categoryDropdown));
        new Select(dropdown).selectByVisibleText(category);
    }

    @Step("Click Search button")
    public void clickSearch() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(searchSubmitBtn)).click();
    }

    @Step("Check 'Search in subcategories' checkbox")
    public void checkSearchInSubcategories() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(subCategoryCheck));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

    @Step("Verify 'no results' message is displayed")
    public boolean isNoResultsDisplayed() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(noResultsMessage));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Get all product names from search results")
    public List<String> getProductNames() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(productNameItems));
            List<WebElement> elements = driver.findElements(productNameItems);
            List<String> names = new ArrayList<>();
            for (WebElement el : elements) {
                names.add(el.getText().trim());
            }
            return names;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    @Step("Verify product '{productName}' appears in results")
    public boolean containsProduct(String productName) {
        for (String name : getProductNames()) {
            if (name.toLowerCase().contains(productName.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
