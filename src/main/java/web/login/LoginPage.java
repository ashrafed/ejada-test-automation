package web.login;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;

public class LoginPage {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By usernameField = By.id("user-name");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public LoginPage(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    public void login(String username, String password) {
        // An empty value means the field is left blank
        if (!username.isEmpty()) {
            driver.element().type(usernameField, username);
        }
        if (!password.isEmpty()) {
            driver.element().typeSecure(passwordField, password);
        }
        driver.element().click(loginButton);
    }

    public String getErrorMessage() {
        return driver.element().get().text(errorMessage);
    }
}