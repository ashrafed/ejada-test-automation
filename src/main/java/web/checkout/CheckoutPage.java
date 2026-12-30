package web.checkout;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;

public class CheckoutPage {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By firstNameField = By.id("first-name");
    private final By lastNameField = By.id("last-name");
    private final By postalCodeField = By.id("postal-code");
    private final By continueButton = By.id("continue");

    public CheckoutPage(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    public void fillForm(String firstName, String lastName, String postalCode) {
        driver.element()
                .type(firstNameField, firstName)
                .type(lastNameField, lastName)
                .type(postalCodeField, postalCode);
    }

    public void clickContinue() {
        driver.element().click(continueButton);
    }
}