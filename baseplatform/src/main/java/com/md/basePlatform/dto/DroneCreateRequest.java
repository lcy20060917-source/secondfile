package com.md.baseplatform.dto;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 无人机新增/编辑请求体，包含字段校验注解。
 */
public class DroneCreateRequest {
    @NotBlank(message = "编号不能为空")
    @Size(max = 64, message = "编号长度不能超过64")
    private String droneCode;

    @NotBlank(message = "型号不能为空")
    @Size(max = 100, message = "型号长度不能超过100")
    private String model;

    @NotBlank(message = "用途不能为空")
    @Size(max = 100, message = "用途长度不能超过100")
    private String usageScenario;

    @NotNull(message = "载重不能为空")
    @DecimalMin(value = "0.0", message = "载重不能小于0")
    @DecimalMax(value = "500.0", message = "载重不能超过 500 kg")
    private Double payloadKg;

    @NotNull(message = "续航不能为空")
    @Min(value = 1, message = "续航不能小于1")
    @Max(value = 720, message = "续航不能超过 720 分钟")
    private Integer enduranceMinutes;

    /** AI 属性 JSON（手动模式下必填） */
    private String aiAttributesJson;

    /** 业务状态：ACTIVE / MAINTENANCE / RETIRED，空时默认 ACTIVE */
    private String status;

    /** AI 属性保存策略，空时新增默认自动生成、编辑默认保留现有 */
    private AiAttributesEditMode aiAttributesMode;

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
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public AiAttributesEditMode getAiAttributesMode() { return aiAttributesMode; }
    public void setAiAttributesMode(AiAttributesEditMode aiAttributesMode) { this.aiAttributesMode = aiAttributesMode; }
}
