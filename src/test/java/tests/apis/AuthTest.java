package tests.apis;

import apis.ApiBase;
import apis.AuthApi;
import com.shaft.validation.Validations;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AuthTest extends ApiBase {
    private AuthApi authApi;

    @BeforeClass
    public void beforeClass() {
        authApi = new AuthApi(api);
    }

    @Test
    @Description("POST /api-clients/ registers a new client and returns an access token")
    public void registerClientReturnsAccessToken() {
        Response response = authApi.registerClient("Postman", authApi.generateUniqueEmail());
        Validations.assertThat().response(response).jsonValue("accessToken")
                .isNotNull()
                .perform();
    }

    @Test
    @Description("POST /api-clients/ with a registered email returns an error")
    public void registerExistingClientReturnsError() {
        String email = authApi.generateUniqueEmail();
        authApi.registerClient("Postman", email);
        Response response = authApi.registerExistingClient("Postman", email);
        Validations.assertThat().response(response).jsonValue("error")
                .contains("API client already registered")
                .perform();
    }

    @Test
    @Description("POST /api-clients/ with an invalid email returns an error")
    public void registerClientWithInvalidEmailReturnsError() {
        Response response = authApi.registerClientWithInvalidEmail("Postman", "invalid_email");
        Validations.assertThat().response(response).jsonValue("error")
                .contains("Invalid or missing client email")
                .perform();
    }
}