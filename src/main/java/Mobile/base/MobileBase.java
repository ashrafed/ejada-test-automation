package Mobile.base;

import com.shaft.driver.SHAFT;
import com.shaft.properties.PropertyCatalog;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import utils.ReportOpener;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Shared setup of the mobile tests. Every mobile test class extends it. */
public class MobileBase {
    protected SHAFT.GUI.WebDriver driver;

    @BeforeSuite
    public void openReportAtTheEnd() {
        ReportOpener.openReportWhenRunEnds();
    }

    /** Mobile tests need Appium. Without it they are skipped, so the API and web tests can still run. */
    @BeforeClass
    public void checkAppiumIsRunning() {
        String[] server = System.getProperty("appiumServer").split(":");
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(server[0], Integer.parseInt(server[1])), 3000);
        } catch (IOException e) {
            throw new SkipException("Appium is not running. Start it with the command: appium");
        }
    }

    @BeforeMethod
    public void openApp() {
        SHAFT.Properties.platform.set()
                .executionAddress(System.getProperty("appiumServer"))
                .targetPlatform("ANDROID");
        SHAFT.Properties.mobile.set()
                .platformName("Android")
                .automationName("UiAutomator2")
                .app(System.getProperty("androidApp"));
        SHAFT.Properties.flags.set().clearBeforeTypingMode("off");
        // The app opens on a splash screen first, so wait for any of its screens
        System.setProperty("mobile_appWaitActivity", "com.swaglabsmobileapp.*");
        driver = new SHAFT.GUI.WebDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void closeApp() {
        if (driver != null) {
            driver.quit();
        }
        // Removes the mobile settings, so the web tests use the browser again
        System.clearProperty("mobile_appWaitActivity");
        PropertyCatalog.clearForCurrentThread();
    }
}