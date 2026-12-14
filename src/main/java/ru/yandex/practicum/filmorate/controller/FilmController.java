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
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/films")
@Slf4j
public class FilmController {
    private static final LocalDate EARLIEST_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private static final int MAX_DESCRIPTION_LENGTH = 200;

    private final Map<Long, Film> films = new HashMap<>();

    @GetMapping
    Collection<Film> findAll() {
        return films.values();
    }

    @PostMapping
    Film createFilm(@RequestBody Film newFilm) {
        checkFilm(newFilm);
        newFilm.setId(getNextId());
        films.put(newFilm.getId(), newFilm);
        log.info("Добавлен фильм с id={}", newFilm.getId());
        return newFilm;
    }

    @PutMapping
    Film update(@RequestBody Film newFilm) {
        if (newFilm.getId() == null) {
            throw validationError("Id должен быть указан");
        }
        if (!films.containsKey(newFilm.getId())) {
            log.warn("Фильм с id = {} не найден", newFilm.getId());
            throw new NotFoundException("Фильм с id = " + newFilm.getId() + " не найден");
        }
        checkFilm(newFilm);
        films.put(newFilm.getId(), newFilm);
        log.info("Обновлён фильм с id={}", newFilm.getId());
        return newFilm;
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

    private ConditionsNotMetException validationError(String message) {
        log.warn(message);
        return new ConditionsNotMetException(message);
    }

    private long getNextId() {
        long currentMaxId = films.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}
