<!-- 无人机列表页——搜索、表格、删除 -->
<template>
  <div class="mx-auto max-w-6xl px-4 py-8">
    <!-- 顶部标题栏 -->
    <div class="mb-6 flex items-center justify-between">
      <h1 class="text-3xl font-bold tracking-tight text-slate-800">无人机管理系统</h1>
      <button
        @click="handleLogout"
        class="rounded-full bg-white px-5 py-2 text-sm font-semibold text-slate-600 shadow-sm ring-1 ring-slate-200 transition hover:bg-slate-50"
      >
        退出登录
      </button>
    </div>

    <MessageBar type="error" :message="errorMsg" :visible="!!errorMsg" class="mb-4" />
    <MessageBar type="success" :message="successMsg" :visible="!!successMsg" class="mb-4" />

    <!-- 卡片容器 -->
    <div class="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
      <!-- 工具栏：搜索 + 新增 -->
      <div class="flex items-center justify-between border-b border-slate-100 bg-slate-50/50 px-6 py-4">
        <form class="flex items-center gap-3" @submit.prevent="doSearch">
          <div class="relative">
            <svg class="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
            <input
              v-model="keyword"
              type="text"
              class="w-64 rounded-lg border border-slate-300 py-2 pl-10 pr-3 text-sm focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
              placeholder="搜索编号、型号..."
            />
          </div>
          <button type="submit" class="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-50">
            查询
          </button>
          <button type="button" @click="resetSearch" class="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-50">
            重置
          </button>
          <span class="ml-2 text-sm text-slate-400">
            共 <span class="font-semibold text-slate-600">{{ drones.length }}</span> 条
          </span>
        </form>
        <router-link
          to="/drones/new"
          class="rounded-full bg-emerald-500 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-emerald-600"
        >
          新增无人机
        </router-link>
      </div>

      <!-- 数据表格 -->
      <div class="overflow-x-auto">
        <table class="w-full text-sm" v-if="!loading">
          <thead>
            <tr class="border-b border-slate-100 bg-slate-50/30 text-left">
              <th class="px-6 py-3 font-semibold text-slate-500">ID</th>
              <th class="px-6 py-3 font-semibold text-slate-500">编号</th>
              <th class="px-6 py-3 font-semibold text-slate-500">型号</th>
              <th class="px-6 py-3 font-semibold text-slate-500">用途</th>
              <th class="px-6 py-3 font-semibold text-slate-500">载重(kg)</th>
              <th class="px-6 py-3 font-semibold text-slate-500">续航(min)</th>
              <th class="px-6 py-3 font-semibold text-slate-500">状态</th>
              <th class="px-6 py-3 font-semibold text-slate-500">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="drones.length === 0">
              <td colspan="8" class="px-6 py-12 text-center text-slate-400">暂无数据</td>
            </tr>
            <tr
              v-for="drone in drones"
              :key="drone.id"
              class="border-b border-slate-50 transition hover:bg-slate-50/50"
            >
              <td class="px-6 py-3.5 text-slate-600">{{ drone.id }}</td>
              <td class="px-6 py-3.5 font-medium text-slate-800">{{ drone.droneCode }}</td>
              <td class="px-6 py-3.5 text-slate-600">{{ drone.model }}</td>
              <td class="px-6 py-3.5 text-slate-600">{{ drone.usageScenario }}</td>
              <td class="px-6 py-3.5 text-slate-600">{{ drone.payloadKg }}</td>
              <td class="px-6 py-3.5 text-slate-600">{{ drone.enduranceMinutes }}</td>
              <td class="px-6 py-3.5">
                <span
                  :class="[
                    'inline-block rounded-full px-2.5 py-0.5 text-xs font-semibold',
                    statusClass(drone.status),
                  ]"
                >
                  {{ drone.status }}
                </span>
              </td>
              <td class="px-6 py-3.5">
                <router-link
                  :to="`/drones/${drone.id}/edit`"
                  class="mr-3 text-sm font-semibold text-blue-600 transition hover:text-blue-800"
                >
                  编辑
                </router-link>
                <button
                  @click="handleDelete(drone.id)"
                  class="text-sm font-semibold text-red-500 transition hover:text-red-700"
                >
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-else class="px-6 py-12 text-center text-slate-400">加载中...</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchDrones, deleteDrone } from '@/api/drone'
import { logoutApi } from '@/api/auth'
import MessageBar from '@/components/MessageBar.vue'
import type { Drone } from '@/types'

const router = useRouter()
const drones = ref<Drone[]>([])
const keyword = ref('')
const loading = ref(true)
const errorMsg = ref('')
const successMsg = ref('')

/** 根据状态返回对应的 Tailwind 样式类 */
function statusClass(status: string) {
  switch (status) {
    case 'ACTIVE': return 'bg-emerald-100 text-emerald-700'
    case 'MAINTENANCE': return 'bg-amber-100 text-amber-700'
    case 'RETIRED': return 'bg-slate-100 text-slate-500'
    default: return 'bg-slate-100 text-slate-500'
  }
}

/** 加载无人机列表 */
async function loadDrones() {
  errorMsg.value = ''
  loading.value = true
  try {
    const { data } = await fetchDrones(keyword.value.trim() || undefined)
    if (data.success) {
      drones.value = data.data || []
    } else {
      errorMsg.value = data.message || '加载失败'
    }
  } catch {
    errorMsg.value = '查询失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function doSearch() { loadDrones() }

function resetSearch() {
  keyword.value = ''
  loadDrones()
}

/** 删除无人机，确认后执行 */
async function handleDelete(id: number) {
  if (!window.confirm('确认删除该无人机吗？')) return
  errorMsg.value = ''
  successMsg.value = ''
  try {
    const { data } = await deleteDrone(id)
    if (data.success) {
      successMsg.value = '删除成功'
      loadDrones()
    } else {
      errorMsg.value = data.message || '删除失败'
    }
  } catch {
    errorMsg.value = '删除失败，请稍后重试'
  }
}

async function handleLogout() {
  try {
    await logoutApi()
  } finally {
    router.push('/login')
  }
}

onMounted(loadDrones)
</script>
