package com.md.baseplatform.service.impl;

import com.md.baseplatform.dto.AiGenerateRequest;
import com.md.baseplatform.service.AiAttributeService;
import org.springframework.stereotype.Service;

/**
 * AI 属性生成——基于简单规则引擎。
 * 续航 ≥ 60 分钟 → LONG 航程，载重 ≥ 5kg → HEAVY 级别。
 */
@Service
public class AiAttributeServiceImpl implements AiAttributeService {

    @Override
    public String generateAttributes(AiGenerateRequest request) {
        String rangeLevel = request.getEnduranceMinutes() >= 60 ? "LONG" : "STANDARD";
        String payloadLevel = request.getPayloadKg() >= 5 ? "HEAVY" : "LIGHT";
        return "{\"flightRange\":\"" + rangeLevel + "\",\"payloadClass\":\"" + payloadLevel
            + "\",\"recommendation\":\"AUTO_GENERATED\"}";
    }
}
