package com.md.baseplatform.dto;

/**
 * AI 属性编辑模式。
 * KEEP: 保留现有（仅编辑时有效）；
 * REGENERATE: 重新生成；
 * MANUAL: 使用请求中的 JSON 手工覆盖。
 */
public enum AiAttributesEditMode {
    KEEP,
    REGENERATE,
    MANUAL
}
