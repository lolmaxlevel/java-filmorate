package ru.yandex.practicum.filmorate.service;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.InMemoryUserStorage;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTest {
    private final UserService userService = new UserService(new InMemoryUserStorage());

    @Test
    void addsFriendInBothDirectionsWithoutDuplicates() {
        User user = createUser("alice");
        User friend = createUser("bob");

        userService.addFriend(user.getId(), friend.getId());
        userService.addFriend(user.getId(), friend.getId());

        assertEquals(List.of(friend), userService.getFriends(user.getId()));
        assertEquals(List.of(user), userService.getFriends(friend.getId()));
    }

    @Test
    void removesFriendInBothDirections() {
        User user = createUser("alice");
        User friend = createUser("bob");
        userService.addFriend(user.getId(), friend.getId());

        userService.removeFriend(user.getId(), friend.getId());
        userService.removeFriend(user.getId(), friend.getId());

        assertTrue(userService.getFriends(user.getId()).isEmpty());
        assertTrue(userService.getFriends(friend.getId()).isEmpty());
    }

    @Test
    void findsOnlyCommonFriends() {
        User first = createUser("alice");
        User second = createUser("bob");
        User common = createUser("charlie");
        User other = createUser("diana");
        userService.addFriend(first.getId(), common.getId());
        userService.addFriend(second.getId(), common.getId());
        userService.addFriend(first.getId(), other.getId());

        assertEquals(List.of(common), userService.getSharedFriends(first.getId(), second.getId()));
    }

    @Test
    void rejectsUnknownFriendWithoutChangingExistingUser() {
        User user = createUser("alice");
        Long unknownId = user.getId() + 1;

        assertThrows(NotFoundException.class, () -> userService.addFriend(user.getId(), unknownId));
        assertThrows(NotFoundException.class, () -> userService.removeFriend(user.getId(), unknownId));
        assertTrue(userService.getFriends(user.getId()).isEmpty());
    }

    @Test
    void preservesFriendsWhenUpdatingUser() {
        User user = createUser("alice");
        User friend = createUser("bob");
        userService.addFriend(user.getId(), friend.getId());

        User updated = validUser("alice");
        updated.setId(user.getId());
        updated.setName("Alice");
        userService.updateUser(updated);

        assertEquals("Alice", userService.getUser(user.getId()).getName());
        assertEquals(List.of(friend), userService.getFriends(user.getId()));
        assertEquals(List.of(updated), userService.getFriends(friend.getId()));
    }

    private User createUser(String login) {
        User user = validUser(login);
        userService.createUser(user);
        return user;
    }

    private User validUser(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        return user;
    }
}
