package ru.yandex.practicum.filmorate.storage;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
public class InMemoryFilmStorage implements FilmStorage {

    private final Map<Long, Film> films = new HashMap<>();
    private long nextId = 1;

    @Override
    public void delete(Long id) {
        get(id);
        films.remove(id);
    }

    @Override
    public void save(Film film) {
        film.setId(getNextId());
        films.put(film.getId(), film);
    }

    @Override
    public Film get(Long id) {
        Film film = films.get(id);
        if (film == null) {
            throw new NotFoundException("Film not found: " + id);
        }
        return film;
    }

    @Override
    public Film update(Film film) {
        get(film.getId());
        films.put(film.getId(), film);
        return film;
    }

    @Override
    public Collection<Film> findAll() {
        return films.values();
    }

    private long getNextId() {
        return nextId++;
    }
}
