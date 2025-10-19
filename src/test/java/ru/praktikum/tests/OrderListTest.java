package ru.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import ru.praktikum.BaseTest;
import ru.praktikum.client.ScooterClient;

import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest extends BaseTest {

    private ScooterClient scooterClient = new ScooterClient();

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверяем, что в теле ответа возвращается список заказов")
    public void getOrdersList() {
        Response response = scooterClient.getOrdersList();

        response.then()
                .statusCode(200)
                .body("orders", notNullValue());
    }
}
