package com.pge.rider.modules.ride.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pge.rider.modules.ride.domain.RideStatus;
import com.pge.rider.modules.ride.dto.CreateRideRequest;
import com.pge.rider.modules.ride.dto.RideResponse;
import com.pge.rider.modules.ride.service.RideService;
import com.pge.rider.shared.exception.BusinessException;
import com.pge.rider.shared.exception.GlobalExceptionHandler;
import com.pge.rider.shared.exception.ResourceNotFoundException;

@WebMvcTest(controllers = RideController.class)
@Import({ GlobalExceptionHandler.class, RideControllerTest.TestObjectMapperConfig.class })
class RideControllerTest {

    @TestConfiguration
    static class TestObjectMapperConfig {
        @org.springframework.context.annotation.Bean
        public ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RideService rideService;

    @Test
    void postRideValidoDeveRetornar201() throws Exception {
        CreateRideRequest req = new CreateRideRequest(1L, "Rua A", "Rua B");
        RideResponse resp = RideResponse.builder()
                .id(10L)
                .clientUserId(1L)
                .origem("Rua A")
                .destino("Rua B")
                .status(RideStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(rideService.createRide(any(CreateRideRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/rides")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void postRideSemDestinoDeveRetornar400() throws Exception {
        String body = """
                {"userId": 1, "origem": "Rua A", "destino": ""}
                """;

        mockMvc.perform(post("/api/rides")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void postRideSemUserIdDeveRetornar400() throws Exception {
        String body = """
                {"origem": "Rua A", "destino": "Rua B"}
                """;

        mockMvc.perform(post("/api/rides")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getRideInexistenteDeveRetornar404() throws Exception {
        when(rideService.getRideById(anyLong()))
                .thenThrow(new ResourceNotFoundException("Corrida não encontrada: 999"));

        mockMvc.perform(get("/api/rides/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Corrida não encontrada: 999"));
    }

    @Test
    void acceptRideJaAceitaDeveRetornar409() throws Exception {
        when(rideService.acceptRide(anyLong(), anyLong()))
                .thenThrow(new BusinessException("Corrida 10 não pode ser aceita"));

        String body = """
                {"driverUserId": 2}
                """;

        mockMvc.perform(post("/api/rides/10/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
