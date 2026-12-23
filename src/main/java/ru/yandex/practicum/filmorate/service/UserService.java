package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.time.LocalDate;
import java.util.Collection;

@Service
@Slf4j
public class UserService {
    private final UserStorage userStorage;

    public UserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public void deleteUser(Long userId) {
        userStorage.delete(userId);
    }

    public void createUser(User user) {
        checkUser(user);
        userStorage.save(user);
    }

    public User getUser(Long userId) {
        return userStorage.get(userId);
    }

    public User updateUser(User user) {
        if (user.getId() == null) {
            throw validationError("Id должен быть указан");
        }
        checkUser(user);
        User existingUser = userStorage.get(user.getId());
        user.setFriends(existingUser.getFriends());
        return userStorage.update(user);
    }

    public Collection<User> getUsers() {
        return userStorage.findAll();
    }

    public void addFriend(Long userId, Long friendId) {
        User user = userStorage.get(userId);
        User friend = userStorage.get(friendId);
        user.getFriends().add(friendId);
        friend.getFriends().add(userId);
        log.debug("Добавление в друзья: userId={}, friendId={}", userId, friendId);
    }

    public void removeFriend(Long userId, Long friendId) {
        User user = userStorage.get(userId);
        User friend = userStorage.get(friendId);
        user.getFriends().remove(friendId);
        friend.getFriends().remove(userId);
        log.debug("Удаление из друзей: userId={}, friendId={}", userId, friendId);
    }

    public Collection<User> getFriends(Long userId) {
        User user = userStorage.get(userId);
        return user.getFriends().stream().map(userStorage::get).toList();
    }

    public Collection<User> getSharedFriends(Long user1Id, Long user2Id) {
        User user1 = userStorage.get(user1Id);
        User user2 = userStorage.get(user2Id);
        return user1.getFriends().stream().filter(user2.getFriends()::contains).map(userStorage::get).toList();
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

    private ValidationException validationError(String message) {
        log.warn(message);
        return new ValidationException(message);
    }
}
