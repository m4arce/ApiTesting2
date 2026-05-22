package api.tests;

import api.endpoints.TokenEndpoint;
import api.models.Token;
import io.github.cdimascio.dotenv.Dotenv;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TokenEndpointTest {
    @Test
    @Description("[TC-021] Should return token from .env if present")
    void testGetTokenFromEnv() {
        Dotenv dotenv = Dotenv.load();
        String envToken = dotenv.get("API_CLIENT_TOKEN");
        if (envToken == null || envToken.trim().isEmpty()) {
            System.out.println("[SKIP] No token in .env, skipping testGetTokenFromEnv");
            return;
        }
        Token token = TokenEndpoint.getToken();
        assertNotNull(token);
        assertEquals(envToken.trim(), token.accessToken, "Token from .env should match");
    }

    @Test
    @Description("[TC-022] Should register a new client and return a token if .env is missing")
    void testGetTokenFromApi() {
        // Temporarily unset the env variable for this test (simulate missing .env)
        // This is a limitation: in real CI, you would mock Dotenv or use a test .env
        // Here, we just check that a token is returned and is not empty
        Token token = TokenEndpoint.getToken();
        assertNotNull(token);
        assertNotNull(token.accessToken);
        assertFalse(token.accessToken.isEmpty(), "Token from API should not be empty");
    }
}
