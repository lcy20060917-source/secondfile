package com.md.baseplatform.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.md.baseplatform.common.BusinessException;
import com.md.baseplatform.dto.AiAttributesEditMode;
import com.md.baseplatform.dto.DroneCreateRequest;
import com.md.baseplatform.entity.Drone;
import com.md.baseplatform.mapper.DroneMapper;
import com.md.baseplatform.service.AiAttributeService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DroneServiceImplTest {

    @Mock
    private DroneMapper droneMapper;

    @Mock
    private AiAttributeService aiAttributeService;

    private ObjectMapper objectMapper;

    private DroneServiceImpl droneService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        droneService = new DroneServiceImpl(droneMapper, aiAttributeService, objectMapper);
    }

    @Test
    void should_keep_ai_when_update_mode_keep() {
        Drone existing = sampleDrone();
        when(droneMapper.selectById(1L)).thenReturn(existing);
        when(droneMapper.update(any(Drone.class))).thenReturn(1);

        DroneCreateRequest request = baseRequest();
        request.setAiAttributesMode(AiAttributesEditMode.KEEP);
        request.setStatus("ACTIVE");

        droneService.update(1L, request);

        ArgumentCaptor<Drone> cap = ArgumentCaptor.forClass(Drone.class);
        verify(droneMapper).update(cap.capture());
        Drone saved = cap.getValue();
        assertThat(saved.getAiAttributesJson()).isEqualTo(existing.getAiAttributesJson());
        assertThat(saved.getAiSource()).isEqualTo(existing.getAiSource());
        assertThat(saved.getAiGeneratedAt()).isEqualTo(existing.getAiGeneratedAt());
        verify(aiAttributeService, never()).generateAttributes(any());
    }

    @Test
    void should_regenerate_ai_when_update_mode_regenerate() {
        Drone existing = sampleDrone();
        when(droneMapper.selectById(1L)).thenReturn(existing);
        when(droneMapper.update(any(Drone.class))).thenReturn(1);
        when(aiAttributeService.generateAttributes(any())).thenReturn("{\"n\":1}");

        DroneCreateRequest request = baseRequest();
        request.setAiAttributesMode(AiAttributesEditMode.REGENERATE);
        request.setStatus("MAINTENANCE");

        droneService.update(1L, request);

        ArgumentCaptor<Drone> cap = ArgumentCaptor.forClass(Drone.class);
        verify(droneMapper).update(cap.capture());
        assertThat(cap.getValue().getAiAttributesJson()).isEqualTo("{\"n\":1}");
        assertThat(cap.getValue().getAiSource()).isEqualTo("RULE_BASED_AI");
        assertThat(cap.getValue().getStatus()).isEqualTo("MAINTENANCE");
    }

    @Test
    void should_reject_invalid_status() {
        DroneCreateRequest request = baseRequest();
        request.setStatus("UNKNOWN");

        assertThatThrownBy(() -> droneService.create(request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("状态不合法");
    }

    @Test
    void should_reject_manual_ai_without_valid_json() {
        Drone existing = sampleDrone();
        when(droneMapper.selectById(1L)).thenReturn(existing);

        DroneCreateRequest request = baseRequest();
        request.setAiAttributesMode(AiAttributesEditMode.MANUAL);
        request.setAiAttributesJson("{not json");
        request.setStatus("ACTIVE");

        assertThatThrownBy(() -> droneService.update(1L, request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("JSON");
    }

    @Test
    void should_not_change_drone_code_on_update() {
        Drone existing = sampleDrone();
        when(droneMapper.selectById(1L)).thenReturn(existing);
        when(droneMapper.update(any(Drone.class))).thenReturn(1);

        DroneCreateRequest request = baseRequest();
        request.setDroneCode("OTHER-CODE");
        request.setAiAttributesMode(AiAttributesEditMode.KEEP);
        request.setStatus("ACTIVE");

        droneService.update(1L, request);

        ArgumentCaptor<Drone> cap = ArgumentCaptor.forClass(Drone.class);
        verify(droneMapper).update(cap.capture());
        assertThat(cap.getValue().getDroneCode()).isEqualTo("DR-001");
    }

    private static Drone sampleDrone() {
        Drone d = new Drone();
        d.setId(1L);
        d.setDroneCode("DR-001");
        d.setModel("Mavic");
        d.setUsageScenario("巡检");
        d.setPayloadKg(1.2);
        d.setEnduranceMinutes(45);
        d.setAiAttributesJson("{\"x\":1}");
        d.setAiSource("RULE_BASED_AI");
        d.setAiGeneratedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        d.setStatus("ACTIVE");
        d.setCreatedAt(LocalDateTime.of(2026, 1, 1, 10, 0));
        return d;
    }

    private static DroneCreateRequest baseRequest() {
        DroneCreateRequest r = new DroneCreateRequest();
        r.setDroneCode("DR-001");
        r.setModel("Mavic");
        r.setUsageScenario("巡检");
        r.setPayloadKg(1.2);
        r.setEnduranceMinutes(45);
        return r;
    }
}
