package courier;

import static constants.Constants.*;
import static io.restassured.RestAssured.given;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class CourierStepMethods {

    @Step("Создание курьера")
    public static Response createCourier(Courier courier) {
        return given()
                .header("Content-Type", "application/json")
                .and()
                .body(courier)
                .when()
                .post(COURIER);
    }

    @Step("Авторизация курьера")
    public static Response loginCourier(Courier courier) {
        return given()
                .header("Content-Type", "application/json")
                .and()
                .body(courier)
                .when()
                .post(LOGIN);
    }

    @Step("Удаление курьера по id")
    public static Response deleteCourier(String courierId) {
        return given()
                .delete(COURIER + "{courierId}", courierId);
    }

}