package orderTest;

import static constants.Constants.*;
import static org.hamcrest.CoreMatchers.equalTo;
import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import courier.CourierTestSupport;
import order.OrderTestSupport;
import order.OrderStepMethods;
import courier.CourierStepMethods;
import java.util.HashMap;
import java.util.Map;

public class AcceptOrderTest {
    private String orderId;
    private String courierId;

    private Response acceptOrder(String orderId, String courierId) {
        if (orderId == null) {
            throw new IllegalArgumentException("orderId не может быть null");
        }
        String body = courierId != null ? "{\"courierId\":" + courierId + "}" : "{}";
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .pathParam("orderId", orderId)
                .body(body)
                .when()
                .put(ACCEPT_ORDER_BY_ID);
    }

    private Response acceptOrderWithoutOrderId(String courierId) {
        String body = courierId != null ? "{\"courierId\":" + courierId + "}" : "{}";
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .body(body)
                .when()
                .put("api/v1/orders/accept");
    }

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = SCOOTER_URL;

        CourierTestSupport support = new CourierTestSupport();
        courierId = support.createCourierAndGetId();

        OrderTestSupport orderSupport = new OrderTestSupport();
        orderId = orderSupport.createOrderAndGetId();
    }

    @Test
    @DisplayName("Успешное принятие заказа")
    @Description("Корректный запрос на принятие заказа возвращает ok: true")
    public void acceptOrderSuccessfully() {
        Response response = acceptOrder(orderId, courierId);
        response.then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Принятие заказа без номера заказа")
    @Description("Запрос без id заказа возвращает ошибку 400 с текстом недостаточно данных для поиска")
    public void acceptOrderWithoutOrderId() {
        Response response = acceptOrderWithoutOrderId(courierId);
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принятие заказа с несуществующим номером заказа")
    @Description("Запрос с неверным id заказа возвращает ошибку 404")
    public void acceptOrderWithInvalidOrderId() {
        Response response = acceptOrder("9999999999", courierId);
        response.then()
                .statusCode(404)
                .body("message", equalTo("Заказа с таким id не существует"));
    }

    @Test
    @DisplayName("Принятие заказа без номера курьера")
    @Description("Запрос без courierId возвращает ошибку 400 с текстом недостаточно данных")
    public void acceptOrderWithoutCourierId() {
        Response response = acceptOrder(orderId, null);
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принятие заказа с несуществующим номером курьера")
    @Description("Запрос с неверным courierId возвращает ошибку 404")
    public void acceptOrderWithInvalidCourierId() {
        Response response = acceptOrder(orderId, "9999999999");
        response.then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id не существует"));
    }

    @Test
    @DisplayName("Принятие уже принятого заказа")
    @Description("Если заказ уже в работе, возвращается 409 и сообщение об ошибке")
    public void acceptAlreadyTakenOrder() {
        Response firstAccept = acceptOrder(orderId, courierId);
        firstAccept.then().statusCode(200);

        Response secondAccept = acceptOrder(orderId, courierId);
        secondAccept.then()
                .statusCode(409)
                .body("message", equalTo("Этот заказ уже в работе"));
    }

    @AfterEach
    public void cleanUp() {
        if (orderId != null) {
            OrderStepMethods.cancelOrder(orderId);
        }
        if (courierId != null) {
            CourierStepMethods.deleteCourier(courierId);
        }
    }

}