package praktikum;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import ru.praktikum.Login;
import ru.praktikum.Orders;
import ru.praktikum.Users;

import java.util.List;
import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;

public class TestUtils {

    private String createdEmail;
    private String createdPassword;
    private String createdName;
    private String accessToken;
    private final Random random = new Random();

    // Настройка URL
    public void setupUrl() {
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";
    }

    // Генерация уникальных данных
    public void generateUserData() {
        int rand = random.nextInt(10000);
        this.createdEmail = "vladtiai" + rand + "@yandex.ru";
        this.createdPassword = "pass" + rand;
        this.createdName = "vlad" + rand;
    }

    // Регистрация пользователя
    public Response createUser(String email, String password, String name) {
        Users userJson = new Users(email, password, name);

        Response response = given()
                .header("Content-Type", "application/json")
                .body(userJson)
                .post("/api/auth/register");

        if (response.statusCode() == 200) {
            this.accessToken = response.jsonPath().getString("accessToken");
        }

        return response;
    }

    // Логин пользователя
    public Response loginUser(String email, String password) {
        Login loginJson = new Login(email, password);
        Response response = given()
                .header("Content-Type", "application/json")
                .body(loginJson)
                .post("/api/auth/login");
        if (response.statusCode() == 200) {
            this.accessToken = response.jsonPath().getString("accessToken");
        }
        return response;
    }

    // Обновление пользователя
    public Response updateUser(String email, String password, String name, String token) {
        Users userJson = new Users(email, password, name);

            Response response = given()
                    .header("Content-Type", "application/json")
                    .header("Authorization", token)
                    .body(userJson)
                    .patch("/api/auth/user");
            return response;
    }

    // Получение id ингридиентов
    public List<String> getIngridientsHashCode(String token){

        Response response = given()
                .header("Content-Type", "application/json")
                .header("Authorization", token)
                .get("/api/ingredients");
        return response.jsonPath().getList("data._id", String.class);
    }

    // Регистрация заказа
    public Response createOrder(String token, List<String> ingredients) {
        Orders orderJson = new Orders(ingredients);

        Response response = given()
                .header("Content-Type", "application/json")
                .header("Authorization", token)
                .body(orderJson)
                .post("/api/orders");

        return response;
    }

    // Получение заказов конкретного пользователя
    public Response getOrderList(String token){

        Response response = given()
                .header("Authorization",token)
                .get("/api/orders");

        return response;
    }

    // Удаление пользователя по сохранённому токену
    public void deleteUser() {
        if (accessToken != null) {
            given()
                    .header("Authorization", accessToken)
                    .delete("/api/auth/user")
                    .then()
                    .statusCode(202)
                    .body("message", equalTo("User successfully removed"));
        }
    }

    public String getCreatedEmail()       { return createdEmail; }
    public String getCreatedPassword()    { return createdPassword; }
    public String getCreatedName()        { return createdName; }
    public String getAccessToken()        { return accessToken; }
}