package praktikum;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;

public class TestAuthUser {

    TestUtils utils = new TestUtils();

    @Before
    public void setUpForAuthUser(){
        utils.setupUrl();

        Allure.step("Генерация тестового данных для создания пользователя", () -> {
                    utils.generateUserData();
                });

        Allure.step("Создание пользователя", () -> {
            utils.createUser(
                    utils.getCreatedEmail(),
                    utils.getCreatedPassword(),
                    utils.getCreatedName());
        });
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    public void authUserSuccessful(){
        Response response = utils.loginUser(
                utils.getCreatedEmail(),
                utils.getCreatedPassword());

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    public void authUserUnsuccessful(){
        authUserWithWrongEmail();
        authUserWithWrongPassword();
    }

    @Step("Логин с неверным Email")
    private void authUserWithWrongEmail(){
        Response response = utils.loginUser(
                "wrongemail@gmail.com",
                utils.getCreatedPassword());

        response.then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Step("Логин с неверным  паролем")
    private void authUserWithWrongPassword(){
        Response response = utils.loginUser(
                utils.getCreatedEmail(),
                "wrongpassword");

        response.then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @After
    public void deleteUserData() {
        Allure.step("Удаление тестового пользователя", () -> {
            utils.deleteUser();
        });
    }
}
