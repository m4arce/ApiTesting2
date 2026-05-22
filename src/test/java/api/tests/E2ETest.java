package api.tests;

import api.config.BaseTest;
import api.endpoints.CartEndpoint;
import api.endpoints.OrderEndpoint;
import api.endpoints.ProductEndpoint;
import api.endpoints.TokenEndpoint;
import api.models.Item;
import api.models.Token;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Epic("End-to-End API")
@Feature("Full Workflow")
public class E2ETest extends BaseTest {

    @Test
    @Story("Complete end-to-end workflow")
    @Description("[TC-019] Verify the complete workflow: get token, create cart, get products, add items, create order, and retrieve order.")
    void completeE2ETest() {
        // 1. Get token
        Token tokenObj = TokenEndpoint.getToken();
        assertNotNull(tokenObj, "Token object not obtained");
        assertNotNull(tokenObj.accessToken, "Authentication token not obtained");
        String token = tokenObj.accessToken;

        // 2. Create cart
        Response cartRes = CartEndpoint.createCart(token);
        System.out.println("Cart creation response: " + cartRes.getBody().asString());
        String cartId = cartRes.jsonPath().getString("cartId");
        assertNotNull(cartId, "Cart ID not obtained when creating cart");
        System.out.println("Cart ID obtained: " + cartId);

        // 3. Get products
        Response productRes = ProductEndpoint.getAllProducts();
        System.out.println("Products response: " + productRes.getBody().asString());
        List<Integer> productIds = productRes.jsonPath().getList("id");
        assertNotNull(productIds, "Product list is null");
        assertTrue(productIds.size() >= 2, "Not enough products for the test");
        System.out.println("Product IDs obtained: " + productIds);

        // 4. Add items one by one
        List<Item> items = Arrays.asList(
                new Item(productIds.get(0), 1),
                new Item(productIds.get(1), 2)
        );
        System.out.println("Items to add: " + items);
        for (Item item : items) {
            Response addItemRes = CartEndpoint.addItemToCart(token, cartId, item);
            if (addItemRes.statusCode() != 201) {
                System.out.println("Error adding item to cart. Status: " + addItemRes.statusCode());
                System.out.println("Body: " + addItemRes.getBody().asString());
            }
            assertEquals(201, addItemRes.statusCode(), "Could not add item to cart");
        }

        // 5. Create order
        String customerName = "Test Client";
        String comment = "Order generated from E2E test";
        Response orderRes = OrderEndpoint.createOrder(token, cartId, customerName, comment);
        System.out.println("Order creation response: " + orderRes.getBody().asString());
        String orderId = orderRes.jsonPath().getString("orderId");
        assertNotNull(orderId, "Order ID not obtained when creating order");
        System.out.println("Order ID obtained: " + orderId);

        // 6. Associate cart to order
        Response associateRes = OrderEndpoint.associateCartToOrder(token, orderId, cartId);
        if (associateRes.statusCode() == 204) {
            System.out.println("Order associated to cart and cart deleted successfully.");
        } else {
            System.out.println("Error associating cart to order. Status: " + associateRes.statusCode());
            System.out.println("Body: " + associateRes.getBody().asString());
        }
        assertEquals(204, associateRes.statusCode(), "Could not associate cart to order");

        // 7. Validate order status
        Response getOrderRes = OrderEndpoint.getOrder(token, orderId);
        System.out.println("Order status: " + getOrderRes.getBody().asString());
        assertEquals(200, getOrderRes.statusCode(), "Could not retrieve order correctly");

        // 8. Verify cart no longer exists
        Response getCartRes = CartEndpoint.getCart(token, cartId);
        System.out.println("Cart deletion verification. Status: " + getCartRes.statusCode());
        assertEquals(404, getCartRes.statusCode(), "Cart should have been deleted after order creation");
    }

    // Coverage test: E2E flow with invalid token
    @Test
    @Description("[TC-020] E2E flow with invalid token should fail at cart creation")
    void completeE2ETest_invalidToken() {
        String token = "invalid_token";
        Response cartRes = api.endpoints.CartEndpoint.createCart(token);
        assertTrue(cartRes.statusCode() == 401 || cartRes.statusCode() == 403, "[Coverage] Cart creation should fail with invalid token");
    }
}
