package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.ProfilePage;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

@UsePlaywright
@DisplayName("Профиль пользователя")
class ProfileTest {

    @Test
    @DisplayName("Имя и фамилия сохраняются после перезагрузки профиля")
    void shouldSaveFirstNameAndSurname(Page page, @User TestUser user) {
        loginAndOpenProfile(page, user)
                .fillProfileForm("Anna", "Petrova")
                .clickSave()
                .reload()
                .checkThatFirstName("Anna")
                .checkThatSurname("Petrova");
    }

    @Test
    @DisplayName("Пользователь может сменить сохранённую страну с Франции на Канаду")
    void shouldChangeLocation(Page page, @User TestUser user) {
        loginAndOpenProfile(page, user)
                .selectLocation("France")
                .clickSave()
                .reload()
                .checkThatLocation("France")
                .selectLocation("Canada")
                .clickSave()
                .reload()
                .checkThatLocation("Canada");
    }

    @Test
    @DisplayName("Загруженный аватар сохраняется после перезагрузки профиля")
    void shouldSaveAvatar(Page page, @User TestUser user) throws IOException {
        Path avatar = new ClassPathResource("images/avatar.png").getFile().toPath();
        loginAndOpenProfile(page, user)
                .uploadAvatar(avatar)
                .checkThatAvatarMatches(avatar)
                .clickSave()
                .reload()
                .checkThatAvatarMatches(avatar);
    }

    @Test
    @DisplayName("Reset возвращает сохранённые имя, фамилию и страну")
    void shouldResetUnsavedChanges(Page page, @User TestUser user) {
        loginAndOpenProfile(page, user)
                .fillProfileForm("Anna", "Petrova")
                .selectLocation("France")
                .clickSave()
                .reload()
                .checkThatFirstName("Anna")
                .checkThatSurname("Petrova")
                .checkThatLocation("France")
                .fillProfileForm("Ivan", "Smirnov")
                .selectLocation("Canada")
                .checkThatFirstName("Ivan")
                .checkThatSurname("Smirnov")
                .checkThatLocation("Canada")
                .clickReset()
                .checkThatFirstName("Anna")
                .checkThatSurname("Petrova")
                .checkThatLocation("France");
    }

    private ProfilePage loginAndOpenProfile(Page page, TestUser user) {
        return new LandingPage(page).open()
                .clickLogin()
                .fillLoginForm(user.username(), user.password())
                .clickSignIn()
                .clickProfile()
                .checkThatUsername(user.username());
    }
}
