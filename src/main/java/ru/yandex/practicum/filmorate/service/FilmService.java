package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.FilmStorage;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;

@Service
@Slf4j
public class FilmService {
    private static final LocalDate EARLIEST_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private static final int MAX_DESCRIPTION_LENGTH = 200;

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    @Autowired
    public FilmService(FilmStorage filmStorage, UserStorage userStorage) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
    }

    public void deleteFilm(Long filmId) {
        filmStorage.delete(filmId);
    }

    public void createFilm(Film film) {
        checkFilm(film);
        filmStorage.save(film);
    }

    public Film getFilm(Long filmId) {
        return filmStorage.get(filmId);
    }

    public Film updateFilm(Film film) {
        if (film.getId() == null) {
            throw validationError("Id должен быть указан");
        }
        checkFilm(film);
        Film existingFilm = filmStorage.get(film.getId());
        film.setLikes(existingFilm.getLikes());
        return filmStorage.update(film);
    }

    public Collection<Film> getFilms() {
        return filmStorage.findAll();
    }

    public void addLike(Long filmId, Long userId) {
        Film film = filmStorage.get(filmId);
        // проверяем что пользователь существует
        userStorage.get(userId);
        film.getLikes().add(userId);
        log.debug("Добавление лайка: filmId={}, userId={}", filmId, userId);
    }

    public void removeLike(Long filmId, Long userId) {
        Film film = filmStorage.get(filmId);
        userStorage.get(userId);
        film.getLikes().remove(userId);
        log.debug("Удаление лайка: filmId={}, userId={}", filmId, userId);
    }

    public Collection<Film> getPopular(int count) {
        if (count < 0) {
            throw validationError("Количество фильмов не может быть отрицательным");
        }
        // сортируем по количеству лайков
        return filmStorage.findAll().stream().sorted(
                Comparator.comparingInt((Film f) -> f.getLikes().size()).reversed()
        ).limit(count).toList();
    }

    private void checkFilm(Film newFilm) {
        if (newFilm.getName() == null || newFilm.getName().isBlank()) {
            throw validationError("Название не может быть пустым");
        }
        String description = newFilm.getDescription();
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw validationError("Длина описания больше 200 символов");
        }
        if (newFilm.getReleaseDate() == null || newFilm.getReleaseDate().isBefore(EARLIEST_RELEASE_DATE)) {
            throw validationError("Фильм не может быть раньше рождения кино");
        }
        Double duration = newFilm.getDuration();
        if (duration == null || duration <= 0 || !Double.isFinite(duration)) {
            throw validationError("Продолжительность фильма должна быть больше 0");
        }
    }

    private ValidationException validationError(String message) {
        log.warn(message);
        return new ValidationException(message);
    }
}
