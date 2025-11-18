package courierTest;

import static constants.Constants.SCOOTER_URL;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import courier.Courier;
import courier.CourierData;
import courier.CourierStepMethods;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LoginCourierTest {
    private final CourierData courierData = new CourierData();
    String id = null;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = SCOOTER_URL;
    }

    @Test
    @DisplayName("Успешный логин курьера")
    @Description("Возможность авторизации существующего курьера, успешный код и возвращение id")
    public void loginCourier() {
        Courier courier = new Courier(courierData.getExistingLogin(), courierData.getExistingPassword());
        CourierStepMethods.createCourier(courier);
        id = CourierStepMethods.loginCourier(courier)
                .then()
                .extract()
                .path("id")
                .toString();
        Response response = CourierStepMethods.loginCourier(courier);
        response.then().assertThat().statusCode(200).and().body("id", notNullValue());
    }

    @Test
    @DisplayName("Авторизация курьера без логина")
    @Description("Авторизация курьера без логина, для авторизации курьера необходимы логин и пароль")
    public void authorizationCourierWithoutLogin() {
        Courier courier = new Courier("", courierData.getExistingPassword());
        Response response = CourierStepMethods.loginCourier(courier);
        response.then().assertThat().statusCode(400).and().assertThat().body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация курьера без пароля")
    @Description("Авторизация курьера без пароля, для авторизации курьера необходимы логин и пароль")
    public void authorizationCourierWithoutPassword() {
        Courier courier = new Courier(courierData.getExistingLogin(), "");
        Response response = CourierStepMethods.loginCourier(courier);
        response.then().assertThat().statusCode(400).and().assertThat().body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация курьера c неправильным логином")
    @Description("Авторизация курьера c неправильным логином, для авторизации курьера необходимо передать существующие данные")
    public void authorizationCourierWithNonExistentLogin() {
        Courier courier = new Courier(courierData.getNonExistLogin(), courierData.getExistingPassword());
        Response response = CourierStepMethods.loginCourier(courier);
        response.then().assertThat().statusCode(404).and().assertThat().body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация курьера c неправильным паролем")
    @Description("Авторизация курьера c неправильным паролем, для авторизации курьера необходимо передать существующие данные")
    public void authorizationCourierWithNonExistentPassword() {
        Courier courier = new Courier(courierData.getExistingLogin(), courierData.getNonExistPassword());
        Response response = CourierStepMethods.loginCourier(courier);
        response.then().assertThat().statusCode(404).and().assertThat().body("message", equalTo("Учетная запись не найдена"));
    }

    @AfterEach
    public void deleteCourier() {
        if (id != null) {
            CourierStepMethods.deleteCourier(id);
        }
    }
}