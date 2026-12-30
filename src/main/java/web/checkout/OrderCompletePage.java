package web.checkout;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;

public class OrderCompletePage {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By thankYouMessage = By.cssSelector("[data-test='complete-header']");
    private final By orderDispatchedMessage = By.cssSelector("[data-test='complete-text']");

    public OrderCompletePage(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    public String getThankYouMessage() {
        return driver.element().get().text(thankYouMessage);
    }

    public String getOrderDispatchedMessage() {
        return driver.element().get().text(orderDispatchedMessage);
    }
}