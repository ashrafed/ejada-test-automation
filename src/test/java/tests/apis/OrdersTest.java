package tests.apis;

import apis.ApiBase;
import apis.AuthApi;
import apis.OrdersApi;
import com.shaft.validation.Validations;
import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.shaft.api.RestActions;
import com.shaft.driver.SHAFT;

import java.util.List;

public class OrdersTest extends ApiBase {
    private OrdersApi ordersApi;

    @BeforeClass
    public void beforeClass() {
        String accessToken = new AuthApi(api).getAccessToken();
        ordersApi = new OrdersApi(api, accessToken);
    }

    @Test
    @Description("POST /orders creates an order and returns its id")
    public void submitOrderReturnsOrderId() {
        Response response = ordersApi.submitOrder(1, "John");
        Validations.assertThat().response(response).jsonValue("created")
                .isEqualTo("true")
                .perform();
        Validations.assertThat().response(response).jsonValue("orderId")
                .isNotNull()
                .perform();
    }

    @Test
    @Description("POST /orders without a token returns an error")
    public void submitOrderWithoutTokenReturnsError() {
        Response response = ordersApi.submitOrderWithoutToken(1, "John");
        Validations.assertThat().response(response).jsonValue("error")
                .contains("Missing Authorization header")
                .perform();
    }

    @Test
    @Description("POST /orders with a book that does not exist returns an error")
    public void submitOrderWithInvalidBookReturnsError() {
        Response response = ordersApi.submitOrderWithInvalidBook(999, "John");
        Validations.assertThat().response(response).jsonValue("error")
                .contains("Invalid or missing bookId")
                .perform();
    }


    @Test
    @Description("GET /orders returns the created order in the list")
    public void getAllOrdersReturnsCreatedOrder() {
        String orderId = ordersApi.submitOrderAndGetId(1, "John");
        Response response = ordersApi.getAllOrders();
        List<Object> orderIds = RestActions.getResponseJSONValueAsList(response, "$[*].id");
        SHAFT.Validations.assertThat().object(orderIds.contains(orderId))
                .isTrue()
                .perform();
    }

    @Test
    @Description("GET /orders/:orderId returns the requested order")
    public void getOrderReturnsRequestedOrder() {
        String orderId = ordersApi.submitOrderAndGetId(1, "John");
        Response response = ordersApi.getOrder(orderId);
        Validations.assertThat().response(response).jsonValue("id")
                .isEqualTo(orderId)
                .perform();
        Validations.assertThat().response(response).jsonValue("customerName")
                .isEqualTo("John")
                .perform();
    }

    @Test
    @Description("GET /orders/:orderId with a wrong id returns an error")
    public void getNonExistingOrderReturnsError() {
        Response response = ordersApi.getNonExistingOrder("wrong_id");
        Validations.assertThat().response(response).jsonValue("error")
                .contains("No order with id")
                .perform();
    }

    @Test
    @Description("PATCH /orders/:orderId changes the customer name")
    public void updateOrderChangesCustomerName() {
        String orderId = ordersApi.submitOrderAndGetId(1, "John");
        ordersApi.updateOrder(orderId, "Ashraf");
        Response response = ordersApi.getOrder(orderId);
        Validations.assertThat().response(response).jsonValue("customerName")
                .isEqualTo("Ashraf")
                .perform();
    }


    @Test
    @Description("DELETE /orders/:orderId removes the order")
    public void deleteOrderRemovesOrder() {
        String orderId = ordersApi.submitOrderAndGetId(1, "John");
        ordersApi.deleteOrder(orderId);
        Response response = ordersApi.getNonExistingOrder(orderId);
        Validations.assertThat().response(response).jsonValue("error")
                .contains("No order with id")
                .perform();
    }

    @Test
    @Description("DELETE /orders/:orderId with a wrong id returns an error")
    public void deleteNonExistingOrderReturnsError() {
        Response response = ordersApi.deleteNonExistingOrder("wrong_id");
        Validations.assertThat().response(response).jsonValue("error")
                .contains("No order with id")
                .perform();
    }
}