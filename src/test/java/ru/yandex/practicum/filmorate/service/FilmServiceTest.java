package ru.yandex.practicum.filmorate.service;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.InMemoryFilmStorage;
import ru.yandex.practicum.filmorate.storage.InMemoryUserStorage;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilmServiceTest {
    private final InMemoryUserStorage userStorage = new InMemoryUserStorage();
    private final FilmService filmService = new FilmService(new InMemoryFilmStorage(), userStorage);

    @Test
    void acceptsOnlyOneLikePerUser() {
        User user = createUser("alice");
        Film film = createFilm("First film");

        filmService.addLike(film.getId(), user.getId());
        filmService.addLike(film.getId(), user.getId());

        assertEquals(Set.of(user.getId()), filmService.getFilm(film.getId()).getLikes());
    }

    @Test
    void removesOnlyRequestedLike() {
        User first = createUser("alice");
        User second = createUser("bob");
        Film film = createFilm("First film");
        filmService.addLike(film.getId(), first.getId());
        filmService.addLike(film.getId(), second.getId());

        filmService.removeLike(film.getId(), first.getId());
        filmService.removeLike(film.getId(), first.getId());

        assertEquals(Set.of(second.getId()), filmService.getFilm(film.getId()).getLikes());
    }

    @Test
    void rejectsLikesForMissingUsersOrFilms() {
        User user = createUser("alice");
        Film film = createFilm("First film");
        Long unknownUserId = user.getId() + 1;
        Long unknownFilmId = film.getId() + 1;

        assertThrows(NotFoundException.class, () -> filmService.addLike(film.getId(), unknownUserId));
        assertThrows(NotFoundException.class, () -> filmService.addLike(unknownFilmId, user.getId()));
        assertThrows(NotFoundException.class, () -> filmService.removeLike(film.getId(), unknownUserId));
        assertThrows(NotFoundException.class, () -> filmService.removeLike(unknownFilmId, user.getId()));
        assertTrue(filmService.getFilm(film.getId()).getLikes().isEmpty());
    }

    @Test
    void sortsPopularFilmsByLikesAndRespectsCount() {
        User first = createUser("alice");
        User second = createUser("bob");
        Film unpopular = createFilm("Unpopular");
        Film popular = createFilm("Popular");
        Film average = createFilm("Average");
        filmService.addLike(popular.getId(), first.getId());
        filmService.addLike(popular.getId(), second.getId());
        filmService.addLike(average.getId(), first.getId());

        assertEquals(List.of(popular, average), filmService.getPopular(2));
        assertEquals(List.of(popular, average, unpopular), filmService.getPopular(10));
        assertTrue(filmService.getPopular(0).isEmpty());
    }

    @Test
    void preservesLikesWhenUpdatingFilm() {
        User user = createUser("alice");
        Film film = createFilm("First film");
        filmService.addLike(film.getId(), user.getId());

        Film updated = validFilm("Updated film");
        updated.setId(film.getId());
        filmService.updateFilm(updated);

        Film saved = filmService.getFilm(film.getId());
        assertEquals("Updated film", saved.getName());
        assertEquals(Set.of(user.getId()), saved.getLikes());
    }

    private Film createFilm(String name) {
        Film film = validFilm(name);
        filmService.createFilm(film);
        return film;
    }

    private Film validFilm(String name) {
        Film film = new Film();
        film.setName(name);
        film.setReleaseDate(LocalDate.of(2000, 1, 1));
        film.setDuration(90.0);
        return film;
    }

    private User createUser(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        userStorage.save(user);
        return user;
    }
}
