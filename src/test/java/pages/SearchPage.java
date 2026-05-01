package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class SearchPage {

    private final WebDriver driver;

    private final By searchResults      = By.cssSelector(".product-thumb h4 a");
    private final By subCategorySelect  = By.name("category_id");
    private final By subCategoryCheckbox = By.name("sub_category");
    private final By searchButton       = By.id("button-search");

    public SearchPage(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Get list of search result names")
    public List<String> getSearchResultNames() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("content")));
        return driver.findElements(searchResults).stream()
                .map(WebElement::getText)
                .toList();
    }

    @Step("Filter search by category '{categoryName}' and subcategories")
    public void filterByCategory(String categoryName) {
        WebElement dropdown = driver.findElement(subCategorySelect);
        Select select = new Select(dropdown);
        select.selectByVisibleText(categoryName);
        
        WebElement checkbox = driver.findElement(subCategoryCheckbox);
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        
        driver.findElement(searchButton).click();
    }
}
