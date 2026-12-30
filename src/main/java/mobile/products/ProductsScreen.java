package mobile.products;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;

public class ProductsScreen {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By screenTitle = By.xpath("//android.widget.TextView[@text='PRODUCTS']");

    public ProductsScreen(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    /** The title appears only after a successful login. */
    public String getTitle() {
        return driver.element().get().text(screenTitle);
    }
}