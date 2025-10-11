package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.TagController;
import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Dto.TagDto;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.TagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TagController.class)
class TagControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    TagService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var req = new TagDto.TagCreateRequest("International");
        var resp = new TagDto.TagResponse(10L, "International", Set.of());

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/tags")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/tags/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("International"));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var resp = new TagDto.TagResponse(
                5L,
                "Direct",
                Set.of(flightSummary));

        when(service.findById(5L)).thenReturn(resp);

        mvc.perform(get("/api/tags/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Direct"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Tag 99 not found"));

        mvc.perform(get("/api/tags/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Tag 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var tags = List.of(
                new TagDto.TagResponse(1L, "International", Set.of()),
                new TagDto.TagResponse(2L, "Direct", Set.of()));
        when(service.findAll()).thenReturn(tags);

        mvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("International"))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var req = new TagDto.TagUpdateRequest("International Updated");
        var resp = new TagDto.TagResponse(5L, "International Updated", Set.of());

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/tags/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("International Updated"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/tags/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
