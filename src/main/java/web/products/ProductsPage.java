package web.products;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ProductsPage {
    private final SHAFT.GUI.WebDriver driver;

    // ---------- Locators ----------
    private final By productNames = By.cssSelector("[data-test='inventory-item-name']");
    private final By productPrices = By.cssSelector("[data-test='inventory-item-price']");
    private final By cartButton = By.cssSelector("[data-test='shopping-cart-link']");

    public ProductsPage(SHAFT.GUI.WebDriver driver) {
        this.driver = driver;
    }

    // ---------- Actions ----------
    /** Reads the prices from the page, so the test still works if products or prices change. */
    public List<Product> getMostExpensiveProducts(int count) {
        List<WebElement> names = driver.getDriver().findElements(productNames);
        List<WebElement> prices = driver.getDriver().findElements(productPrices);
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            BigDecimal price = new BigDecimal(prices.get(i).getText().replace("$", ""));
            products.add(new Product(names.get(i).getText(), price));
        }
        products.sort(Comparator.comparing(Product::price).reversed());
        return products.subList(0, count);
    }

    public void addToCart(Product product) {
        driver.element().click(addToCartButton(product.name()));
    }

    public void openCart() {
        driver.element().click(cartButton);
    }

    private By addToCartButton(String productName) {
        return By.xpath("//div[@data-test='inventory-item'][.//div[@data-test='inventory-item-name' and text()=\""
                + productName + "\"]]//button");
    }
}