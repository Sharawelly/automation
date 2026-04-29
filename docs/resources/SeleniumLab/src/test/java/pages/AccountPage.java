package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AccountPage {

    WebDriver driver;

    public AccountPage(WebDriver driver){
        this.driver = driver;
    }

    By successHeader = By.xpath("//h1[text()='Your Account Has Been Created!']");
    By logoutLink = By.linkText("Logout");

    public boolean isRegistrationSuccessful(){

        return driver.findElement(successHeader).isDisplayed();
    }

    public boolean isLogoutDisplayed(){

        return driver.findElement(logoutLink).isDisplayed();
    }
}