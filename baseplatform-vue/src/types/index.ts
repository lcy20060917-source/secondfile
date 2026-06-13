/** 后端统一响应结构 */
export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
}

/** 无人机实体 */
export interface Drone {
  id: number
  droneCode: string
  model: string
  usageScenario: string
  payloadKg: number
  enduranceMinutes: number
  aiAttributesJson: string | null
  aiSource: string | null
  aiGeneratedAt: string | null
  status: string
  createdAt: string
  updatedAt: string
}

/** 无人机表单提交数据 */
export interface DroneFormData {
  droneCode: string
  model: string
  usageScenario: string
  payloadKg: number
  enduranceMinutes: number
  status: string
  /** AI 属性策略：KEEP / REGENERATE / MANUAL */
  aiAttributesMode: 'KEEP' | 'REGENERATE' | 'MANUAL'
  aiAttributesJson: string
}
