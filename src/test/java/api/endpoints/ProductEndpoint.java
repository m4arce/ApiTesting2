package api.endpoints;

import io.restassured.response.Response;

import static io.restassured.RestAssured.get;

public class ProductEndpoint {
    public static Response getAllProducts() {
        return get("/products");
    }
}
