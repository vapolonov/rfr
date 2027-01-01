package io.student.rangiffler.test.auth;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@UsePlaywright(LoginNegativeTest.EnglishOptions.class)
@DisplayName("Ошибки входа")
class LoginNegativeTest {
  public static final class EnglishOptions implements OptionsFactory {
    @Override
    public Options getOptions() {
      return new Options().setContextOptions(new Browser.NewContextOptions().setLocale("en-US"));
    }
  }

  @Test
  @DisplayName("Неверный пароль существующего пользователя приводит к ошибке Bad credentials")
  void shouldRejectWrongPassword(Page page, @User TestUser user) {
    new LandingPage(page).open()
        .clickLogin()
        .fillLoginForm(user.username(), user.password() + "x")
        .clickSignInExpectingError()
        .checkThatLoginError("Bad credentials");
  }

  @Test
  @DisplayName("Несуществующий пользователь получает ошибку Bad credentials")
  void shouldRejectUnknownUser(Page page) {
    TestUser unknownUser = TestUser.unique();
    new LandingPage(page).open()
        .clickLogin()
        .fillLoginForm(unknownUser.username(), unknownUser.password())
        .clickSignInExpectingError()
        .checkThatLoginError("Bad credentials");
  }
}
