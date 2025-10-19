package ru.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.BaseTest;
import ru.praktikum.client.ScooterClient;
import ru.praktikum.dto.CourierData;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CourierDeleteTest extends BaseTest {

    private ScooterClient scooterClient = new ScooterClient();
    private CourierData courierData;
    private int courierId;

    @Before
    public void setUpCourier() {
        // Создаем курьера для тестов
        courierData = new CourierData("testCourier" + System.currentTimeMillis(), "password123", "TestName");
        Response createResponse = scooterClient.createCourier(courierData);
        createResponse.then().statusCode(201);

        // Получаем ID курьера
        Response loginResponse = scooterClient.loginCourier(courierData);
        courierId = loginResponse.path("id");
    }

    @Test
    @DisplayName("Успешное удаление курьера")
    @Description("Проверяем, что курьер может быть успешно удален")
    public void deleteCourierSuccessfully() {
        Response response = scooterClient.deleteCourier(courierId);

        response.then()
                .statusCode(200)
                .body("ok", equalTo(true));

        courierId = 0; // Устанавливаем в 0, чтобы не пытаться удалить повторно
    }

    @Test
    @DisplayName("Удаление курьера без ID")
    @Description("Проверяем, что нельзя удалить курьера без указания ID")
    public void deleteCourierWithoutId() {
        Response response = given()
                .baseUri(BASE_URL)
                .when()
                .delete("/api/v1/courier/");

        response.then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Удаление курьера с несуществующим ID")
    @Description("Проверяем, что нельзя удалить курьера с несуществующим ID")
    public void deleteCourierWithNonExistentId() {
        int nonExistentId = 999999;

        Response response = scooterClient.deleteCourier(nonExistentId);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id нет."));
    }
}
