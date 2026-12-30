package tests.web;

import com.shaft.driver.SHAFT;
import io.qameta.allure.Description;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import web.checkout.CartPage;
import web.checkout.CheckoutPage;
import web.login.LoginPage;
import web.checkout.OrderCompletePage;
import web.checkout.OverviewPage;
import web.products.Product;
import web.products.ProductsPage;
import web.base.WebBase;

import java.math.BigDecimal;
import java.util.List;

public class CheckoutTest extends WebBase {
    private SHAFT.TestData.JSON testData;
    private LoginPage loginPage;
    private ProductsPage productsPage;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;
    private OverviewPage overviewPage;
    private OrderCompletePage orderCompletePage;

    @BeforeClass
    public void loadTestData() {
        testData = new SHAFT.TestData.JSON("web/checkoutTestData.json");
    }

    @BeforeMethod
    public void beforeMethod() {
        loginPage = new LoginPage(driver);
        productsPage = new ProductsPage(driver);
        cartPage = new CartPage(driver);
        checkoutPage = new CheckoutPage(driver);
        overviewPage = new OverviewPage(driver);
        orderCompletePage = new OrderCompletePage(driver);
    }

    @Test
    @Description("Buy the two most expensive products")
    public void buyTwoMostExpensiveProducts() {
        // Login, then check the products page
        loginPage.login(testData.get("validUser.username"), testData.get("validUser.password"));
        assertPageTitle("Products");

        // Add the two most expensive products, then check the cart
        List<Product> products = productsPage.getMostExpensiveProducts(2);
        products.forEach(productsPage::addToCart);
        productsPage.openCart();
        assertPageTitle("Your Cart");
        List<String> expectedNames = products.stream().map(Product::name).sorted().toList();
        List<String> actualNames = cartPage.getProductNames().stream().sorted().toList();
        SHAFT.Validations.assertThat().object(actualNames).isEqualTo(expectedNames).perform();

        // Checkout, then fill in the form
        cartPage.clickCheckout();
        assertPageTitle("Checkout: Your Information");
        checkoutPage.fillForm(
                testData.get("customer.firstName"),
                testData.get("customer.lastName"),
                testData.get("customer.postalCode"));
        checkoutPage.clickContinue();

        // Check the overview page: title, total before taxes and URL
        assertPageTitle("Checkout: Overview");
        BigDecimal expectedTotal = products.stream().map(Product::price).reduce(BigDecimal.ZERO, BigDecimal::add);
        SHAFT.Validations.assertThat().object(overviewPage.getItemsTotal())
                .isEqualTo("Item total: $" + expectedTotal)
                .perform();
        driver.browser().assertThat().url().isEqualTo(getFullUrl(OVERVIEW_URL)).perform();

        // Finish, then check both messages
        overviewPage.clickFinish();
        SHAFT.Validations.assertThat().object(orderCompletePage.getThankYouMessage())
                .isEqualTo(testData.get("expectedMessages.thankYou"))
                .perform();
        SHAFT.Validations.assertThat().object(orderCompletePage.getOrderDispatchedMessage())
                .contains(testData.get("expectedMessages.orderDispatched"))
                .perform();
    }

    private void assertPageTitle(String expectedTitle) {
        driver.element().assertThat(pageTitle).text().isEqualTo(expectedTitle).perform();
    }
}