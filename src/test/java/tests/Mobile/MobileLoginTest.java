package tests.Mobile;

import com.shaft.driver.SHAFT;
import io.qameta.allure.Description;
import Mobile.base.MobileBase;
import Mobile.login.LoginScreen;
import Mobile.products.ProductsScreen;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.shaft.properties.internal.Properties.mobile;

public class MobileLoginTest extends MobileBase {
    private SHAFT.TestData.JSON testData;
    private LoginScreen loginScreen;
    private ProductsScreen productsScreen;

    @BeforeClass
    public void loadTestData() {
        testData = new SHAFT.TestData.JSON("mobile/loginTestData.json");
    }

    @BeforeMethod
    public void beforeMethod() {
        loginScreen = new LoginScreen(driver);
        productsScreen = new ProductsScreen(driver);
    }

    @Test
    @Description("Login with a valid user opens the products screen")
    public void validLoginOpensProductsScreen() {
        loginScreen.login(testData.get("validUser.username"), testData.get("validUser.password"));
        SHAFT.Validations.assertThat().object(productsScreen.getTitle())
                .isEqualTo(testData.get("validUser.expectedTitle"))
                .perform();
    }

    /** The names of the invalid data sets in loginTestData.json. The test runs once for each one. */
    @DataProvider
    public Object[] invalidLogins() {
        return new Object[]{"wrongCredentials", "lockedOutUser"};
    }

    @Test(dataProvider = "invalidLogins")
    @Description("Login with invalid credentials shows the correct error message")
    public void invalidLoginShowsErrorMessage(String dataSet) {
        loginScreen.login(testData.get(dataSet + ".username"), testData.get(dataSet + ".password"));
        SHAFT.Validations.assertThat().object(loginScreen.getErrorMessage())
                .isEqualTo(testData.get(dataSet + ".expectedErrorMessage"))
                .perform();
    }
}