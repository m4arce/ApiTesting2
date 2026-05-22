package api.endpoints;

import api.models.Item;
import io.restassured.http.ContentType;
import io.restassured.response.Response;


import static io.restassured.RestAssured.given;

public class CartEndpoint {

    public static Response createCart(String token) {
        return given()
                .header("Authorization", "Bearer " + token)
                .post("/carts");
    }

    public static Response addItemToCart(String token, String cartId, Item item) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(item)
                .post("/carts/" + cartId + "/items");
    }

    public static Response getCart(String token, String cartId) {
        return given()
                .header("Authorization", "Bearer " + token)
                .get("/carts/" + cartId);
    }
}
