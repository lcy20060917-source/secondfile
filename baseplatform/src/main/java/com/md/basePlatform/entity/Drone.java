package com.md.baseplatform.entity;

import java.time.LocalDateTime;

/**
 * 无人机实体，对应 drone 数据表。
 */
public class Drone {
    private Long id;
    private String droneCode;
    private String model;
    private String usageScenario;
    private Double payloadKg;
    private Integer enduranceMinutes;
    /** AI 生成的扩展属性，JSON 格式 */
    private String aiAttributesJson;
    /** AI 属性来源：RULE_BASED_AI / MANUAL_OVERRIDE */
    private String aiSource;
    private LocalDateTime aiGeneratedAt;
    /** 状态：ACTIVE / MAINTENANCE / RETIRED */
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDroneCode() { return droneCode; }
    public void setDroneCode(String droneCode) { this.droneCode = droneCode; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getUsageScenario() { return usageScenario; }
    public void setUsageScenario(String usageScenario) { this.usageScenario = usageScenario; }
    public Double getPayloadKg() { return payloadKg; }
    public void setPayloadKg(Double payloadKg) { this.payloadKg = payloadKg; }
    public Integer getEnduranceMinutes() { return enduranceMinutes; }
    public void setEnduranceMinutes(Integer enduranceMinutes) { this.enduranceMinutes = enduranceMinutes; }
    public String getAiAttributesJson() { return aiAttributesJson; }
    public void setAiAttributesJson(String aiAttributesJson) { this.aiAttributesJson = aiAttributesJson; }
    public String getAiSource() { return aiSource; }
    public void setAiSource(String aiSource) { this.aiSource = aiSource; }
    public LocalDateTime getAiGeneratedAt() { return aiGeneratedAt; }
    public void setAiGeneratedAt(LocalDateTime aiGeneratedAt) { this.aiGeneratedAt = aiGeneratedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
