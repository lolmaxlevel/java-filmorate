package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.UserService;
import ru.yandex.practicum.filmorate.storage.InMemoryUserStorage;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserValidationTest {
    private final UserController controller = new UserController(new UserService(new InMemoryUserStorage()));

    @Test
    void rejectsEmailWithoutAtSign() {
        User user = validUser();
        user.setEmail("viewer.example.com");

        assertThrows(ValidationException.class, () -> controller.createUser(user));
    }

    @Test
    void rejectsEmptyLogin() {
        User user = validUser();
        user.setLogin("");

        assertThrows(ValidationException.class, () -> controller.createUser(user));
    }

    @Test
    void rejectsLoginWithSpace() {
        User user = validUser();
        user.setLogin("film fan");

        assertThrows(ValidationException.class, () -> controller.createUser(user));
    }

    @Test
    void usesLoginWhenNameIsEmpty() {
        User user = validUser();
        user.setName("");

        assertEquals(user.getLogin(), controller.createUser(user).getName());
    }

    @Test
    void acceptsBirthdayToday() {
        User user = validUser();

        assertEquals(user.getBirthday(), controller.createUser(user).getBirthday());
    }

    @Test
    void rejectsBirthdayTomorrow() {
        User user = validUser();
        user.setBirthday(LocalDate.now().plusDays(1));

        assertThrows(ValidationException.class, () -> controller.createUser(user));
    }

    private User validUser() {
        User user = new User();
        user.setEmail("viewer@example.com");
        user.setLogin("viewer");
        user.setBirthday(LocalDate.now());
        return user;
    }
}
