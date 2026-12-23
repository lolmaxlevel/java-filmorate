package ru.yandex.practicum.filmorate.model;

import lombok.Data;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
public class Film {
    private Long id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private Double duration;
    // да фильм хранит лайки пользователей, понятное дело, что по архитектуре это максимально неправильно
    private Set<Long> likes = new HashSet<>();
}
