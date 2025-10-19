package ru.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.BaseTest;
import ru.praktikum.client.ScooterClient;
import ru.praktikum.dto.CourierData;
import ru.praktikum.dto.OrderData;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class OrderAcceptTest extends BaseTest {

    private ScooterClient scooterClient = new ScooterClient();
    private CourierData courierData;
    private int courierId;
    private int orderId;

    @Before
    public void setUpCourierAndOrder() {
        // Создаем курьера
        courierData = new CourierData("testCourier" + System.currentTimeMillis(), "password123", "TestName");
        Response createCourierResponse = scooterClient.createCourier(courierData);
        createCourierResponse.then().statusCode(201);

        // Получаем ID курьера
        Response loginResponse = scooterClient.loginCourier(courierData);
        courierId = loginResponse.path("id");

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
        
        // Получаем заказ по треку, чтобы получить ID
        Response getOrderResponse = scooterClient.getOrderByTrack(trackNumber);
        orderId = getOrderResponse.path("order.id");
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            scooterClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное принятие заказа курьером")
    @Description("Проверяем, что курьер может успешно принять заказ")
    public void acceptOrderSuccessfully() {
        Response response = scooterClient.acceptOrder(courierId, orderId);

        response.then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Принятие заказа без ID курьера")
    @Description("Проверяем, что нельзя принять заказ без указания ID курьера")
    public void acceptOrderWithoutCourierId() {
        Response response = given()
                .baseUri(BASE_URL)
                .when()
                .put("/api/v1/orders/accept/" + orderId);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принятие заказа с неверным ID курьера")
    @Description("Проверяем, что нельзя принять заказ с неверным ID курьера")
    public void acceptOrderWithWrongCourierId() {
        int wrongCourierId = 999999;

        Response response = scooterClient.acceptOrder(wrongCourierId, orderId);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id не существует"));
    }

    @Test
    @DisplayName("Принятие заказа без номера заказа")
    @Description("Проверяем, что нельзя принять заказ без указания номера заказа")
    public void acceptOrderWithoutOrderId() {
        Response response = given()
                .baseUri(BASE_URL)
                .queryParam("courierId", courierId)
                .when()
                .put("/api/v1/orders/accept/");

        response.then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Принятие заказа с неверным номером заказа")
    @Description("Проверяем, что нельзя принять заказ с неверным номером заказа")
    public void acceptOrderWithWrongOrderId() {
        int wrongOrderId = 999999;

        Response response = scooterClient.acceptOrder(courierId, wrongOrderId);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Заказа с таким id не существует"));
    }
}
