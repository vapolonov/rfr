package io.student.rangiffler.ui.page;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Step;
import io.student.rangiffler.config.TestConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.regex.Pattern;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class ProfilePage {

    public static final String URL = TestConfig.frontUrl() + "/profile";
    private static final Pattern UPDATE_USER = Pattern.compile("\"operationName\"\\s*:\\s*\"UpdateUser\"");
    private final Page page;
    private final Locator firstNameInput;
    private final Locator surnameInput;
    private final Locator usernameInput;
    private final Locator location;
    private final Locator avatarInput;
    private final Locator avatar;
    private final Locator save;
    private final Locator reset;

    public ProfilePage(Page page) {
        this.page = page;
        this.firstNameInput = page.getByLabel("First Name", new Page.GetByLabelOptions().setExact(true));
        this.surnameInput = page.getByLabel("Surname", new Page.GetByLabelOptions().setExact(true));
        this.usernameInput = page.getByLabel("Username", new Page.GetByLabelOptions().setExact(true));
        this.location = page.getByRole(AriaRole.COMBOBOX,
                new Page.GetByRoleOptions().setName("Location").setExact(true));
        this.avatarInput = page.getByLabel("Update avatar", new Page.GetByLabelOptions().setExact(true));
        this.avatar = page.getByRole(AriaRole.MAIN).getByRole(AriaRole.IMG,
                new Locator.GetByRoleOptions().setName("").setExact(true));
        this.save = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save").setExact(true));
        this.reset = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Reset").setExact(true));
    }

    @Step("Открыть профиль")
    public ProfilePage open() {
        page.navigate(URL);
        return this;
    }

    @Step("Перезагрузить страницу профиля")
    public ProfilePage reload() {
        page.reload();
        return this;
    }

    @Step("Заполнить форму профиля: {firstName} {surname}")
    public ProfilePage fillProfileForm(String firstName, String surname) {
        firstNameInput.fill(firstName);
        surnameInput.fill(surname);
        return this;
    }

    @Step("Выбрать страну проживания: {country}")
    public ProfilePage selectLocation(String country) {
        location.click();
        Locator flag = page.getByRole(AriaRole.IMG,
                new Page.GetByRoleOptions().setName(country).setExact(true));
        page.getByRole(AriaRole.OPTION).filter(new Locator.FilterOptions().setHas(flag)).click();
        return this;
    }

    @Step("Загрузить аватар из файла {file}")
    public ProfilePage uploadAvatar(Path file) {
        avatarInput.setInputFiles(file);
        return this;
    }

    @Step("Сохранить профиль")
    public ProfilePage clickSave() {
        page.waitForResponse(response -> response.url().equals(TestConfig.apiUrl() + "/graphql")
                && "POST".equals(response.request().method())
                && UPDATE_USER.matcher(response.request().postData()).find(), save::click);
        return this;
    }

    @Step("Сбросить изменения профиля")
    public ProfilePage clickReset() {
        reset.click();
        return this;
    }

    @Step("Проверить имя в профиле: {expected}")
    public ProfilePage checkThatFirstName(String expected) {
        assertThat(firstNameInput).hasValue(expected);
        return this;
    }

    @Step("Проверить фамилию в профиле: {expected}")
    public ProfilePage checkThatSurname(String expected) {
        assertThat(surnameInput).hasValue(expected);
        return this;
    }

    @Step("Проверить страну проживания: {expectedCountry}")
    public ProfilePage checkThatLocation(String expectedCountry) {
        assertThat(location).hasText(expectedCountry);
        return this;
    }

    @Step("Проверить, что аватар соответствует файлу {file}")
    public ProfilePage checkThatAvatarMatches(Path file) throws IOException {
        String encoded = Base64.getEncoder().encodeToString(Files.readAllBytes(file));
        assertThat(avatar).hasAttribute("src", "data:image/png;base64," + encoded);
        return this;
    }

    @Step("Проверить имя пользователя в профиле: {username}")
    public ProfilePage checkThatUsername(String username) {
        assertThat(usernameInput).hasValue(username);
        return this;
    }
}
