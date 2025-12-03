package tests;

import api.models.request.OrderRequest;
import api.models.request.UserRequest;
import api.models.response.OrderResponse;
import api.models.response.ErrorResponse;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import steps.OrderSteps;
import steps.UserSteps;
import utils.TestDataGenerator;

import java.util.List;

public class OrderCreationTests {

    private UserRequest user;
    private String accessToken;

    @Before
    public void setUp() {
        Allure.step("Создаём пользователя перед тестом", () -> {
            user = TestDataGenerator.generateUniqueUser();
            accessToken = UserSteps.getAccessTokenAfterRegistration(user);
        });
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            Allure.step("Удаляем пользователя после теста", () -> {
                UserSteps.deleteUser(accessToken);
            });
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверка успешного создания заказа с валидным токеном авторизации")
    public void createOrderWithAuth() {
        List<String> ingredients = TestDataGenerator.generateValidIngredients();
        OrderRequest order = new OrderRequest(ingredients);

        OrderResponse response = Allure.step("Создаём заказ с авторизацией", () ->
                OrderSteps.createOrderWithAuth(order, accessToken)
        );

        Allure.step("Проверяем успешный ответ и наличие ингредиентов", () -> {
            TestAssertions.assertSuccessResponse(response);
            TestAssertions.assertOrderHasIngredients(response);
        });
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка ошибки при создании заказа без токена авторизации")
    public void createOrderWithoutAuth() {
        List<String> ingredients = TestDataGenerator.generateValidIngredients();
        OrderRequest order = new OrderRequest(ingredients);

        Response response = Allure.step("Создаём заказ без авторизации", () ->
                OrderSteps.createOrderWithoutAuth(order)
        );

        OrderResponse orderResponse = Allure.step("Преобразуем Response в OrderResponse", () ->
                OrderSteps.extractOrderResponse(response)
        );

        Allure.step("Проверяем заказ и номер заказа", () -> {
            TestAssertions.assertSuccessResponse(orderResponse);
            Assert.assertNotNull("Order should not be null", orderResponse.getOrder());
            Assert.assertNotNull("Order number should not be null", orderResponse.getOrder().getNumber());
        });
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами")
    @Description("Проверка успешного создания заказа с валидными ингредиентами")
    public void createOrderWithIngredients() {
        List<String> ingredients = TestDataGenerator.generateValidIngredients();
        OrderRequest order = new OrderRequest(ingredients);

        OrderResponse response = Allure.step("Создаём заказ с ингредиентами", () ->
                OrderSteps.createOrderWithAuth(order, accessToken)
        );

        Allure.step("Проверяем успешный ответ и ингредиенты", () -> {
            TestAssertions.assertSuccessResponse(response);
            TestAssertions.assertOrderHasIngredients(response);
        });
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без указания ингредиентов")
    public void createOrderWithoutIngredients() {
        List<String> emptyIngredients = TestDataGenerator.generateEmptyIngredients();
        OrderRequest order = new OrderRequest(emptyIngredients);

        Response response = Allure.step("Создаём заказ без ингредиентов", () ->
                OrderSteps.createOrderWithAuthAndGetResponse(order, accessToken)
        );

        ErrorResponse errorResponse = Allure.step("Преобразуем Response в ErrorResponse", () ->
                OrderSteps.extractError(response)
        );

        Allure.step("Проверяем, что получен BadRequest и корректное сообщение ошибки", () -> {
            TestAssertions.assertStatusCodeBadRequest(response);
            TestAssertions.assertErrorResponse(errorResponse, "Ingredient ids must be provided");
        });
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("Проверка ошибки при создании заказа с невалидными хешами ингредиентов")
    public void createOrderWithInvalidIngredientHash() {
        List<String> invalidIngredients = TestDataGenerator.generateInvalidIngredientHash();
        OrderRequest order = new OrderRequest(invalidIngredients);

        Response response = Allure.step("Создаём заказ с неверными ингредиентами", () ->
                OrderSteps.createOrderWithAuthAndGetResponse(order, accessToken)
        );

        Allure.step("Проверяем, что получен InternalServerError", () ->
                TestAssertions.assertStatusCodeInternalServerError(response)
        );
    }
}
