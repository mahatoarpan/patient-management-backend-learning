import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.Matchers.*;

public class PatientIntegrationTest {
    
    public static String token = "";
    
    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = "http://localhost:8080/";
        token = fetchToken();
    }
    
    @Test
    public void shouldReturnPatientsWithValidToken(){
        Response response = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when().get("/api/patients")
                .then().statusCode(200)
                .body("count", notNullValue())
                .body("count", greaterThanOrEqualTo(0))
                .body("value", notNullValue())
                .body("value", isA(List.class))
                .extract().response();
        
        int count = response.jsonPath().getInt("count");
        List<?> value = response.jsonPath().getList("value");
        
        Assertions.assertEquals(count, value.size());
                        
    }
    
    private static String fetchToken() {
        String loginPayload = """
                {
                    "email": "testuser@test.com",
                    "password": "password123"
                }
                """;

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(loginPayload)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract().response();
        return response.jsonPath().getString("token");
    }
}
