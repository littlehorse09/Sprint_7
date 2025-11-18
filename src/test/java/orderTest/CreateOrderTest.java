package orderTest;

import static org.hamcrest.CoreMatchers.*;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import order.Client;
import order.Order;
import order.OrderStepMethods;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class CreateOrderTest extends Client {
    private static final String FIRST_NAME = "Олеся";
    private static final String LAST_NAME = "Саломатова";
    private static final String ADDRESS = "г. Москва, ул. Жужа";
    private static final String METRO_STATION = "Спортивная";
    private static final String PHONE = "+79809998877";
    private static final int RENT_TIME = 6;
    private static final String DELIVERY_DATE = "2025-11-20";
    private static final String COMMENT = "Прокатимся";

    private String track;

    @BeforeEach
    public void setUp() {
        RestAssured.requestSpecification = requestSpec;
    }

    @ParameterizedTest(name = "colour = {0}")
    @ValueSource(strings = {"BLACK", "GREY", "BLACK, GREY", ""})
    @DisplayName("Создание заказа с цветом")
    @Description("Заказ можно создать с указанием одного или двух цветов")
    public void createOrder(String color) {
        Order order = new Order(FIRST_NAME, LAST_NAME, ADDRESS, METRO_STATION, PHONE, RENT_TIME, DELIVERY_DATE, COMMENT, new String[]{color});
        Response response = OrderStepMethods.createOrder(order);
        track = response.then().extract().path("track").toString();
        response.then().assertThat().statusCode(201).and().assertThat().body("track", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без указания цвета")
    @Description("Заказ можно создать, если не указывать цвет")
    public void createOrderWithoutColor() {
        Order order = new Order(FIRST_NAME, LAST_NAME, ADDRESS, METRO_STATION, PHONE, RENT_TIME, DELIVERY_DATE, COMMENT);
        Response response = OrderStepMethods.createOrder(order);
        track = response.then().extract().path("track").toString();
        response.then().assertThat().statusCode(201).and().assertThat().body("track", notNullValue());
    }

    @AfterEach
    public void cancelOrder() {
        OrderStepMethods.cancelOrder(track);
    }
}