package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.AirportController;
import com.reservas.Reservaciones.Dto.AirportDto;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.AirportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AirportController.class)
class AirportControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    AirportService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var req = new AirportDto.AirportCreateRequest("JFK", "John F. Kennedy International Airport", "New York");
        var resp = new AirportDto.AirportResponse(10L, "JFK", "John F. Kennedy International Airport", "New York");

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/airports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/airports/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.code").value("JFK"))
                .andExpect(jsonPath("$.name").value("John F. Kennedy International Airport"));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        when(service.findById(5L)).thenReturn(
                new AirportDto.AirportResponse(5L, "LAX", "Los Angeles International Airport", "Los Angeles"));

        mvc.perform(get("/api/airports/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.code").value("LAX"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Airport 99 not found"));

        mvc.perform(get("/api/airports/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Airport 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var airports = List.of(
                new AirportDto.AirportResponse(1L, "JFK", "John F. Kennedy International Airport", "New York"),
                new AirportDto.AirportResponse(2L, "LAX", "Los Angeles International Airport", "Los Angeles"));
        when(service.findAll()).thenReturn(airports);

        mvc.perform(get("/api/airports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var req = new AirportDto.AirportUpdateRequest("JFK", "JFK International Airport Updated", "New York");
        var resp = new AirportDto.AirportResponse(5L, "JFK", "JFK International Airport Updated", "New York");

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/airports/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("JFK International Airport Updated"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/airports/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
