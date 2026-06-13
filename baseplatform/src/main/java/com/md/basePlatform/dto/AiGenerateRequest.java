package com.md.baseplatform.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * AI 属性生成请求参数。
 */
public class AiGenerateRequest {
    @NotBlank(message = "型号不能为空")
    private String model;

    @NotBlank(message = "用途不能为空")
    private String usageScenario;

    @NotNull(message = "载重不能为空")
    @DecimalMin(value = "0.0", message = "载重不能小于0")
    private Double payloadKg;

    @NotNull(message = "续航不能为空")
    @Min(value = 1, message = "续航不能小于1")
    private Integer enduranceMinutes;

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getUsageScenario() { return usageScenario; }
    public void setUsageScenario(String usageScenario) { this.usageScenario = usageScenario; }
    public Double getPayloadKg() { return payloadKg; }
    public void setPayloadKg(Double payloadKg) { this.payloadKg = payloadKg; }
    public Integer getEnduranceMinutes() { return enduranceMinutes; }
    public void setEnduranceMinutes(Integer enduranceMinutes) { this.enduranceMinutes = enduranceMinutes; }
}
