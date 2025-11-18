package orderTest;

import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import order.Client;
import order.OrderStepMethods;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.List;


public class GetOrderListTest extends Client {
    private OrderStepMethods orderStepMethods;

    @BeforeEach
    public void setUp() {
        RestAssured.requestSpecification = requestSpec;
        orderStepMethods = new OrderStepMethods();
    }

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверка, что в тело ответа возвращается список заказов")
    public void getOrderList() {
        ValidatableResponse responseCreate = orderStepMethods.getOrderList();
        int actualStatusCodeCreate = responseCreate.extract().statusCode();
        List<HashMap> orderBody = responseCreate.extract().path("orders");
        assertTrue(actualStatusCodeCreate == 200, "Статус код не равен 200");
        assertTrue(!orderBody.isEmpty(), "Список заказов пуст");
    }
}