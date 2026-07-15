package praktikum;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;

public class TestCreateUser {

    TestUtils utils = new TestUtils();

    @Before
    public void setUpForCreateUser() {
        utils.setupUrl();

        Allure.step("Генерация тестового данных для создания пользователя", () -> {
            utils.generateUserData();
        });
    }

    @Test
    @DisplayName("Создание тестового пользователя")
    public void createUserDuplicate() {
        createUniqueUser();
        createDuplicateUser();
    }

    @Step("Создание уникального пользователя")
    private void createUniqueUser() {
            Response response = utils.createUser(
                    utils.getCreatedEmail(),
                    utils.getCreatedPassword(),
                    utils.getCreatedName());

            response.then()
                    .statusCode(200)
                    .body("success", equalTo(true))
                    .body("user.email", equalTo(utils.getCreatedEmail()));
    }

    @Step("Создание дубликата пользователя")
    private void createDuplicateUser() {
        Response responseSecond = utils.createUser(
                utils.getCreatedEmail(),
                utils.getCreatedPassword(),
                utils.getCreatedName());

        responseSecond.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Cоздать пользователя и не заполнить одно из обязательных полей")
    public void createUserWithoutMandatoryFields(){
        createUserWithoutEmail();
        createUserWithoutPassword();
        createUserWithoutName();
    }

    @Step("Cоздать пользователя без Email")
    private void createUserWithoutEmail() {
        assertCreateUserFails("", utils.getCreatedPassword(), utils.getCreatedName());
    }


    @Step("Cоздать пользователя без пароля")
    private void createUserWithoutPassword() {
        assertCreateUserFails(utils.getCreatedEmail(), "", utils.getCreatedName());
    }

    @Step("Cоздать пользователя без имени")
    private void createUserWithoutName() {
        assertCreateUserFails(utils.getCreatedEmail(), utils.getCreatedPassword(), "");
    }

    private void assertCreateUserFails(String email, String password, String name) {
        Response response = utils.createUser(email, password, name);
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @After
    public void deleteUserData() {
        Allure.step("Удаление тестового пользователя", () -> {
            utils.deleteUser();
        });
    }

}
