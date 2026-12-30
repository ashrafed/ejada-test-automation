package mobile.login;

import com.shaft.driver.SHAFT;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class LoginScreen {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By usernameField = AppiumBy.accessibilityId("test-Username");
    private final By passwordField = AppiumBy.accessibilityId("test-Password");
    private final By loginButton = AppiumBy.accessibilityId("test-LOGIN");
    private final By errorMessage = By.xpath("//*[@content-desc='test-Error message']/android.widget.TextView");

    public LoginScreen(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    public void login(String username, String password) {
        driver.element()
                .type(usernameField, username)
                .typeSecure(passwordField, password);
        driver.touch().tap(loginButton);
    }

    public String getErrorMessage() {
        return driver.element().get().text(errorMessage);
    }
}