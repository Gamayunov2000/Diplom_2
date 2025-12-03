package utils;

import api.clients.IngredientsClient;
import api.models.request.UserRequest;
import api.models.response.IngredientsResponse;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TestDataGenerator {

    public static String generateUniqueEmail() {
        return "testuser_" + System.currentTimeMillis() + "@example.com";
    }

    public static UserRequest generateUniqueUser() {
        return new UserRequest(
                generateUniqueEmail(),
                "password123",
                "Test User"
        );
    }

    public static UserRequest generateUserWithoutEmail() {
        return new UserRequest(
                null,
                "password123",
                "User Without Email"
        );
    }

    public static UserRequest generateUserWithoutPassword() {
        return new UserRequest(
                "test@example.com",
                null,
                "User Without Password"
        );
    }

    public static List<String> generateValidIngredients() {
        try {
            Response response = IngredientsClient.getIngredients();
            IngredientsResponse ingredientsResponse = IngredientsClient.extractIngredientsResponse(response);
            
            if (ingredientsResponse != null && ingredientsResponse.getData() != null && !ingredientsResponse.getData().isEmpty()) {
                // Возвращаем первые 2 ингредиента
                return ingredientsResponse.getData().stream()
                        .limit(2)
                        .map(IngredientsResponse.Ingredient::get_id)
                        .filter(id -> id != null)
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            // Если не удалось получить ингредиенты, используем запасные значения
            System.err.println("Failed to fetch ingredients from API, using fallback values: " + e.getMessage());
        }
        // Запасные значения на случай, если API недоступен
        return Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f");
    }

    public static List<String> generateEmptyIngredients() {
        return new ArrayList<>();
    }

    public static List<String> generateInvalidIngredientHash() {
        return Arrays.asList("invalid_hash_123", "another_invalid_hash");
    }
}