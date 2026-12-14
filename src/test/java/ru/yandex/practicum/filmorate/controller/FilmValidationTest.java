package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilmValidationTest {
    private final FilmController controller = new FilmController();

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

        assertThrows(ConditionsNotMetException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsBlankName() {
        Film film = validFilm();
        film.setName(" ");

        assertThrows(ConditionsNotMetException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsReleaseBeforeEarliestDate() {
        Film film = validFilm();
        film.setReleaseDate(film.getReleaseDate().minusDays(1));

        assertThrows(ConditionsNotMetException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsMissingReleaseDate() {
        Film film = validFilm();
        film.setReleaseDate(null);

        assertThrows(ConditionsNotMetException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsZeroDuration() {
        Film film = validFilm();
        film.setDuration(0.0);

        assertThrows(ConditionsNotMetException.class, () -> controller.createFilm(film));
    }

    private Film validFilm() {
        Film film = new Film();
        film.setName("Фильм");
        film.setReleaseDate(LocalDate.of(1895, 12, 28));
        film.setDuration(1.0);
        return film;
    }
}
