package ru.praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.praktikum.dto.CourierData;
import ru.praktikum.dto.OrderData;

import static io.restassured.RestAssured.given;

public class ScooterClient {

    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";

    @Step("Создание курьера")
    public Response createCourier(CourierData courierData) {
        return given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courierData)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Авторизация курьера")
    public Response loginCourier(CourierData courierData) {
        return given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(courierData)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Удаление курьера")
    public Response deleteCourier(int courierId) {
        return given()
                .baseUri(BASE_URL)
                .when()
                .delete("/api/v1/courier/" + courierId);
    }

    @Step("Создание заказа")
    public Response createOrder(OrderData orderData) {
        return given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .body(orderData)
                .when()
                .post("/api/v1/orders");
    }

    @Step("Получение списка заказов")
    public Response getOrdersList() {
        return given()
                .baseUri(BASE_URL)
                .when()
                .get("/api/v1/orders");
    }

    @Step("Получение заказа по номеру")
    public Response getOrderByTrack(int trackNumber) {
        return given()
                .baseUri(BASE_URL)
                .queryParam("t", trackNumber)
                .when()
                .get("/api/v1/orders/track");
    }

    @Step("Принятие заказа курьером")
    public Response acceptOrder(int courierId, int orderId) {
        return given()
                .baseUri(BASE_URL)
                .queryParam("courierId", courierId)
                .when()
                .put("/api/v1/orders/accept/" + orderId);
    }
}
