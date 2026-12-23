package ru.yandex.practicum.filmorate.storage;


import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
public class InMemoryUserStorage implements UserStorage {

    private final Map<Long, User> users = new HashMap<>();
    private long nextId = 1;

    @Override
    public void delete(Long id) {
        get(id);
        users.remove(id);
    }

    @Override
    public void save(User user) {
        user.setId(getNextId());
        users.put(user.getId(), user);
    }

    @Override
    public User get(Long id) {
        User user = users.get(id);
        if (user == null) {
            throw new NotFoundException("User not found: " + id);
        }
        return user;
    }

    @Override
    public User update(User user) {
        get(user.getId());
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public Collection<User> findAll() {
        return users.values();
    }

    private long getNextId() {
        return nextId++;
    }
}
