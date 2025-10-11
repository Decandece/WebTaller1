package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.BookingItemController;
import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Entities.Cabin;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.BookingItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingItemController.class)
class BookingItemControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    BookingItemService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var req = new BookingItemDto.BookingItemCreateRequest(1L, Cabin.ECONOMY, 1);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var resp = new BookingItemDto.BookingItemResponse(
                10L,
                Cabin.ECONOMY,
                new BigDecimal("250.00"),
                1,
                flightSummary);

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/booking-items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/booking-items/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.cabin").value("ECONOMY"))
                .andExpect(jsonPath("$.price").value(250.00));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "UA200", departureTime, arrivalTime, "UA", "ORD", "SFO");

        var resp = new BookingItemDto.BookingItemResponse(
                5L,
                Cabin.BUSINESS,
                new BigDecimal("500.00"),
                1,
                flightSummary);

        when(service.findById(5L)).thenReturn(resp);

        mvc.perform(get("/api/booking-items/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.cabin").value("BUSINESS"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("BookingItem 99 not found"));

        mvc.perform(get("/api/booking-items/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("BookingItem 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var bookingItems = List.of(
                new BookingItemDto.BookingItemResponse(
                        1L, Cabin.ECONOMY, new BigDecimal("250.00"), 1, flightSummary),
                new BookingItemDto.BookingItemResponse(
                        2L, Cabin.BUSINESS, new BigDecimal("500.00"), 2, flightSummary));
        when(service.findAll()).thenReturn(bookingItems);

        mvc.perform(get("/api/booking-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var req = new BookingItemDto.BookingItemUpdateRequest(Cabin.PREMIUM, new BigDecimal("1000.00"), 1);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var resp = new BookingItemDto.BookingItemResponse(
                5L,
                Cabin.PREMIUM,
                new BigDecimal("1000.00"),
                1,
                flightSummary);

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/booking-items/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.cabin").value("PREMIUM"))
                .andExpect(jsonPath("$.price").value(1000.00));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/booking-items/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
