package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;

public interface FilmStorage {
    void delete(Long id);

    void save(Film film);

    Film get(Long id);

    Film update(Film film);

    Collection<Film> findAll();
}
