package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {

    private final Map<Integer, User> users = new HashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    @PostMapping
    public User createUser(@RequestBody User user) {
        log.info("Попытка создания пользователя: {}", user.getLogin());
        try {
            validateUser(user);

            user.setId(nextId.getAndIncrement());

            users.put(user.getId(), user);
            log.info("Пользователь успешно создан с ID: {}", user.getId());
            return user;
        } catch (ValidationException e) {
            log.error("Ошибка валидации при создании пользователя '{}': {}", user.getLogin(), e.getMessage());
            throw e;
        }
    }

    @PutMapping
    public User updateUser(@RequestBody User user) {
        log.info("Попытка обновления пользователя с ID: {}", user.getId());
        try {
            validateUser(user);

            if (user.getId() == 0) {
                String errorMsg = "При обновлении пользователя обязательно должен быть указан существующий ID";
                log.warn(errorMsg);
                throw new ValidationException(errorMsg);
            }

            if (!users.containsKey(user.getId())) {
                String errorMsg = "Пользователь не найден: " + user.getId();
                log.error(errorMsg);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, errorMsg);
            }

            users.put(user.getId(), user);
            log.info("Пользователь успешно обновлён: {}", user.getId());
            return user;
        } catch (ValidationException e) {
            log.error("Ошибка валидации при обновлении пользователя (ID: {}): {}", user.getId(), e.getMessage());
            throw e;
        }
    }

    @GetMapping
    public List<User> getAllUsers() {
        log.debug("Запрос списка всех пользователей");
        return List.copyOf(users.values());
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