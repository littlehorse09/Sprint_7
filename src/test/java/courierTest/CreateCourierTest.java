package courierTest;

import static constants.Constants.SCOOTER_URL;
import static org.hamcrest.CoreMatchers.equalTo;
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

public class CreateCourierTest {
    private final CourierData courierData = new CourierData();
    String id = null;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = SCOOTER_URL;
    }

    @Test
    @DisplayName("Создание курьера")
    @Description("Успешное создание курьера с валидными полями")
    public void createCourier () {
        Courier courier = new Courier(courierData.getExistingLogin(), courierData.getExistingPassword(), courierData.getFirstName());
        Response response = CourierStepMethods.createCourier(courier);
        id = CourierStepMethods.loginCourier(courier)
                .then().extract()
                .path("id").toString();
        response.then().assertThat().statusCode(201)
                .and()
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание курьера без логина")
    @Description("Создание курьера только с паролем и именем, нельзя создать без логина")
    public void createCourierWithoutLogin () {
        Courier courier = new Courier("", courierData.getExistingPassword(), courierData.getFirstName());
        Response response = CourierStepMethods.createCourier(courier);
        response.then().assertThat().statusCode(400)
                .and()
                .assertThat().body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    @Description("Создание курьера только с логином и именем, нельзя создать без пароля")
    public void createCourierWithoutPassword() {
        Courier courier = new Courier(courierData.getExistingLogin(), "", courierData.getFirstName());
        Response response = CourierStepMethods.createCourier(courier);
        response.then().assertThat().statusCode(400)
                .and()
                .assertThat().body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание одинаковых курьеров")
    @Description("Нельзя создать двух одинаковых курьеров")
    public void createDoubleCouriers() {
        Courier courier = new Courier(courierData.getExistingLogin(), courierData.getExistingPassword(), courierData.getFirstName());
        CourierStepMethods.createCourier(courier);
         Response response = CourierStepMethods.createCourier(courier);
        id = CourierStepMethods.loginCourier(courier).then().extract().path("id").toString();
        response.then().assertThat().statusCode(409)
                .and()
                .assertThat().body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @AfterEach
    public void deleteCourier() {
        if (id != null) {
            CourierStepMethods.deleteCourier(id);
        }
    }
}