package order;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import static constants.Constants.SCOOTER_URL;

public class Client {
    protected RequestSpecification requestSpec;

    public Client() {
        RestAssured.baseURI = SCOOTER_URL;

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(RestAssured.baseURI)
                .setContentType(ContentType.JSON)
                .build();
    }

    protected RequestSpecification getSpec() {
        return requestSpec;
    }
}