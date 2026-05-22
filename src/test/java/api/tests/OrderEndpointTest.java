package api.tests;

import api.endpoints.CartEndpoint;
import api.endpoints.OrderEndpoint;
import api.endpoints.TokenEndpoint;
import api.models.Item;
import api.models.Token;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Order API")
@Feature("Order Operations")
public class OrderEndpointTest extends api.config.BaseTest {
    @Test
    @Story("Create order successfully")
    @Description("[TC-012] Verify that an order can be created and a valid orderId is returned.")
    void testCreateOrder_success() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, 1);
        CartEndpoint.addItemToCart(token, cartId, item);
        String customerName = "Test Client";
        String comment = "Order generated from OrderEndpointTest";
        Response orderRes = OrderEndpoint.createOrder(token, cartId, customerName, comment);
        assertEquals(201, orderRes.statusCode(), "Order should be created successfully");
        assertNotNull(orderRes.jsonPath().getString("orderId"), "Order ID should not be null");
    }

    @Test
    @Story("Get order successfully")
    @Description("[TC-013] Verify that an order can be retrieved after creation.")
    void testGetOrder_success() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, 1);
        CartEndpoint.addItemToCart(token, cartId, item);
        String customerName = "Test Client";
        String comment = "Order generated from OrderEndpointTest";
        Response orderRes = OrderEndpoint.createOrder(token, cartId, customerName, comment);
        String orderId = orderRes.jsonPath().getString("orderId");
        Response getOrderRes = OrderEndpoint.getOrder(token, orderId);
        assertEquals(200, getOrderRes.statusCode(), "Should retrieve order successfully");
    }

    @Test
    @Story("Create order with missing customer name")
    @Description("[TC-014] Verify that creating an order without a customer name returns an error.")
    void testCreateOrder_missingCustomerName() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, 1);
        CartEndpoint.addItemToCart(token, cartId, item);
        String customerName = ""; // Missing customer name
        String comment = "Order generated from OrderEndpointTest";
        Response orderRes = OrderEndpoint.createOrder(token, cartId, customerName, comment);
        assertEquals(400, orderRes.statusCode(), "Should return 400 for missing customer name");
    }

    @Test
    @Description("[TC-015] Try to get order with invalid token, expect 401")
    void testGetOrder_invalidToken() {
        String invalidToken = "invalid_token";
        String orderId = "invalid_order_id";
        Response getOrderRes = OrderEndpoint.getOrder(invalidToken, orderId);
        assertEquals(401, getOrderRes.statusCode(), "Should return 401 for invalid token");
    }

    @Test
    @Description("[TC-016] Create order with a very long comment, expect success")
    void testCreateOrder_longComment() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, 1);
        CartEndpoint.addItemToCart(token, cartId, item);
        String customerName = "Test Client";
        String longComment = "A".repeat(1000); // Very long comment
        Response orderRes = OrderEndpoint.createOrder(token, cartId, customerName, longComment);
        assertEquals(201, orderRes.statusCode(), "Order should be created successfully with long comment");
    }

    @Test
    @Description("[TC-017] Associate non-existent cart to order, expect 400 or 404")
    void testAssociateCartToOrder_nonExistentCart() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        String orderId = "some_order_id";
        String nonExistentCartId = "nonexistent_cart_id";
        Response associateRes = OrderEndpoint.associateCartToOrder(token, orderId, nonExistentCartId);
        assertTrue(associateRes.statusCode() == 400 || associateRes.statusCode() == 404, "Should return 400 or 404 for non-existent cart");
    }

    // Coverage test: create order without products
    @Test
    @Description("[TC-018] Creating an order without products should return an error")
    void testCreateOrderWithoutProductsFails() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = api.endpoints.CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        String customerName = "Coverage";
        String comment = "Trying to create order without products";
        Response orderRes = api.endpoints.OrderEndpoint.createOrder(token, cartId, customerName, comment);
        assertTrue(orderRes.statusCode() == 400 || orderRes.statusCode() == 422, "[Coverage] Should fail to create order without products");
    }
}
