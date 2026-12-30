package apis;

import com.shaft.driver.SHAFT;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import utils.ReportOpener;

/** Shared setup of the API tests. Every API test class extends it. */
public class ApiBase {
    // ===== All API endpoints live here. Add any new endpoint here first =====
    public static final String STATUS_URL = "/status";
    public static final String BOOKS_URL = "/books";
    public static final String ORDERS_URL = "/orders";
    public static final String API_CLIENTS_URL = "/api-clients/";

    protected SHAFT.API api;

    @BeforeSuite
    public void openReportAtTheEnd() {
        ReportOpener.openReportWhenRunEnds();
    }

    @BeforeClass
    public void createApi() {
        api = new SHAFT.API(System.getProperty("apiBaseUrl"));
    }
}