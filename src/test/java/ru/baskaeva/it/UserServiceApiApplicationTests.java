package ru.baskaeva.it;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import ru.baskaeva.dto.UserCreateDTO;
import ru.baskaeva.dto.UserUpdateDTO;

import static org.hamcrest.Matchers.equalTo;

@Import(TestcontainersConfig.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserServiceApiApplicationTests {
    @LocalServerPort
    int port;

    @BeforeEach
    void init() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @Test
    void saveUserTest() {
        RestAssured
                .given()
                .contentType("application/json")
                .body(new UserCreateDTO("Mari", "mari@mail.ru", 24))
                .when()
                .post("/users")
                .then()
                .statusCode(201).assertThat().body("name", equalTo("Mari"));
    }

    @Test
    void findWhenUserExistsTest() {
        RestAssured
                .given()
                .contentType("application/json")
                .body(new UserCreateDTO("Mari", "mari@mail.ru", 24))
                .when()
                .post("/users");

        RestAssured
                .when()
                .get("/users/1")
                .then()
                .statusCode(200)
                .assertThat()
                .body("name", equalTo("Mari"));
    }

    @Test
    void findWhenUserNotExistsTest() {
        RestAssured
                .when()
                .get("/users/2")
                .then()
                .statusCode(404);
    }

    @Test
    void updateUserTest() {
        RestAssured
                .given()
                .contentType("application/json")
                .body(new UserCreateDTO("Mari", "mari@mail.ru", 24))
                .when()
                .post("/users");

        RestAssured
                .given()
                .contentType("application/json")
                .body(new UserUpdateDTO("Moira", "moira@gmail.com", 30))
                .when()
                .patch("/users/1")
                .then()
                .statusCode(200)
                .assertThat()
                .body("name", equalTo("Moira"));
    }

    @Test
    void deleteUserTest() {
        RestAssured
                .given()
                .contentType("application/json")
                .body(new UserCreateDTO("Mari", "mari@mail.ru", 24))
                .when()
                .post("/users");

        RestAssured
                .given()
                .contentType("application/json")
                .body(new UserCreateDTO("Mari", "mari@mail.ru", 24))
                .when()
                .delete("/users/1")
                .then()
                .statusCode(204);
    }
}
