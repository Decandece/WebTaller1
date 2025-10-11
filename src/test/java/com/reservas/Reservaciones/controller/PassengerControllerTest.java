package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.PassengerController;
import com.reservas.Reservaciones.Dto.PassengerDto;
import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.PassengerService;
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

@WebMvcTest(PassengerController.class)
class PassengerControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    PassengerService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var req = new PassengerDto.PassengerCreateRequest(
                "John Doe",
                "john.doe@example.com",
                "+1234567890",
                "US");

        var resp = new PassengerDto.PassengerResponse(
                10L,
                "John Doe",
                "john.doe@example.com",
                new PassengerProfileDto.PassengerProfileResponse(1L, "+1234567890", "US"));

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/passengers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/passengers/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.fullName").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        var resp = new PassengerDto.PassengerResponse(
                5L,
                "Jane Smith",
                "jane.smith@example.com",
                new PassengerProfileDto.PassengerProfileResponse(2L, "+9876543210", "UK"));

        when(service.findById(5L)).thenReturn(resp);

        mvc.perform(get("/api/passengers/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.fullName").value("Jane Smith"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Passenger 99 not found"));

        mvc.perform(get("/api/passengers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Passenger 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var passengers = List.of(
                new PassengerDto.PassengerResponse(
                        1L,
                        "John Doe",
                        "john@example.com",
                        new PassengerProfileDto.PassengerProfileResponse(1L, "+1234567890", "US")),
                new PassengerDto.PassengerResponse(
                        2L,
                        "Jane Smith",
                        "jane@example.com",
                        new PassengerProfileDto.PassengerProfileResponse(2L, "+9876543210", "UK")));
        when(service.findAll()).thenReturn(passengers);

        mvc.perform(get("/api/passengers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var req = new PassengerDto.PassengerUpdateRequest(
                "John Doe Updated",
                "john.updated@example.com",
                "+1234567890",
                "US");

        var resp = new PassengerDto.PassengerResponse(
                5L,
                "John Doe Updated",
                "john.updated@example.com",
                new PassengerProfileDto.PassengerProfileResponse(1L, "+1234567890", "US"));

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/passengers/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.fullName").value("John Doe Updated"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/passengers/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
