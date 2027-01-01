package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;
import io.student.rangiffler.ui.component.CredentialsForm;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class RegistrationPage {
  public static final String URL = TestConfig.authUrl() + "/register";
  private final Page page;
  private final CredentialsForm credentials;
  private final Locator signUp;
  private final Locator error;
  private final Locator success;
  private final Locator signIn;

  public RegistrationPage(Page page) {
    this.page = page;
    this.credentials = new CredentialsForm(page);
    this.signUp = page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Sign up").setExact(true));
    this.error = page.locator(".form__error");
    this.success = page.getByText("Congratulations! You've registered!",
        new Page.GetByTextOptions().setExact(true));
    this.signIn = page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Sign in").setExact(true));
  }

  public RegistrationPage fillRegistrationForm(String username, String password, String passwordConfirmation) {
    Allure.step("Заполнить форму регистрации", () -> {
      credentials.fillCredentials(username, password);
      page.fill("input[name='passwordSubmit']", passwordConfirmation);
    });
    return this;
  }

  @Step("Нажать Sign up")
  public RegistrationPage clickSignUp() {
    signUp.click();
    return this;
  }

  @Step("Отправить форму регистрации с ожиданием отказа")
  public RegistrationPage clickSignUpRejected() {
    return clickSignUp();
  }

  @Step("Проверить ошибку регистрации «{expectedMessage}»")
  public RegistrationPage checkThatError(String expectedMessage) {
    assertThat(error).isVisible();
    assertThat(error).hasText(expectedMessage);
    return this;
  }

  @Step("Проверить успешную регистрацию")
  public RegistrationPage checkThatRegistrationSucceeded() {
    assertThat(success).isVisible();
    assertThat(signIn).isVisible();
    return this;
  }

  @Step("Нажать Sign in после регистрации")
  public LandingPage clickSignIn() {
    signIn.click();
    return new LandingPage(page);
  }
}
