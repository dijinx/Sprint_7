package ru.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ru.praktikum.BaseTest;
import ru.praktikum.client.ScooterClient;
import ru.praktikum.dto.OrderData;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderCreateTest extends BaseTest {

    private ScooterClient scooterClient = new ScooterClient();
    private List<String> colors;

    public OrderCreateTest(List<String> colors, String description) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "Цвета: {1}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {Arrays.asList("BLACK"), "Черный цвет"},
                {Arrays.asList("GREY"), "Серый цвет"},
                {Arrays.asList("BLACK", "GREY"), "Оба цвета"},
                {null, "Без указания цвета"}
        });
    }

    @Test
    @DisplayName("Создание заказа с различными цветами")
    @Description("Проверяем, что можно создать заказ с одним цветом, двумя цветами или без указания цвета")
    public void createOrderWithDifferentColors() {
        OrderData orderData = new OrderData(
                "Тест",
                "Тестов",
                "Москва, ул. Тестовая, д. 1",
                "4",
                "+7 999 123 45 67",
                3,
                "2024-12-31",
                "Комментарий к заказу",
                colors
        );

        Response response = scooterClient.createOrder(orderData);

        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }
}
