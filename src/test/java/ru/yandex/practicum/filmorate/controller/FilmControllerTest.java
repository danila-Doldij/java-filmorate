package ru.yandex.practicum.filmorate.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FilmController.class)
class FilmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void addFilmWithEmptyName_shouldReturnError() throws Exception {
        Film film = new Film();
        film.setId(1);
        film.setName("");
        film.setDescription("Desc");
        film.setReleaseDate(LocalDate.of(2020, 1, 1));
        film.setDuration(100);

        String json = objectMapper.writeValueAsString(film);

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Было: is5xxServerError()
    }

    @Test
    void addFilmWithTooLongDescription_shouldReturnError() throws Exception {
        Film film = new Film();
        film.setId(2);
        film.setName("Good Film");
        film.setDescription("A".repeat(201));
        film.setReleaseDate(LocalDate.of(2020, 1, 1));
        film.setDuration(100);

        String json = objectMapper.writeValueAsString(film);

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Было: is5xxServerError()
    }

    @Test
    void addFilmWithOldReleaseDate_shouldReturnError() throws Exception {
        Film film = new Film();
        film.setId(3);
        film.setName("Old Film");
        film.setDescription("Desc");
        film.setReleaseDate(LocalDate.of(1890, 1, 1));
        film.setDuration(100);

        String json = objectMapper.writeValueAsString(film);

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Было: is5xxServerError()
    }

    @Test
    void addFilmWithNegativeDuration_shouldReturnError() throws Exception {
        Film film = new Film();
        film.setId(4);
        film.setName("Bad Duration");
        film.setDescription("Desc");
        film.setReleaseDate(LocalDate.of(2020, 1, 1));
        film.setDuration(-10);

        String json = objectMapper.writeValueAsString(film);

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Было: is5xxServerError()
    }

    @Test
    void addValidFilm_shouldReturnSuccess() throws Exception {
        Film film = new Film();
        film.setId(5);
        film.setName("Valid Film");
        film.setDescription("Desc");
        film.setReleaseDate(LocalDate.of(2020, 1, 1));
        film.setDuration(100);

        String json = objectMapper.writeValueAsString(film);

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }
}