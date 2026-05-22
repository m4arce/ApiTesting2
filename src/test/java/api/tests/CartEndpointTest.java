package api.tests;

import api.endpoints.CartEndpoint;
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

@Epic("Cart API")
@Feature("Cart Operations")
public class CartEndpointTest extends api.config.BaseTest {
    @Test
    @Story("Create cart successfully")
    @Description("[TC-006] Verify that a cart can be created and a valid cartId is returned.")
    void testCreateCart_success() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        assertEquals(201, cartRes.statusCode(), "Cart should be created successfully");
        assertNotNull(cartRes.jsonPath().getString("cartId"), "Cart ID should not be null");
    }

    @Test
    @Story("Add item to cart successfully")
    @Description("[TC-007] Verify that an item can be added to the cart and returns status 201.")
    void testAddItemToCart_success() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, 1); // Use a valid productId
        Response addItemRes = CartEndpoint.addItemToCart(token, cartId, item);
        assertEquals(201, addItemRes.statusCode(), "Item should be added successfully");
    }

    @Test
    @Story("Add item to cart with invalid productId")
    @Description("[TC-008] Verify that adding an item with an invalid productId returns an error.")
    void testAddItemToCart_invalidProductId() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(-1, 1); // Invalid productId
        Response addItemRes = CartEndpoint.addItemToCart(token, cartId, item);
        assertEquals(400, addItemRes.statusCode(), "Should return 400 for invalid productId");
    }

    @Test
    @Story("Add item to cart with zero quantity")
    @Description("[TC-009] Verify that adding an item with zero quantity returns an error.")
    void testAddItemToCart_quantityZero() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, 0); // Quantity zero
        Response addItemRes = CartEndpoint.addItemToCart(token, cartId, item);
        assertEquals(400, addItemRes.statusCode(), "Should return 400 for quantity zero");
    }

    // Coverage test: add product with negative quantity
    @Test
    @Description("[TC-010] Adding a product with negative quantity should return error")
    void testAddItemToCart_negativeQuantity() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, -5); // Negative quantity
        Response addItemRes = CartEndpoint.addItemToCart(token, cartId, item);
        assertEquals(400, addItemRes.statusCode(), "[Coverage] Should return 400 for negative quantity");
    }

    @Test
    @Story("Get deleted cart")
    @Description("[TC-011] Verify that trying to get a cart after it has been deleted returns a 404 status.")
    void testGetCart_deletedCart() {
        Token tokenObj = TokenEndpoint.getToken();
        String token = tokenObj.accessToken;
        Response cartRes = CartEndpoint.createCart(token);
        String cartId = cartRes.jsonPath().getString("cartId");
        Item item = new Item(1225, 1);
        CartEndpoint.addItemToCart(token, cartId, item);
        // Create order to delete cart
        String customerName = "Test Client";
        String comment = "Order generated from CartEndpointTest";
        Response orderRes = api.endpoints.OrderEndpoint.createOrder(token, cartId, customerName, comment);
        // Now cart should be deleted
        Response getCartRes = CartEndpoint.getCart(token, cartId);
        assertEquals(404, getCartRes.statusCode(), "Cart should not exist after order creation");
    }
}
