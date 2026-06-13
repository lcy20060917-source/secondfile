package com.md.baseplatform.service;

import com.md.baseplatform.dto.AiGenerateRequest;

/**
 * AI 属性生成服务接口。
 */
public interface AiAttributeService {
    /** 根据无人机参数生成扩展属性 JSON */
    String generateAttributes(AiGenerateRequest request);
}
