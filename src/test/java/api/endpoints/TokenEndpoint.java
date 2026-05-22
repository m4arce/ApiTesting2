package api.endpoints;

import io.github.cdimascio.dotenv.Dotenv;
import io.restassured.response.Response;
import api.models.Token;

public class TokenEndpoint {
    /**
     * Returns a Token object. If the token is present in .env, it uses that.
     * Otherwise, it registers a new client and returns the new token.
     */
    public static Token getToken() {
        io.github.cdimascio.dotenv.Dotenv dotenv = io.github.cdimascio.dotenv.Dotenv.load();
        String envToken = dotenv.get("API_CLIENT_TOKEN");
        if (envToken != null && !envToken.trim().isEmpty()) {
            Token tokenObj = new Token();
            tokenObj.accessToken = envToken.trim();
            return tokenObj;
        }
        // If not in .env, register a new client and return the token
        String clientName = "Test Client";
        String clientEmail = "testclient_" + System.currentTimeMillis() + "@example.com";
        io.restassured.response.Response res = io.restassured.RestAssured
                .given()
                .header("Content-Type", "application/json")
                .body("{\"clientName\": \"" + clientName + "\", \"clientEmail\": \"" + clientEmail + "\"}")
                .post("/api-clients");
        Token tokenObj = res.as(Token.class);
        // Guardar el token en .env para futuras ejecuciones
        try {
            java.nio.file.Path envPath = java.nio.file.Paths.get(".env");
            java.util.List<String> lines = java.nio.file.Files.exists(envPath)
                ? java.nio.file.Files.readAllLines(envPath)
                : new java.util.ArrayList<>();
            boolean found = false;
            for (String line : lines) {
                if (line.startsWith("API_CLIENT_TOKEN=")) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                lines.add("API_CLIENT_TOKEN=" + tokenObj.accessToken);
                java.nio.file.Files.write(envPath, lines);
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not write token to .env", e);
        }
        return tokenObj;
    }
}
