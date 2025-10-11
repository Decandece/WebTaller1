package com.reservas.Reservaciones.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservas.Reservaciones.Controller.AirlineController;
import com.reservas.Reservaciones.Dto.AirlineDto;
import com.reservas.Reservaciones.Exception.NotFoundException;
import com.reservas.Reservaciones.Service.interfaces.AirlineService;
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

@WebMvcTest(AirlineController.class)
class AirlineControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @MockitoBean
    AirlineService service;

    @Test
    void create_shouldReturn201AndLocation() throws Exception {
        var req = new AirlineDto.AirlineCreateRequest("AA", "American Airlines");
        var resp = new AirlineDto.AirlineResponse(10L, "AA", "American Airlines");

        when(service.create(any())).thenReturn(resp);

        mvc.perform(post("/api/airlines")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/airlines/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.code").value("AA"))
                .andExpect(jsonPath("$.name").value("American Airlines"));
    }

    @Test
    void get_shouldReturn200() throws Exception {
        when(service.findById(5L)).thenReturn(
                new AirlineDto.AirlineResponse(5L, "UA", "United Airlines"));

        mvc.perform(get("/api/airlines/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.code").value("UA"));
    }

    @Test
    void get_shouldReturn404WhenNotFound() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Airline 99 not found"));

        mvc.perform(get("/api/airlines/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Airline 99 not found"));
    }

    @Test
    void list_shouldReturn200() throws Exception {
        var airlines = List.of(
                new AirlineDto.AirlineResponse(1L, "AA", "American Airlines"),
                new AirlineDto.AirlineResponse(2L, "UA", "United Airlines"));
        when(service.findAll()).thenReturn(airlines);

        mvc.perform(get("/api/airlines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_shouldReturn200() throws Exception {
        var req = new AirlineDto.AirlineUpdateRequest("AA", "American Airlines Updated");
        var resp = new AirlineDto.AirlineResponse(5L, "AA", "American Airlines Updated");

        when(service.update(eq(5L), any())).thenReturn(resp);

        mvc.perform(put("/api/airlines/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("American Airlines Updated"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        mvc.perform(delete("/api/airlines/3"))
                .andExpect(status().isNoContent());
        verify(service).deleteById(3L);
    }
}
