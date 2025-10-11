package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.BookingController;
import com.reservas.Reservaciones.Dto.BookingDto;
import com.reservas.Reservaciones.Dto.BookingItemDto;
import com.reservas.Reservaciones.Dto.FlightDto;
import com.reservas.Reservaciones.Dto.PassengerDto;
import com.reservas.Reservaciones.Entities.Cabin;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.BookingService;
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

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    BookingService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var bookingItemReq = new BookingItemDto.BookingItemCreateRequest(1L, Cabin.ECONOMY, 1);
        var req = new BookingDto.BookingCreateRequest("john.doe@example.com", List.of(bookingItemReq));

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var bookingItemResp = new BookingItemDto.BookingItemResponse(
                1L, Cabin.ECONOMY, new BigDecimal("250.00"), 1, flightSummary);

        var resp = new BookingDto.BookingResponse(
                10L,
                OffsetDateTime.now(),
                new PassengerDto.PassengerBasicResponse(1L, "John Doe", "john.doe@example.com"),
                List.of(bookingItemResp),
                new BigDecimal("250.00"));

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/bookings/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.totalAmount").value(250.00));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var bookingItemResp = new BookingItemDto.BookingItemResponse(
                1L, Cabin.ECONOMY, new BigDecimal("250.00"), 1, flightSummary);

        var resp = new BookingDto.BookingResponse(
                5L,
                OffsetDateTime.now(),
                new PassengerDto.PassengerBasicResponse(1L, "Jane Smith", "jane.smith@example.com"),
                List.of(bookingItemResp),
                new BigDecimal("250.00"));

        when(service.findById(5L)).thenReturn(resp);

        mvc.perform(get("/api/bookings/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.passenger.email").value("jane.smith@example.com"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Booking 99 not found"));

        mvc.perform(get("/api/bookings/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Booking 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var bookingItemResp = new BookingItemDto.BookingItemResponse(
                1L, Cabin.ECONOMY, new BigDecimal("250.00"), 1, flightSummary);

        var bookings = List.of(
                new BookingDto.BookingResponse(
                        1L,
                        OffsetDateTime.now(),
                        new PassengerDto.PassengerBasicResponse(1L, "John Doe", "john@example.com"),
                        List.of(bookingItemResp),
                        new BigDecimal("250.00")));
        when(service.findAll()).thenReturn(bookings);

        mvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var departureTime = OffsetDateTime.now().plusDays(1);
        var arrivalTime = departureTime.plusHours(3);

        var bookingItemReq = new BookingItemDto.BookingItemCreateRequest(1L, Cabin.BUSINESS, 1);
        var req = new BookingDto.BookingUpdateRequest(List.of(bookingItemReq));

        var flightSummary = new FlightDto.FlightSummaryResponse(
                1L, "AA100", departureTime, arrivalTime, "AA", "JFK", "LAX");

        var bookingItemResp = new BookingItemDto.BookingItemResponse(
                1L, Cabin.BUSINESS, new BigDecimal("500.00"), 1, flightSummary);

        var resp = new BookingDto.BookingResponse(
                5L,
                OffsetDateTime.now(),
                new PassengerDto.PassengerBasicResponse(1L, "John Doe", "john.doe@example.com"),
                List.of(bookingItemResp),
                new BigDecimal("500.00"));

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/bookings/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.totalAmount").value(500.00));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/bookings/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
