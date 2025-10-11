package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.SeatInventoryController;
import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Dto.SeatInventoryDto;
import com.reservas.Reservaciones.Entities.Cabin;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.SeatInventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SeatInventoryController.class)
class SeatInventoryControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    SeatInventoryService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var req = new SeatInventoryDto.SeatInventoryCreateRequest(Cabin.ECONOMY, 150, 120, 1L);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var resp = new SeatInventoryDto.SeatInventoryResponse(
                10L,
                Cabin.ECONOMY,
                150,
                120,
                flightSummary);

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/seat-inventories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/seat-inventories/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.cabin").value("ECONOMY"))
                .andExpect(jsonPath("$.totalSeats").value(150))
                .andExpect(jsonPath("$.availableSeats").value(120));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "UA200", departureTime, arrivalTime, "UA", "ORD", "SFO");

        var resp = new SeatInventoryDto.SeatInventoryResponse(
                5L,
                Cabin.BUSINESS,
                30,
                25,
                flightSummary);

        when(service.findById(5L)).thenReturn(resp);

        mvc.perform(get("/api/seat-inventories/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.cabin").value("BUSINESS"))
                .andExpect(jsonPath("$.totalSeats").value(30));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("SeatInventory 99 not found"));

        mvc.perform(get("/api/seat-inventories/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("SeatInventory 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var inventories = List.of(
                new SeatInventoryDto.SeatInventoryResponse(1L, Cabin.ECONOMY, 150, 120, flightSummary),
                new SeatInventoryDto.SeatInventoryResponse(2L, Cabin.BUSINESS, 30, 25, flightSummary));
        when(service.findAll()).thenReturn(inventories);

        mvc.perform(get("/api/seat-inventories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var req = new SeatInventoryDto.SeatInventoryUpdateRequest(Cabin.ECONOMY, 150, 100);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var resp = new SeatInventoryDto.SeatInventoryResponse(
                5L,
                Cabin.ECONOMY,
                150,
                100,
                flightSummary);

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/seat-inventories/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.availableSeats").value(100));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/seat-inventories/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
