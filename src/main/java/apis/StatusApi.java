package apis;

import com.shaft.driver.SHAFT;
import io.restassured.response.Response;

public class StatusApi {
    private final SHAFT.API api;

    public StatusApi(SHAFT.API api) {
        this.api = api;
    }

    public Response getStatus() {
        return api.get(ApiBase.STATUS_URL)
                .addHeader("Accept", "application/json")
                .setTargetStatusCode(200)
                .perform()
                .getResponse();
    }
}