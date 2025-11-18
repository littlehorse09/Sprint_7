package courierTest;

import static constants.Constants.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

import courier.Courier;
import courier.CourierData;
import courier.CourierStepMethods;
import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public class DeleteCourierTest {
    private final CourierData courierData = new CourierData();
    private String id = null;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = SCOOTER_URL;
        // Создаём курьера, чтобы гарантировать существование для удаления
        Courier courier = new Courier(courierData.getExistingLogin(), courierData.getExistingPassword(), courierData.getFirstName());
        Response createResponse = CourierStepMethods.createCourier(courier);
        id = CourierStepMethods.loginCourier(courier)
                .then()
                .extract()
                .path("id")
                .toString();
    }

    @Test
    @DisplayName("Удаление существующего курьера")
    @Description("Успешное удаление курьера должен вернуть ok: true")
    public void deleteExistingCourier() {
        Response response = CourierStepMethods.deleteCourier(id);
        response.then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Удаление курьера без id")
    @Description("Попытка удаления без указания id должна вернуть ошибку")
    public void deleteCourierWithoutId() {
        Response response = CourierStepMethods.deleteCourier("");
        response.then()
                .statusCode(400)
                .body("Недостаточно данных для удаления курьера", notNullValue());
    }

    @Test
    @DisplayName("Удаление курьера с несуществующим id")
    @Description("Удаление курьера с несуществующим id должно вернуть ошибку")
    public void deleteCourierWithNonExistId() {
        String fakeId = "9999999999";
        Response response = CourierStepMethods.deleteCourier(fakeId);
        response.then()
                .statusCode(404)
                .body("Курьера с таким id нет", notNullValue());
    }

    @AfterEach
    public void cleanUp() {
        if (id != null) {
            CourierStepMethods.deleteCourier(id);
        }
    }
}