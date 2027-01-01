package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.data.UserFixture;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@UsePlaywright
@DisplayName("Ошибки регистрации")
class RegistrationNegativeTest {

    @Test
    @DisplayName("Регистрация отклоняется, если пароли не совпадают")
    void shouldRejectMismatchedPasswords(Page page) {
        TestUser user = TestUser.unique();
        try (UserFixture fixture = new UserFixture(user)) {
            new LandingPage(page).open()
                    .clickRegister()
                    .fillRegistrationForm(user.username(), user.password(), user.password() + "x")
                    .clickSignUpRejected()
                    .checkThatError("Passwords should be equal");
        }
    }

    @Test
    @DisplayName("Регистрация отклоняется, если имя пользователя уже занято")
    void shouldRejectExistingUsername(Page page, @User TestUser user) {
        new LandingPage(page).open()
                .clickRegister()
                .fillRegistrationForm(user.username(), user.password(), user.password())
                .clickSignUpRejected()
                .checkThatError("Username `%s` already exists".formatted(user.username()));
    }
}
