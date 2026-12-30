package tests.apis;

import apis.ApiBase;
import apis.StatusApi;
import com.shaft.validation.Validations;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class StatusTest extends ApiBase {
    private StatusApi statusApi;

    @BeforeClass
    public void beforeClass() {
        statusApi = new StatusApi(api);
    }

    @Test
    @Description("GET /status returns status OK")
    public void getStatusReturnsOk() {
        Response response = statusApi.getStatus();
        Validations.assertThat().response(response).jsonValue("status")
                .isEqualTo("OK")
                .perform();
    }

    @Test
    @Description("GET /status returns JSON")
    public void getStatusReturnsJson() {
        Response response = statusApi.getStatus();
        Validations.assertThat().response(response).headerValue("Content-Type")
                .contains("application/json")
                .perform();
    }
}