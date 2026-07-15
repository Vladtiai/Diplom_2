package praktikum;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.Matchers.*;

public class TestGetListOrder {

    TestUtils utils = new TestUtils();
    private List<String> selectedIngredients;

    @Before
    public void setUp() {
        utils.setupUrl();

        Allure.step("Генерация тестового данных для создания пользователя", () -> {
            utils.generateUserData();
        });

        Allure.step("Создание тестового пользователя", () -> {
            utils.createUser(
                    utils.getCreatedEmail(),
                    utils.getCreatedPassword(),
                    utils.getCreatedName()
            );
        });

        Allure.step("Получение ID ингредиентов", () -> {
             List<String> allIds = utils.getIngridientsHashCode(utils.getAccessToken());
             selectedIngredients = allIds.subList(0, 2);
        });

        Allure.step("Создание заказа", () -> {
            utils.createOrder(utils.getAccessToken(), selectedIngredients);
        });
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Step("Получение списка заказов с авторизацией")
    public void getOrderListWithAuth(){
        Response response = utils.getOrderList(utils.getAccessToken());

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", not(empty()));
    }

    @Test
    @DisplayName("Получение заказов НЕавторизованного пользователя")
    @Step("Получение списка заказов без авторизацией")
    public void getOrderListWithoutAuth(){
        Response response = utils.getOrderList("");

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @After
    public void deleteUserData() {
        Allure.step("Удаление тестового пользователя", () -> {
            utils.deleteUser();
        });
    }
}
