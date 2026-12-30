package tests.web;

import com.shaft.driver.SHAFT;
import io.qameta.allure.Description;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import web.login.LoginPage;
import web.base.WebBase;

public class LoginTest extends WebBase {
    private SHAFT.TestData.JSON testData;
    private LoginPage loginPage;

    @BeforeClass
    public void loadTestData() {
        testData = new SHAFT.TestData.JSON("web/loginTestData.json");
    }

    @BeforeMethod
    public void beforeMethod() {
        loginPage = new LoginPage(driver);
    }

    /** The names of the 4 data sets in loginTestData.json.json. The test runs once for each one. */
    @DataProvider
    public Object[] invalidLogins() {
        return new Object[]{"wrongCredentials", "lockedOutUser", "missingUsername", "missingPassword"};
    }

    @Test(dataProvider = "invalidLogins")
    @Description("Login with invalid credentials shows the correct error message")
    public void invalidLoginShowsErrorMessage(String dataSet) {
        loginPage.login(testData.get(dataSet + ".username"), testData.get(dataSet + ".password"));
        SHAFT.Validations.assertThat().object(loginPage.getErrorMessage())
                .isEqualTo(testData.get(dataSet + ".expectedErrorMessage"))
                .perform();
    }

    @Test
    @Description("Login with a valid user opens the products page")
    public void validLoginOpensProductsPage() {
        loginPage.login(testData.get("validUser.username"), testData.get("validUser.password"));
        driver.browser().assertThat().url()
                .isEqualTo(getFullUrl(PRODUCTS_URL))
                .perform();
    }
}