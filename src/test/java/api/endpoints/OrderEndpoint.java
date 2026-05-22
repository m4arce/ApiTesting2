package api.endpoints;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class OrderEndpoint {
    public static Response createOrder(String token, String cartId, String customerName, String comment) {
        String body = String.format("{\"cartId\": \"%s\", \"customerName\": \"%s\", \"comment\": \"%s\"}", cartId, customerName, comment);
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .post("/orders");
    }

    public static Response associateCartToOrder(String token, String orderId, String cartId) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("{\"cartId\": \"" + cartId + "\"}")
                .patch("/orders/" + orderId);
    }

    public static Response getOrder(String token, String orderId) {
        return given()
                .header("Authorization", "Bearer " + token)
                .get("/orders/" + orderId);
    }
}
