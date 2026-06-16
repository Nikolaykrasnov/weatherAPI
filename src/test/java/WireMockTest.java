import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class WireMockTest {

    @Test
    void firstStubTest(){
        WireMockServer server = new WireMockServer(8080);
        server.start();

        server.stubFor(
                get(urlEqualTo("/weather"))
                        .willReturn(
                                aResponse()
                                        .withStatus(200)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody("""
                                                {
                                                "city":"Moscow"
                                                }
                                                """)
                        )
        );

        Response response =
                given()
                        .when()
                        .get("http://localhost:8080/weather");
        response.then()
                .statusCode(200)
                .body("city", equalTo("Moscow"));

        System.out.println("WireMock started");
        server.stop();
    }
}
