package ru.yandex.practicum.filmorate.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createUserWithInvalidEmail_shouldReturnError() throws Exception {
        User user = new User();
        user.setId(1);
        user.setEmail("no-at-sign.com");
        user.setLogin("login1");
        user.setName("Name");
        user.setBirthday(LocalDate.of(2000, 1, 1));

        String json = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Было: is5xxServerError()
    }

    @Test
    void createUserWithSpaceInLogin_shouldReturnError() throws Exception {
        User user = new User();
        user.setId(2);
        user.setEmail("test@example.com");
        user.setLogin("bad login");
        user.setName("Name");
        user.setBirthday(LocalDate.of(2000, 1, 1));

        String json = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Было: is5xxServerError()
    }

    @Test
    void createUserWithFutureBirthday_shouldReturnError() throws Exception {
        User user = new User();
        user.setId(3);
        user.setEmail("test@example.com");
        user.setLogin("login3");
        user.setName("Name");
        user.setBirthday(LocalDate.now().plusDays(1));

        String json = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Было: is5xxServerError()
    }

    @Test
    void createUserWithEmptyName_shouldUseLogin() throws Exception {
        User user = new User();
        user.setId(4);
        user.setEmail("test@example.com");
        user.setLogin("login4");
        user.setName("");
        user.setBirthday(LocalDate.of(2000, 1, 1));

        String json = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void createValidUser_shouldReturnSuccess() throws Exception {
        User user = new User();
        user.setId(5);
        user.setEmail("valid@example.com");
        user.setLogin("login5");
        user.setName("Name");
        user.setBirthday(LocalDate.of(2000, 1, 1));

        String json = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
}