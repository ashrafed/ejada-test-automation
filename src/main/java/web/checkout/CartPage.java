package web.checkout;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By productNames = By.cssSelector("[data-test='inventory-item-name']");
    private final By checkoutButton = By.id("checkout");

    public CartPage(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    public List<String> getProductNames() {
        return driver.getDriver().findElements(productNames).stream().map(WebElement::getText).toList();
    }

    public void clickCheckout() {
        driver.element().click(checkoutButton);
    }
}