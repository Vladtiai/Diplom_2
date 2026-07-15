package praktikum;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;

public class TestUpdateUser {

    TestUtils utils = new TestUtils();

    private String newEmail;
    private String newPassword;
    private String newName;

    @Before
    public void setUpForTestUpdate(){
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

        this.newEmail = "upd_" + utils.getCreatedEmail();
        this.newPassword = "upd_" + utils.getCreatedPassword();
        this.newName = "upd_" + utils.getCreatedName();
    }

    @Test
    @DisplayName("Изменение данных пользователя c авторизацией")
    public void updateUserDataWithAuth(){
        updateEmailWithAuth();
        updatePasswordWithAuth();
        updateNameWithAuth();
        updateAllWithAuth();
    }

    @Step("Изменение email пользователя с авторизацией")
    private void updateEmailWithAuth() {
        assertUpdateSuccess(
                newEmail,
                utils.getCreatedPassword(),
                utils.getCreatedName(),
                utils.getAccessToken(),
                newEmail,
                utils.getCreatedName()
        );
    }

    @Step("Изменение пароля пользователя с авторизацией")
    private void updatePasswordWithAuth() {
        assertUpdateSuccess(
                utils.getCreatedEmail(),
                newPassword,
                utils.getCreatedName(),
                utils.getAccessToken(),
                utils.getCreatedEmail(),
                utils.getCreatedName()
        );
    }

    @Step("Изменение имени пользователя с авторизацией")
    private void updateNameWithAuth() {
        assertUpdateSuccess(
                utils.getCreatedEmail(),
                utils.getCreatedPassword(),
                newName,
                utils.getAccessToken(),
                utils.getCreatedEmail(),
                newName
        );
    }

    @Step("Изменение всех данных с авторизацией")
    private void updateAllWithAuth() {
        assertUpdateSuccess(
                newEmail,
                newPassword,
                newName,
                utils.getAccessToken(),
                newEmail,
                newName
        );
    }

    @Test
    @DisplayName("Изменение данных пользователя без авторизации")
    public void updateUserDataWithoutAuth(){
        updateEmailWithoutAuth();
        updatePasswordWithoutAuth();
        updateNameWithoutAuth();
        updateAllWithoutAuth();
    }

    @Step("Изменение email пользователя без авторизацией")
    private void updateEmailWithoutAuth() {
        assertUpdateFails(
                newEmail,
                utils.getCreatedPassword(),
                utils.getCreatedName(),
                ""
        );
    }

    @Step("Изменение пароля пользователя без авторизации")
    private void updatePasswordWithoutAuth() {
        assertUpdateFails(
                utils.getCreatedEmail(),
                newPassword,
                utils.getCreatedName(),
                ""
        );
    }

    @Step("Изменение имени пользователя без авторизации")
    private void updateNameWithoutAuth() {
        assertUpdateFails(
                utils.getCreatedEmail(),
                utils.getCreatedPassword(),
                newName,
                ""
        );
    }

    @Step("Изменение всех данных без авторизации")
    private void updateAllWithoutAuth() {
        assertUpdateFails(
                newEmail,
                newPassword,
                newName,
                ""
        );
    }

    private void assertUpdateSuccess(String email, String password, String name, String token,
                                     String expectedEmail, String expectedName) {
        Response response = utils.updateUser(email, password, name, token);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(expectedEmail))
                .body("user.name", equalTo(expectedName));
    }

    private void assertUpdateFails(String email, String password, String name, String token) {
        Response response = utils.updateUser(email, password, name, token);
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
