package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.service.FilmService;
import ru.yandex.practicum.filmorate.storage.InMemoryFilmStorage;
import ru.yandex.practicum.filmorate.storage.InMemoryUserStorage;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilmValidationTest {
    private final FilmController controller = new FilmController(
            new FilmService(new InMemoryFilmStorage(), new InMemoryUserStorage()));

    @Test
    void acceptsEarliestReleaseDateAndMaximumDescriptionLength() {
        Film film = validFilm();
        film.setDescription("а".repeat(200));

        assertDoesNotThrow(() -> controller.createFilm(film));
    }

    @Test
    void rejectsDescriptionOver200Characters() {
        Film film = validFilm();
        film.setDescription("а".repeat(201));

        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsBlankName() {
        Film film = validFilm();
        film.setName(" ");

        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsReleaseBeforeEarliestDate() {
        Film film = validFilm();
        film.setReleaseDate(film.getReleaseDate().minusDays(1));

        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsMissingReleaseDate() {
        Film film = validFilm();
        film.setReleaseDate(null);

        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsZeroDuration() {
        Film film = validFilm();
        film.setDuration(0.0);

        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    private Film validFilm() {
        Film film = new Film();
        film.setName("Фильм");
        film.setReleaseDate(LocalDate.of(1895, 12, 28));
        film.setDuration(1.0);
        return film;
    }
}
