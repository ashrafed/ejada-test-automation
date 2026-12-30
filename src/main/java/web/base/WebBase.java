package web.base;

import com.shaft.driver.SHAFT;
import org.openqa.selenium.By;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import utils.ReportOpener;

/** Shared setup of the web tests. Every web test class extends it. */
public class WebBase {
    // ===== All website pages live here. Add any new page here first =====
    public static final String PRODUCTS_URL = "/inventory.html";
    public static final String OVERVIEW_URL = "/checkout-step-two.html";

    // ===== Locators shared by all pages =====
    protected final By pageTitle = By.cssSelector("[data-test='title']");

    protected SHAFT.GUI.WebDriver driver;

    @BeforeSuite
    public void openReportAtTheEnd() {
        ReportOpener.openReportWhenRunEnds();
    }

    @BeforeMethod
    public void openWebsite() {
        driver = new SHAFT.GUI.WebDriver();
        driver.browser().navigateToURL(getFullUrl(""));
    }

    /** Adds the website URL from custom.properties before the page path. */
    protected String getFullUrl(String pagePath) {
        return SHAFT.Properties.web.baseURL() + pagePath;
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}