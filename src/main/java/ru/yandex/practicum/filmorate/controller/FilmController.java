package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import lombok.Data;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/films")
@Slf4j
public class FilmController {
    private final List<Film> films = new ArrayList<>();

    @PostMapping
    public Film addFilm(@RequestBody Film film) {
        log.info("Добавление фильма: {}", film.getName());
        try {
            validateFilm(film);
            films.add(film);
            log.info("Фильм успешно добавлен: {}", film.getId());
            return film;
        } catch (ValidationException e) {
            log.error("Ошибка при добавлении фильма '{}': {}", film.getName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping
    public Film updateFilm(@RequestBody Film film) {
        log.info("Обновление фильма: {}", film.getId());
        try {
            validateFilm(film);
            films.removeIf(f -> f.getId() == film.getId());
            films.add(film);
            log.info("Фильм успешно обновлён: {}", film.getId());
            return film;
        } catch (ValidationException e) {
            log.error("Ошибка при обновлении фильма '{}': {}", film.getId(), e.getMessage());
            throw e;
        }
    }

    @GetMapping
    public List<Film> getAllFilms() {
        log.debug("Запрос списка всех фильмов");
        return films;
    }

    private void validateFilm(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            throw new ValidationException("Название фильма не может быть пустым");
        }
        if (film.getDescription() != null && film.getDescription().length() > 200) {
            throw new ValidationException("Описание не должно превышать 200 символов");
        }
        if (film.getReleaseDate() == null || film.getReleaseDate().isBefore(LocalDate.of(1895, 12,
                28))) {
            throw new ValidationException("Дата релиза не может быть раньше 28 декабря 1895 года");
        }
        if (film.getDuration() <= 0) {
            throw new ValidationException("Продолжительность должна быть положительным числом");
        }
    }
}
