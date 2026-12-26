package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/films")
@Slf4j
public class FilmController {

    private final Map<Integer, Film> films = new HashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    @PostMapping
    public Film addFilm(@RequestBody Film film) {
        log.info("Попытка добавления фильма: {}", film.getName());
        try {
            validateFilm(film);

            film.setId(nextId.getAndIncrement());

            films.put(film.getId(), film);
            log.info("Фильм успешно добавлен с ID: {}", film.getId());
            return film;
        } catch (ValidationException e) {
            log.error("Ошибка валидации при добавлении фильма '{}': {}", film.getName(), e.getMessage());
            throw e;
        }
    }

    @PutMapping
    public Film updateFilm(@RequestBody Film film) {
        log.info("Попытка обновления фильма с ID: {}", film.getId());
        try {
            validateFilm(film);

            if (film.getId() == 0) {
                String errorMsg = "При обновлении фильма обязательно должен быть указан существующий ID";
                log.warn(errorMsg);
                throw new ValidationException(errorMsg);
            }

            if (!films.containsKey(film.getId())) {
                String errorMsg = "Фильм не найден: " + film.getId();
                log.error(errorMsg);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, errorMsg);
            }

            films.put(film.getId(), film);
            log.info("Фильм успешно обновлён: {}", film.getId());
            return film;
        } catch (ValidationException e) {
            log.error("Ошибка валидации при обновлении фильма (ID: {}): {}", film.getId(), e.getMessage());
            throw e;
        }
    }

    @GetMapping
    public List<Film> getAllFilms() {
        log.debug("Запрос списка всех фильмов");
        return List.copyOf(films.values());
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