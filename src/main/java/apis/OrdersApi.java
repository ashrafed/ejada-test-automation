package apis;

import com.shaft.driver.SHAFT;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

public class OrdersApi {
    private final SHAFT.API api;
    private final String accessToken;

    public OrdersApi(SHAFT.API api, String accessToken) {
        this.api = api;
        this.accessToken = accessToken;
    }

    // submit Order

    public Response submitOrder(int bookId, String customerName) {
        return submitOrderWithToken(bookId, customerName, 201);
    }

    public Response submitOrderWithInvalidBook(int bookId, String customerName) {
        return submitOrderWithToken(bookId, customerName, 400);
    }

    /** Uses a new session, because SHAFT keeps the token of earlier requests in the shared one. */
    public Response submitOrderWithoutToken(int bookId, String customerName) {
        SHAFT.API apiWithoutToken = new SHAFT.API(System.getProperty("apiBaseUrl"));
        return apiWithoutToken.post(ApiBase.ORDERS_URL)
                .setContentType(ContentType.JSON)
                .setRequestBody(Map.of("bookId", bookId, "customerName", customerName))
                .setTargetStatusCode(401)
                .perform()
                .getResponse();
    }

    private Response submitOrderWithToken(int bookId, String customerName, int expectedStatusCode) {
        return api.post(ApiBase.ORDERS_URL)
                .addHeader("Authorization", "Bearer " + accessToken)
                .setContentType(ContentType.JSON)
                .setRequestBody(Map.of("bookId", bookId, "customerName", customerName))
                .setTargetStatusCode(expectedStatusCode)
                .perform()
                .getResponse();
    }


    /** Submits an order and returns its id, for the tests that need an existing order. */
    public String submitOrderAndGetId(int bookId, String customerName) {
        submitOrder(bookId, customerName);
        return api.getResponseJSONValue("orderId");
    }

    // get Orders

    public Response getAllOrders() {
        return api.get(ApiBase.ORDERS_URL)
                .addHeader("Authorization", "Bearer " + accessToken)
                .setTargetStatusCode(200)
                .perform()
                .getResponse();
    }

    public Response getOrder(String orderId) {
        return getOrderById(orderId, 200);
    }

    public Response getNonExistingOrder(String orderId) {
        return getOrderById(orderId, 404);
    }
    private Response getOrderById(String orderId, int expectedStatusCode) {
        return api.get(ApiBase.ORDERS_URL + "/" + orderId)
                .addHeader("Authorization", "Bearer " + accessToken)
                .setTargetStatusCode(expectedStatusCode)
                .perform()
                .getResponse();
    }

    // update Order

    public Response updateOrder(String orderId, String newCustomerName) {
        return api.patch(ApiBase.ORDERS_URL + "/" + orderId)
                .addHeader("Authorization", "Bearer " + accessToken)
                .setContentType(ContentType.JSON)
                .setRequestBody(Map.of("customerName", newCustomerName))
                .setTargetStatusCode(204)
                .perform()
                .getResponse();
    }

    // delete Order

    public Response deleteOrder(String orderId) {
        return deleteOrderById(orderId, 204);
    }

    public Response deleteNonExistingOrder(String orderId) {
        return deleteOrderById(orderId, 404);
    }

    private Response deleteOrderById(String orderId, int expectedStatusCode) {
        return api.delete(ApiBase.ORDERS_URL + "/" + orderId)
                .addHeader("Authorization", "Bearer " + accessToken)
                .setTargetStatusCode(expectedStatusCode)
                .perform()
                .getResponse();
    }
}