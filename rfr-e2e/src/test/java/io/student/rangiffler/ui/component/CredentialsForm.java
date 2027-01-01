package io.student.rangiffler.ui.component;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;

public final class CredentialsForm {
  private final Locator username;
  private final Page page;

  public CredentialsForm(Page page) {
    this.page = page;
    this.username = page.getByPlaceholder("Type your username");
  }

  public CredentialsForm fillCredentials(String username, String password) {
    Allure.step("Ввести логин и пароль", () -> {
      this.username.fill(username);
      page.fill("input[name='password']", password);
    });
    return this;
  }
}
