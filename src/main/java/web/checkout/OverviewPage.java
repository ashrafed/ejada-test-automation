package web.checkout;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;

public class OverviewPage {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By itemsTotal = By.cssSelector("[data-test='subtotal-label']");
    private final By finishButton = By.id("finish");

    public OverviewPage(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    /** Returns the total before taxes, such as "Item total: $79.98". */
    public String getItemsTotal() {
        return driver.element().get().text(itemsTotal);
    }

    public void clickFinish() {
        driver.element().click(finishButton);
    }
}