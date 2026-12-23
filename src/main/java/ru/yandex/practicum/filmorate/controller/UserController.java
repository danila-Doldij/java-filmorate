package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import lombok.Data;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {
    private final List<User> users = new ArrayList<>();

    @PostMapping
    public User createUser(@RequestBody User user) {
        log.info("Создание пользователя: {}", user.getLogin());
        try {
            validateUser(user);
            users.add(user);
            log.info("Пользователь успешно создан: {}", user.getId());
            return user;
        } catch (ValidationException e) {
            log.error("Ошибка при создании пользователя '{}': {}", user.getLogin(), e.getMessage());
            throw e;
        }
    }

    @PutMapping
    public User updateUser(@RequestBody User user) {
        log.info("Обновление пользователя: {}", user.getId());
        try {
            validateUser(user);
            users.removeIf(u -> u.getId() == user.getId());
            users.add(user);
            log.info("Пользователь успешно обновлён: {}", user.getId());
            return user;
        } catch (ValidationException e) {
            log.error("Ошибка при обновлении пользователя '{}': {}", user.getId(), e.getMessage());
            throw e;
        }
    }

    @GetMapping
    public List<User> getAllUsers() {
        log.debug("Запрос списка всех пользователей");
        return users;
    }

    private void validateUser(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank() || !user.getEmail().contains("@")) {
            throw new ValidationException("Электронная почта не может быть пустой и должна содержать символ @");
        }
        if (user.getLogin() == null || user.getLogin().isBlank() || user.getLogin().contains(" ")) {
            throw new ValidationException("Логин не может быть пустым и содержать пробелы");
        }
        if (user.getBirthday() != null && user.getBirthday().isAfter(LocalDate.now())) {
            throw new ValidationException("Дата рождения не может быть в будущем");
        }
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }
    }
}
