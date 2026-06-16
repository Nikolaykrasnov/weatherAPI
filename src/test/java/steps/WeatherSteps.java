package steps;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class WeatherSteps {
    private WireMockServer server;
    private Response response;
    private String currentErrorType;

    @Before
    public void setUp(){
        server = new WireMockServer(8080);
        server.start();
    }

    @After
    public void tearDown(){
        server.stop();
    }

    @Given("weather service is running")
    public void weather_service_is_running(){

        server.stubFor(
                get(urlEqualTo("/current.json?q=Moscow"))
                        .willReturn(
                                aResponse()
                                        .withStatus(200)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody(("""
                                                {
                                                  "location": {
                                                    "name": "Moscow",
                                                    "country": "Russia"
                                                  },
                                                  "current": {
                                                    "temp_c": 25
                                                  }
                                                }
                                                """))
                        )
        );
        server.stubFor(
                get(urlEqualTo("/current.json?q=London"))
                        .willReturn(
                                aResponse()
                                        .withStatus(200)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody("""
                                    {
                                      "location":{
                                        "name":"London",
                                        "country":"United Kingdom"
                                      },
                                      "current":{
                                        "temp_c":18
                                      }
                                    }
                                    """)
                        )
        );
        server.stubFor(
                get(urlEqualTo("/current.json?q=Paris"))
                        .willReturn(
                                aResponse()
                                        .withStatus(200)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody("""
                                    {
                                      "location":{
                                        "name":"Paris",
                                        "country":"France"
                                      },
                                      "current":{
                                        "temp_c":22
                                      }
                                    }
                                    """)
                        )
        );
        server.stubFor(
                get(urlEqualTo("/current.json?q=Berlin"))
                        .willReturn(
                                aResponse()
                                        .withStatus(200)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody("""
                                    {
                                      "location":{
                                        "name":"Berlin",
                                        "country":"Germany"
                                      },
                                      "current":{
                                        "temp_c":15
                                      }
                                    }
                                    """)
                        )
        );
    }

    @When("user requests weather for {string}")
    public void user_requests_weather_for(String city) {

        response =
                given()
                        .when()
                        .get("http://localhost:8080/current.json?q=" + city);
    }

    @Then("response status should be {int}")
    public void response_status_should_be(Integer statusCode) {

        response.then()
                .statusCode(statusCode);
    }
    @Step("Проверка города {city}")
    @Then("city name should be {string}")
    public void city_name_should_be(String city) {

        response.then()
                .body("location.name", equalTo(city));
    }
    @Step("Проверка страны {country}")
    @Then("country should be {string}")
    public void country_should_be(String country) {

        response.then()
                .body("location.country",
                        equalTo(country));
    }

    @Step("Проверка температуры {temperature}")
    @Then("temperature should be {int}")
    public void temperature_should_be(Integer temperature) {

        response.then()
                .body("current.temp_c",
                        equalTo(temperature));
    }

    @Given("error response {string} is configured")
    public void error_response_is_configured(String errorType) {

        currentErrorType = errorType;

        String body = switch (errorType) {

            case "no-city" -> """
                {
                  "error": {
                    "code": 1003,
                    "message": "Parameter q not provided."
                  }
                }
                """;

            case "wrong-city" -> """
                {
                  "error": {
                    "code": 1006,
                    "message": "No matching location found."
                  }
                }
                """;

            case "invalid-key" -> """
                {
                  "error": {
                    "code": 2006,
                    "message": "API key is invalid."
                  }
                }
                """;

            default -> """
                {
                  "error": {
                    "code": 9999,
                    "message": "Internal application error."
                  }
                }
                """;
        };

        int status = switch (errorType) {
            case "invalid-key" -> 401;
            case "internal" -> 500;
            default -> 400;
        };

        server.stubFor(
                get(urlEqualTo("/error"))
                        .willReturn(
                                aResponse()
                                        .withStatus(status)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody(body)
                        )
        );
    }
    @When("user sends invalid request")
    public void user_sends_invalid_request() {

        response =
                given()
                        .when()
                        .get("http://localhost:8080/error");
    }

    @Step("Проверка кода ошибки {expectedCode}")
    @Then("error code should be {int}")
    public void error_code_should_be(Integer expectedCode) {

        int actualCode =
                response.jsonPath()
                        .getInt("error.code");

        System.out.println(
                "Expected error code: " + expectedCode +
                        ", Actual error code: " + actualCode
        );

        response.then()
                .body("error.code",
                        equalTo(expectedCode));
    }
}
