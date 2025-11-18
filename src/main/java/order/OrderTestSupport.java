package order;

public class OrderTestSupport {
        public String createOrderAndGetId() {
            Order order = new Order("Олеся", "Саломатова", "г. Москва, ул. Жужа", "Спортивная", "+79998887766",
                    6, "2025-11-18", "Комментарий", new String[]{"BLACK"});

            return OrderStepMethods.createOrder(order)
                    .then()
                    .extract()
                    .path("track")
                    .toString();
        }
    }


