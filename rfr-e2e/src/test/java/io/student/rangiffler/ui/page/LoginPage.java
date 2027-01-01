package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.CredentialsForm;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class LoginPage {
  public static final String URL = TestConfig.authUrl() + "/login";
  private final Page page;
  private final CredentialsForm credentials;
  private final Locator signIn;
  private final Locator loginError;

  public LoginPage(Page page) {
    this.page = page;
    this.credentials = new CredentialsForm(page);
    this.loginError = page.locator(".form__error");
    this.signIn = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Sign in").setExact(true));
  }

  public LoginPage fillLoginForm(String username, String password) {
    Allure.step("Заполнить форму входа", () -> {
      credentials.fillCredentials(username, password);
    });
    return this;
  }

  @Step("Нажать Sign in")
  public MainPage clickSignIn() {
    submitLoginForm();
    return new MainPage(page);
  }

  @Step("Нажать Sign in с неверными учётными данными")
  public LoginPage clickSignInExpectingError() {
    submitLoginForm();
    return this;
  }

  @Step("Проверить ошибку входа: {expectedMessage}")
  public LoginPage checkThatLoginError(String expectedMessage) {
    assertThat(loginError).isVisible();
    assertThat(loginError).hasText(expectedMessage);
    return this;
  }

  private void submitLoginForm() {
    signIn.click();
  }
}
