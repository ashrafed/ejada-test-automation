package apis;

import com.shaft.driver.SHAFT;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;
import java.util.UUID;

public class AuthApi {
    private final SHAFT.API api;

    public AuthApi(SHAFT.API api) {
        this.api = api;
    }

    public Response registerClient(String clientName, String clientEmail) {
        return registerClientWithStatus(clientName, clientEmail, 201);
    }

    public Response registerExistingClient(String clientName, String clientEmail) {
        return registerClientWithStatus(clientName, clientEmail, 409);
    }

    public Response registerClientWithInvalidEmail(String clientName, String clientEmail) {
        return registerClientWithStatus(clientName, clientEmail, 400);
    }

    /** Registers a new client and returns its token, for the requests that need authentication. */
    public String getAccessToken() {
        registerClient("SHAFT Demo", generateUniqueEmail());
        return api.getResponseJSONValue("accessToken");
    }

    /** The API accepts each email only once, so every call returns a new one. */
    public String generateUniqueEmail() {
        return "shaft." + UUID.randomUUID() + "@example.com";
    }

    private Response registerClientWithStatus(String clientName, String clientEmail, int expectedStatusCode) {
        return api.post(ApiBase.API_CLIENTS_URL)
                .setContentType(ContentType.JSON)
                .setRequestBody(Map.of("clientName", clientName, "clientEmail", clientEmail))
                .setTargetStatusCode(expectedStatusCode)
                .perform()
                .getResponse();
    }
}