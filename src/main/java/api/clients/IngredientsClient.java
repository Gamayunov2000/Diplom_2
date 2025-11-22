package api.clients;

import api.ApiEndpoints;
import api.models.response.IngredientsResponse;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class IngredientsClient {

    public static Response getIngredients() {
        return given()
                .when()
                .get(ApiEndpoints.BASE_URL + ApiEndpoints.INGREDIENTS);
    }

    public static IngredientsResponse extractIngredientsResponse(Response response) {
        return response.as(IngredientsResponse.class);
    }
}

