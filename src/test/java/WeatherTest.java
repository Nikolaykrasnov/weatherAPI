import org.junit.jupiter.api.Test;
import io.restassured.response.Response;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class WeatherTest {
    private static final String API_KEY = "9612d558fb0f4190a36113528261306";

    private Response getWeather(String city) {

        return given()
                .queryParam("key", API_KEY)
                .queryParam("q", city)
                .when()
                .get("https://api.weatherapi.com/v1/current.json");
    }
    @ParameterizedTest
    @CsvSource({
            "Moscow, Russia", "London, United Kingdom",
            "Berlin, Germany", "Paris, France"})

    void weatherTest(String city, String country){

        Response response = getWeather(city);

        response.then()
                .statusCode(200)
                .body("location.name", equalTo(city))
                .body("location.country",equalTo(country));


        double temp =
                response.jsonPath()
                        .getDouble("current.temp_c");


        System.out.println("City: " + city);
        System.out.println("Temperature: " + temp);
    }

}
