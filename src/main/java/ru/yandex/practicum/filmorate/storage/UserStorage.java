package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;

public interface UserStorage {
    void delete(Long id);

    void save(User user);

    User get(Long id);

    User update(User user);

    Collection<User> findAll();
}
