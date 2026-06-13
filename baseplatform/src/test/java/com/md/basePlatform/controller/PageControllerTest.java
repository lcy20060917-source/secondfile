package com.md.baseplatform.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.md.baseplatform.mapper.DroneMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PageController.class)
@AutoConfigureMockMvc(addFilters = false)
class PageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    @SuppressWarnings("unused")
    private DroneMapper droneMapper;

    @Test
    void should_forward_new_drone_to_index() throws Exception {
        mockMvc.perform(get("/drones/new"))
            .andExpect(status().isOk())
            .andExpect(view().name("forward:/index.html"));
    }

    @Test
    void should_forward_edit_drone_to_index() throws Exception {
        mockMvc.perform(get("/drones/12/edit"))
            .andExpect(status().isOk())
            .andExpect(view().name("forward:/index.html"));
    }

    @Test
    void should_forward_login_to_index() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("forward:/index.html"));
    }

    @Test
    void should_forward_drone_list_to_index() throws Exception {
        mockMvc.perform(get("/drones"))
            .andExpect(status().isOk())
            .andExpect(view().name("forward:/index.html"));
    }
}
