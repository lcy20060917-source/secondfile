package com.md.baseplatform.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.md.baseplatform.dto.DroneCreateRequest;
import com.md.baseplatform.entity.Drone;
import com.md.baseplatform.mapper.DroneMapper;
import com.md.baseplatform.common.GlobalExceptionHandler;
import com.md.baseplatform.service.DroneService;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DroneController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class DroneControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DroneService droneService;

    @MockBean
    private DroneMapper droneMapper;

    @Test
    void should_return_drone_list_when_search_without_keyword() throws Exception {
        Drone drone = new Drone();
        drone.setId(1L);
        drone.setDroneCode("DR-001");
        drone.setModel("Mavic");
        drone.setUsageScenario("巡检");
        drone.setPayloadKg(1.2);
        drone.setEnduranceMinutes(45);
        drone.setStatus("ACTIVE");
        when(droneService.search(null)).thenReturn(Collections.singletonList(drone));

        mockMvc.perform(get("/api/drones"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].droneCode").value("DR-001"));
    }

    @Test
    void should_create_drone_when_request_is_valid() throws Exception {
        DroneCreateRequest request = new DroneCreateRequest();
        request.setDroneCode("DR-002");
        request.setModel("Phantom");
        request.setUsageScenario("测绘");
        request.setPayloadKg(2.5);
        request.setEnduranceMinutes(60);
        when(droneService.create(any(DroneCreateRequest.class))).thenReturn(2L);

        mockMvc.perform(post("/api/drones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").value(2L));
    }

    @Test
    void should_fail_when_payload_exceeds_upper_limit() throws Exception {
        DroneCreateRequest request = new DroneCreateRequest();
        request.setDroneCode("DR-BIG");
        request.setModel("Heavy");
        request.setUsageScenario("运输");
        request.setPayloadKg(501.0);
        request.setEnduranceMinutes(60);

        mockMvc.perform(post("/api/drones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void should_fail_when_endurance_exceeds_upper_limit() throws Exception {
        DroneCreateRequest request = new DroneCreateRequest();
        request.setDroneCode("DR-LONG");
        request.setModel("Long");
        request.setUsageScenario("巡检");
        request.setPayloadKg(10.0);
        request.setEnduranceMinutes(800);

        mockMvc.perform(post("/api/drones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void should_delete_drone_when_id_exists() throws Exception {
        doNothing().when(droneService).delete(3L);

        mockMvc.perform(delete("/api/drones/3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));

        verify(droneService).delete(eq(3L));
    }
}
