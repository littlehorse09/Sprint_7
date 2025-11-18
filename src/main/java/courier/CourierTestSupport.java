package courier;

public class CourierTestSupport {
    public String createCourierAndGetId() {
        Courier courier = new Courier("login" + System.currentTimeMillis(), "pass", "Имя");
        CourierStepMethods.createCourier(courier);

        return CourierStepMethods.loginCourier(courier)
                .then()
                .extract()
                .path("id")
                .toString();
    }
}