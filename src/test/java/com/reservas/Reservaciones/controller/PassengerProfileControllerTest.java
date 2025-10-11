package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.PassengerProfileController;
import com.reservas.Reservaciones.Dto.PassengerProfileDto;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.PassengerProfileService;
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

@WebMvcTest(PassengerProfileController.class)
class PassengerProfileControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    PassengerProfileService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var req = new PassengerProfileDto.PassengerProfileCreateRequest("+1234567890", "US");
        var resp = new PassengerProfileDto.PassengerProfileResponse(10L, "+1234567890", "US");

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/passenger-profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/passenger-profiles/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.phone").value("+1234567890"))
                .andExpect(jsonPath("$.countryCode").value("US"));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        when(service.findById(5L)).thenReturn(
                new PassengerProfileDto.PassengerProfileResponse(5L, "+9876543210", "UK"));

        mvc.perform(get("/api/passenger-profiles/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.phone").value("+9876543210"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("PassengerProfile 99 not found"));

        mvc.perform(get("/api/passenger-profiles/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("PassengerProfile 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var profiles = List.of(
                new PassengerProfileDto.PassengerProfileResponse(1L, "+1234567890", "US"),
                new PassengerProfileDto.PassengerProfileResponse(2L, "+9876543210", "UK"));
        when(service.findAll()).thenReturn(profiles);

        mvc.perform(get("/api/passenger-profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var req = new PassengerProfileDto.PassengerProfileUpdateRequest("+1111111111", "CA");
        var resp = new PassengerProfileDto.PassengerProfileResponse(5L, "+1111111111", "CA");

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/passenger-profiles/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.phone").value("+1111111111"))
                .andExpect(jsonPath("$.countryCode").value("CA"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/passenger-profiles/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
