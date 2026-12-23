package ru.yandex.practicum.filmorate.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.service.FilmService;

import java.util.Collection;

@RestController
@RequestMapping("/films")
@Slf4j
@RequiredArgsConstructor()
public class FilmController {
    private final FilmService filmService;

    @GetMapping
    Collection<Film> findAll() {
        return filmService.getFilms();
    }

    @PostMapping
    Film createFilm(@RequestBody Film newFilm) {
        filmService.createFilm(newFilm);
        log.info("Добавлен фильм с id={}", newFilm.getId());
        return newFilm;
    }

    @PutMapping
    Film update(@RequestBody Film newFilm) {
        filmService.updateFilm(newFilm);
        log.info("Обновлён фильм с id={}", newFilm.getId());
        return newFilm;
    }

    @GetMapping("/{id}")
    Film findById(@PathVariable Long id) {
        return filmService.getFilm(id);
    }

    @PutMapping("/{id}/like/{userId}")
    void addLike(@PathVariable Long id, @PathVariable Long userId) {
        filmService.addLike(id, userId);
    }

    @DeleteMapping("/{id}/like/{userId}")
    void removeLike(@PathVariable Long id, @PathVariable Long userId) {
        filmService.removeLike(id, userId);
    }

    @GetMapping("/popular")
    Collection<Film> findPopularFilms(@RequestParam(defaultValue = "10") int count) {
        return filmService.getPopular(count);
    }
}
