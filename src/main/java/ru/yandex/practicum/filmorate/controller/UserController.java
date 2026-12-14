package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {
    private final Map<Long, User> users = new HashMap<>();

    @GetMapping
    Collection<User> findAll() {
        return users.values();
    }

    @PostMapping
    User createUser(@RequestBody User newUser) {
        checkUser(newUser);
        newUser.setId(getNextId());
        users.put(newUser.getId(), newUser);
        log.info("Создан пользователь с id={}", newUser.getId());
        return newUser;
    }

    @PutMapping
    User update(@RequestBody User newUser) {
        if (newUser.getId() == null) {
            throw validationError("Id должен быть указан");
        }
        if (!users.containsKey(newUser.getId())) {
            log.warn("Пользователь с id = {} не найден", newUser.getId());
            throw new NotFoundException("Пользователь с id = " + newUser.getId() + " не найден");
        }
        checkUser(newUser);
        users.put(newUser.getId(), newUser);
        log.info("Обновлён пользователь с id={}", newUser.getId());
        return newUser;
    }

    private void checkUser(User newUser) {
        String email = newUser.getEmail();
        if (email == null || !email.contains("@")) {
            throw validationError("электронная почта не может быть пустой и должна содержать символ @");
        }
        String login = newUser.getLogin();
        if (login == null || login.isBlank() || login.contains(" ")) {
            throw validationError("логин не может быть пустым и содержать пробелы");
        }
        LocalDate birthday = newUser.getBirthday();
        if (birthday != null && birthday.isAfter(LocalDate.now())) {
            throw validationError("дата рождения не может быть в будущем");
        }
        if (newUser.getName() == null || newUser.getName().isBlank()) {
            newUser.setName(login);
        }
    }

    private ConditionsNotMetException validationError(String message) {
        log.warn(message);
        return new ConditionsNotMetException(message);
    }

    private long getNextId() {
        long currentMaxId = users.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}
