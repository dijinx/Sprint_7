package ru.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import ru.praktikum.BaseTest;
import ru.praktikum.client.ScooterClient;
import ru.praktikum.dto.CourierData;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest extends BaseTest {

    private ScooterClient scooterClient = new ScooterClient();
    private CourierData courierData;
    private int courierId;

    @After
    public void tearDown() {
        if (courierId != 0) {
            scooterClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Проверяем, что курьера можно создать с валидными данными")
    public void createCourierSuccessfully() {
        courierData = new CourierData("testCourier" + System.currentTimeMillis(), "password123", "TestName");

        Response response = scooterClient.createCourier(courierData);

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Авторизуемся, чтобы получить ID для удаления
        Response loginResponse = scooterClient.loginCourier(courierData);
        courierId = loginResponse.path("id");
    }

    @Test
    @DisplayName("Создание курьера без обязательного поля login")
    @Description("Проверяем, что нельзя создать курьера без логина")
    public void createCourierWithoutLogin() {
        courierData = new CourierData(null, "password123", "TestName");

        Response response = scooterClient.createCourier(courierData);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без обязательного поля password")
    @Description("Проверяем, что нельзя создать курьера без пароля")
    public void createCourierWithoutPassword() {
        courierData = new CourierData("testCourier" + System.currentTimeMillis(), null, "TestName");

        Response response = scooterClient.createCourier(courierData);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без обязательного поля firstName")
    @Description("Проверяем, что можно создать курьера без имени (firstName не обязательное поле)")
    public void createCourierWithoutFirstName() {
        courierData = new CourierData("testCourier" + System.currentTimeMillis(), "password123", null);

        Response response = scooterClient.createCourier(courierData);

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Авторизуемся, чтобы получить ID для удаления
        Response loginResponse = scooterClient.loginCourier(courierData);
        courierId = loginResponse.path("id");
    }

    @Test
    @DisplayName("Создание двух одинаковых курьеров")
    @Description("Проверяем, что нельзя создать двух курьеров с одинаковым логином")
    public void createDuplicateCourier() {
        String login = "testCourier" + System.currentTimeMillis();
        courierData = new CourierData(login, "password123", "TestName");

        // Создаем первого курьера
        Response firstResponse = scooterClient.createCourier(courierData);
        firstResponse.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Получаем ID для удаления
        Response loginResponse = scooterClient.loginCourier(courierData);
        courierId = loginResponse.path("id");

        // Пытаемся создать второго курьера с тем же логином
        CourierData duplicateCourierData = new CourierData(login, "password456", "TestName2");
        Response duplicateResponse = scooterClient.createCourier(duplicateCourierData);

        duplicateResponse.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Создание курьера с пустым телом запроса")
    @Description("Проверяем, что нельзя создать курьера с пустым телом запроса")
    public void createCourierWithEmptyBody() {
        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .when()
                .post("/api/v1/courier");

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}
