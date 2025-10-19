package ru.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import ru.praktikum.BaseTest;
import ru.praktikum.client.ScooterClient;
import ru.praktikum.dto.OrderData;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderGetByTrackTest extends BaseTest {

    private ScooterClient scooterClient = new ScooterClient();

    @Test
    @DisplayName("Успешное получение заказа по номеру")
    @Description("Проверяем, что можно получить заказ по его номеру")
    public void getOrderByTrackSuccessfully() {
        // Создаем заказ
        OrderData orderData = new OrderData(
                "Тест",
                "Тестов",
                "Москва, ул. Тестовая, д. 1",
                "4",
                "+7 999 123 45 67",
                3,
                "2024-12-31",
                "Комментарий к заказу",
                null
        );
        Response createOrderResponse = scooterClient.createOrder(orderData);
        int trackNumber = createOrderResponse.path("track");

        // Получаем заказ по номеру
        Response response = scooterClient.getOrderByTrack(trackNumber);

        response.then()
                .statusCode(200)
                .body("order", notNullValue());
    }

    @Test
    @DisplayName("Получение заказа без номера")
    @Description("Проверяем, что нельзя получить заказ без указания номера")
    public void getOrderWithoutTrackNumber() {
        Response response = given()
                .baseUri(BASE_URL)
                .when()
                .get("/api/v1/orders/track");

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Получение заказа с несуществующим номером")
    @Description("Проверяем, что нельзя получить заказ с несуществующим номером")
    public void getOrderWithNonExistentTrackNumber() {
        int nonExistentTrackNumber = 999999;

        Response response = scooterClient.getOrderByTrack(nonExistentTrackNumber);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Заказ не найден"));
    }
}
