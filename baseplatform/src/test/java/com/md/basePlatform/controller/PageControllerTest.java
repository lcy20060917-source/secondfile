package com.md.baseplatform.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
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
    void should_render_login_page() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("login"));
    }

    @Test
    void should_render_drone_list_page() throws Exception {
        mockMvc.perform(get("/drones"))
            .andExpect(status().isOk())
            .andExpect(view().name("drone-list"));
    }

    @Test
    void should_render_create_form_with_isEdit_false() throws Exception {
        mockMvc.perform(get("/drones/new"))
            .andExpect(status().isOk())
            .andExpect(view().name("drone-form"))
            .andExpect(model().attribute("isEdit", false));
    }

    @Test
    void should_render_edit_form_with_isEdit_true_and_drone_id() throws Exception {
        mockMvc.perform(get("/drones/12/edit"))
            .andExpect(status().isOk())
            .andExpect(view().name("drone-form"))
            .andExpect(model().attribute("isEdit", true))
            .andExpect(model().attribute("droneId", 12L));
    }
}
