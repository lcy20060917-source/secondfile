import request from './request'
import type { Drone, DroneFormData, ApiResponse } from '@/types'

/** 查询无人机列表（可选关键字搜索） */
export function fetchDrones(keyword?: string) {
  const params = keyword ? { keyword } : {}
  return request.get<ApiResponse<Drone[]>>('/api/drones', { params })
}

/** 查询单个无人机 */
export function fetchDrone(id: number | string) {
  return request.get<ApiResponse<Drone>>(`/api/drones/${id}`)
}

/** 新增无人机 */
export function createDrone(data: DroneFormData) {
  return request.post<ApiResponse<number>>('/api/drones', data)
}

/** 编辑无人机 */
export function updateDrone(id: number | string, data: DroneFormData) {
  return request.put<ApiResponse<number>>(`/api/drones/${id}`, data)
}

/** 删除无人机 */
export function deleteDrone(id: number | string) {
  return request.delete<ApiResponse<null>>(`/api/drones/${id}`)
}
