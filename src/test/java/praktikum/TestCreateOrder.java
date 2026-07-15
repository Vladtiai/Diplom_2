package praktikum;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;

public class TestCreateOrder {

    TestUtils utils = new TestUtils();

    private List<String> ingredientIds;
    private String incorrectIngredient = "incorrect";

    @Before
    public void setUpForCreateUser() {
        utils.setupUrl();
        Allure.step("Генерация тестового данных для создания пользователя", () -> {
                    utils.generateUserData();
                });

        Allure.step("Создание тестового пользователя", () -> {
                    utils.createUser(
                            utils.getCreatedEmail(),
                            utils.getCreatedPassword(),
                            utils.getCreatedName());
                });

        Allure.step("Получение ID ингридиентов", () -> {
            ingredientIds = utils.getIngridientsHashCode(utils.getAccessToken());

            if (ingredientIds.size() < 3) {
                throw new IllegalStateException("Недостаточно ингредиентов для тестов (нужно минимум 3)");
            }
        });
    }

    @Test
    @DisplayName("Создание заказа с авторизацией + ингридиентами")
    @Step("Создание заказа с авторизацией + ингридиентами")
    public void createOrdersWithAuth(){
        List<String> ingridientsList = ingredientIds.subList(0,3);
        Response response = utils.createOrder(utils.getAccessToken(), ingridientsList);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Step("Создание заказа без авторизации")
    public void createOrdersWithoutAuth(){
        List<String> ingridientsList = ingredientIds.subList(0,3);;
        Response response = utils.createOrder("", ingridientsList);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Step("Создание заказа с неверным хешем ингредиента")
    public void createOrdersWithIncorrectHash(){
        List<String> ingridientsList = List.of(
                ingredientIds.get(0),
                ingredientIds.get(1),
                incorrectIngredient
        );

        Response response = utils.createOrder(utils.getAccessToken(), ingridientsList);

        response.then()
                .statusCode(500)
                .body(containsString("Internal Server Error"));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Step("Создание заказа без ингредиентов")
    public void createOrdersWithoutIngridients(){
        List<String> ingridientsList = List.of();
        Response response = utils.createOrder(utils.getAccessToken(), ingridientsList);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false));
    }

    @After
    public void deleteUserData() {
        Allure.step("Удаление тестового пользователя", () -> {
            utils.deleteUser();
        });
    }

}
