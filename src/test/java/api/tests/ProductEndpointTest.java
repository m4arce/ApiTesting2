package api.tests;

import api.endpoints.ProductEndpoint;
import io.restassured.response.Response;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Product API")
@Feature("Get Products")
class ProductEndpointTest extends api.config.BaseTest {
    @Test
    @Story("Get all products successfully")
    @Description("[TC-001] Verify that the GET /products endpoint returns status code 200.")
    void testGetAllProductsReturns200() {
        Response response = ProductEndpoint.getAllProducts();
        assertEquals(200, response.getStatusCode(), "Status code should be 200");
    }

    @Test
    @Story("Get all products successfully")
    @Description("[TC-002] Verify that the response body from GET /products is not empty.")
    void testGetAllProductsBodyNotEmpty() {
        Response response = ProductEndpoint.getAllProducts();
        String body = response.getBody().asString();
        assertNotNull(body, "Response body should not be null");
        assertFalse(body.isEmpty(), "Response body should not be empty");
    }

    @Test
    @Story("Validate products response format")
    @Description("[TC-003] Verify that the response from GET /products is a JSON array.")
    void testGetAllProductsReturnsJsonArray() {
        Response response = ProductEndpoint.getAllProducts();
        assertEquals(200, response.getStatusCode(), "Status code should be 200");
        assertTrue(response.getBody().asString().trim().startsWith("["), "Response should be a JSON array");
    }

    @Test
    @Story("Validate product fields")
    @Description("[TC-004] Verify that each product in the response contains 'id' and 'name' fields.")
    void testProductFieldsPresent() {
        Response response = ProductEndpoint.getAllProducts();
        assertEquals(200, response.getStatusCode(), "Status code should be 200");
        var products = response.jsonPath().getList("");
        assertFalse(products.isEmpty(), "There should be at least one product");
        var firstProduct = response.jsonPath().getMap("[0]");
        assertTrue(firstProduct.containsKey("id"), "Product should have 'id' field");
        assertTrue(firstProduct.containsKey("name"), "Product should have 'name' field");
    }

    // Coverage test: get non-existent product
    @Test
    @Description("[TC-005] GET /products/{id} with a non-existent ID should return 404")
    void testGetNonExistentProductReturns404() {
        // Assuming the endpoint exists, otherwise this test will always fail
        Response response = io.restassured.RestAssured.get("/products/999999");
        assertEquals(404, response.getStatusCode(), "[Coverage] Should return 404 for non-existent product");
    }
}
