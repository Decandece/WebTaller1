package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.FlightController;
import com.reservas.Reservaciones.Dto.AirlineDto;
import com.reservas.Reservaciones.Dto.AirportDto;
import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Dto.TagDto;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.FlightService;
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

@WebMvcTest(FlightController.class)
class FlightControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    FlightService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var req = new FlightDto.FlightCreateRequest(
                "AA100",
                departureTime,
                arrivalTime,
                1L,
                2L,
                3L,
                Set.of(1L, 2L));

        var resp = new FlightDto.FlightResponse(
                10L,
                "AA100",
                departureTime,
                arrivalTime,
                new AirlineDto.AirlineResponse(1L, "AA", "American Airlines"),
                new AirportDto.AirportResponse(2L, "JFK", "John F. Kennedy International Airport", "New York"),
                new AirportDto.AirportResponse(3L, "LAX", "Los Angeles International Airport", "Los Angeles"),
                Set.of(
                        new TagDto.TagBasicResponse(1L, "International"),
                        new TagDto.TagBasicResponse(2L, "Direct")));

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/flights")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/flights/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.number").value("AA100"));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var resp = new FlightDto.FlightResponse(
                5L,
                "UA200",
                departureTime,
                arrivalTime,
                new AirlineDto.AirlineResponse(1L, "UA", "United Airlines"),
                new AirportDto.AirportResponse(2L, "JFK", "John F. Kennedy International Airport", "New York"),
                new AirportDto.AirportResponse(3L, "ORD", "O'Hare International Airport", "Chicago"),
                Set.of());

        when(service.findById(5L)).thenReturn(resp);

        mvc.perform(get("/api/flights/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.number").value("UA200"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Flight 99 not found"));

        mvc.perform(get("/api/flights/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Flight 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flights = List.of(
                new FlightDto.FlightResponse(
                        1L,
                        "AA100",
                        departureTime,
                        arrivalTime,
                        new AirlineDto.AirlineResponse(1L, "AA", "American Airlines"),
                        new AirportDto.AirportResponse(2L, "JFK", "JFK Airport", "New York"),
                        new AirportDto.AirportResponse(3L, "LAX", "LAX Airport", "Los Angeles"),
                        Set.of()));
        when(service.findAll()).thenReturn(flights);

        mvc.perform(get("/api/flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].number").value("AA100"));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var req = new FlightDto.FlightUpdateRequest(
                "AA100-UPDATED",
                departureTime,
                arrivalTime,
                1L,
                2L,
                3L,
                Set.of(1L));

        var resp = new FlightDto.FlightResponse(
                5L,
                "AA100-UPDATED",
                departureTime,
                arrivalTime,
                new AirlineDto.AirlineResponse(1L, "AA", "American Airlines"),
                new AirportDto.AirportResponse(2L, "JFK", "JFK Airport", "New York"),
                new AirportDto.AirportResponse(3L, "LAX", "LAX Airport", "Los Angeles"),
                Set.of());

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/flights/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.number").value("AA100-UPDATED"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/flights/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
