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

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertNotEquals;

public class CourierLoginTest extends BaseTest {

    private ScooterClient scooterClient = new ScooterClient();
    private CourierData courierData;
    private int courierId;

    @Before
    public void setUpCourier() {
        // Создаем курьера для тестов
        courierData = new CourierData("testCourier" + System.currentTimeMillis(), "password123", "TestName");
        Response createResponse = scooterClient.createCourier(courierData);
        createResponse.then().statusCode(201);
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            scooterClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("Проверяем, что курьер может авторизоваться с правильными данными")
    public void loginCourierSuccessfully() {
        Response response = scooterClient.loginCourier(courierData);

        response.then()
                .statusCode(200);

        courierId = response.path("id");
        assertNotEquals(0, courierId);
    }

    @Test
    @DisplayName("Авторизация курьера без поля login")
    @Description("Проверяем, что нельзя авторизоваться без логина")
    public void loginCourierWithoutLogin() {
        CourierData invalidCourierData = new CourierData(null, "password123");

        Response response = scooterClient.loginCourier(invalidCourierData);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация курьера без поля password")
    @Description("Проверяем, что нельзя авторизоваться без пароля")
    public void loginCourierWithoutPassword() {
        CourierData invalidCourierData = new CourierData(courierData.getLogin(), null);

        Response response = scooterClient.loginCourier(invalidCourierData);

        response.then()
                .statusCode(504);
    }

    @Test
    @DisplayName("Авторизация курьера с неправильным логином")
    @Description("Проверяем, что нельзя авторизоваться с неправильным логином")
    public void loginCourierWithWrongLogin() {
        CourierData invalidCourierData = new CourierData("wrongLogin", courierData.getPassword());

        Response response = scooterClient.loginCourier(invalidCourierData);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация курьера с неправильным паролем")
    @Description("Проверяем, что нельзя авторизоваться с неправильным паролем")
    public void loginCourierWithWrongPassword() {
        CourierData invalidCourierData = new CourierData(courierData.getLogin(), "wrongPassword");

        Response response = scooterClient.loginCourier(invalidCourierData);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация несуществующего курьера")
    @Description("Проверяем, что нельзя авторизоваться под несуществующим пользователем")
    public void loginNonExistentCourier() {
        CourierData nonExistentCourierData = new CourierData("nonExistentUser", "password123");

        Response response = scooterClient.loginCourier(nonExistentCourierData);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация курьера с пустым телом запроса")
    @Description("Проверяем, что нельзя авторизоваться с пустым телом запроса")
    public void loginCourierWithEmptyBody() {
        Response response = given()
                .baseUri(BASE_URL)
                .header("Content-type", "application/json")
                .when()
                .post("/api/v1/courier/login");

        response.then()
                .statusCode(504);
    }
}
