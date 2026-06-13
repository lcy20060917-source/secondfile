<!-- 无人机表单页——新增和编辑共用，包含 AI 属性策略选择和乐观并发控制 -->
<template>
  <div class="mx-auto max-w-3xl px-4 py-8">
    <!-- 顶部导航 -->
    <div class="mb-6 flex items-center justify-between">
      <div class="flex items-center gap-4">
        <router-link
          to="/drones"
          class="rounded-full border border-slate-300 bg-white px-4 py-2 text-sm font-semibold text-slate-600 transition hover:bg-slate-50"
        >
          &larr; 返回列表
        </router-link>
        <h1 class="text-2xl font-bold text-slate-800">
          {{ isEdit ? '编辑无人机' : '新增无人机' }}
          <span v-if="isEdit && loadedDrone" class="ml-2 text-sm font-normal text-slate-400">
            &mdash; 编号 {{ loadedDrone.droneCode }}
          </span>
        </h1>
      </div>
      <button
        @click="handleLogout"
        class="rounded-full bg-white px-5 py-2 text-sm font-semibold text-slate-600 shadow-sm ring-1 ring-slate-200 transition hover:bg-slate-50"
      >
        退出登录
      </button>
    </div>

    <MessageBar type="error" :message="errorMsg" :visible="!!errorMsg" class="mb-4" />

    <!-- 表单卡片 -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <form @submit.prevent="handleSubmit">
        <!-- 第一行：编号、型号、用途 -->
        <div class="mb-5 grid grid-cols-1 gap-4 md:grid-cols-3">
          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">编号</label>
            <input
              v-model="form.droneCode"
              type="text"
              maxlength="64"
              :readonly="isEdit"
              :class="[
                'w-full rounded-lg border px-3 py-2.5 text-sm transition focus:outline-none focus:ring-2 focus:ring-emerald-500/20',
                isEdit ? 'cursor-not-allowed bg-slate-50 text-slate-500' : 'border-slate-300 focus:border-emerald-500',
              ]"
              required
              autocomplete="off"
            />
          </div>
          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">型号</label>
            <input
              v-model="form.model"
              type="text"
              maxlength="100"
              list="modelSuggestions"
              class="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm transition focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
              required
              autocomplete="off"
            />
            <datalist id="modelSuggestions">
              <option value="Mavic 3" />
              <option value="Phantom 4" />
              <option value="Matrice 300" />
              <option value="Autel EVO II" />
            </datalist>
          </div>
          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">用途</label>
            <input
              v-model="form.usageScenario"
              type="text"
              maxlength="100"
              list="usageSuggestions"
              class="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm transition focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
              required
              autocomplete="off"
            />
            <datalist id="usageSuggestions">
              <option value="巡检" />
              <option value="测绘" />
              <option value="植保" />
              <option value="安防" />
              <option value="应急" />
            </datalist>
          </div>
        </div>

        <!-- 第二行：载重、续航、状态 -->
        <div class="mb-5 grid grid-cols-1 gap-4 md:grid-cols-3">
          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">
              载重(kg) <span class="font-normal text-slate-400">0–500</span>
            </label>
            <input
              v-model.number="form.payloadKg"
              type="number"
              step="0.1"
              min="0"
              max="500"
              class="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm transition focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
              required
            />
          </div>
          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">
              续航(min) <span class="font-normal text-slate-400">1–720</span>
            </label>
            <input
              v-model.number="form.enduranceMinutes"
              type="number"
              min="1"
              max="720"
              class="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm transition focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
              required
            />
          </div>
          <div>
            <label class="mb-1.5 block text-sm font-semibold text-slate-700">状态</label>
            <select
              v-model="form.status"
              class="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm transition focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
            >
              <option value="ACTIVE">在用 (ACTIVE)</option>
              <option value="MAINTENANCE">维修 (MAINTENANCE)</option>
              <option value="RETIRED">停用 (RETIRED)</option>
            </select>
          </div>
        </div>

        <!-- 编辑时显示当前 AI 来源信息 -->
        <div
          v-if="isEdit && loadedDrone?.aiSource"
          class="mb-5 rounded-lg border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-600"
        >
          当前 AI 来源：{{ aiSourceLabel(loadedDrone.aiSource!) }}（{{ loadedDrone.aiSource }}）
          &middot; 生成时间：{{ formatTs(loadedDrone.aiGeneratedAt) }}
        </div>

        <!-- AI 属性策略——新增和编辑的选项不同 -->
        <div class="mb-5">
          <label class="mb-2 block text-sm font-semibold text-slate-700">
            {{ isEdit ? 'AI 属性策略（编辑）' : 'AI 属性策略（新增）' }}
          </label>
          <div class="flex flex-wrap gap-4">
            <!-- 编辑模式多一个"保留现有"选项 -->
            <template v-if="isEdit">
              <label class="flex cursor-pointer items-center gap-2 text-sm">
                <input type="radio" v-model="aiMode" value="KEEP" class="accent-emerald-500" />
                保留现有
              </label>
              <label class="flex cursor-pointer items-center gap-2 text-sm">
                <input type="radio" v-model="aiMode" value="REGENERATE" class="accent-emerald-500" />
                清空并重算
              </label>
            </template>
            <template v-else>
              <label class="flex cursor-pointer items-center gap-2 text-sm">
                <input type="radio" v-model="aiMode" value="REGENERATE" class="accent-emerald-500" />
                根据参数自动生成
              </label>
            </template>
            <label class="flex cursor-pointer items-center gap-2 text-sm">
              <input type="radio" v-model="aiMode" value="MANUAL" class="accent-emerald-500" />
              {{ isEdit ? '手工覆盖 JSON' : '手工填写 JSON' }}
            </label>
          </div>
        </div>

        <!-- AI 属性 JSON 编辑区（仅手动模式可编辑） -->
        <div class="mb-6">
          <label class="mb-1.5 block text-sm font-semibold text-slate-700">
            AI 属性 (JSON)
            <span v-if="aiMode === 'MANUAL'" class="font-normal text-slate-400">必填，须为合法 JSON</span>
          </label>
          <textarea
            v-model="form.aiAttributesJson"
            rows="4"
            :disabled="aiMode !== 'MANUAL'"
            :class="[
              'w-full rounded-lg border px-3 py-2.5 text-sm font-mono transition focus:outline-none focus:ring-2',
              aiMode === 'MANUAL'
                ? 'border-slate-300 focus:border-emerald-500 focus:ring-emerald-500/20'
                : 'cursor-not-allowed bg-slate-50 text-slate-400',
            ]"
            :placeholder="jsonPlaceholder"
          ></textarea>
        </div>

        <!-- 操作按钮 -->
        <div class="flex items-center gap-3">
          <button
            type="submit"
            :disabled="saving"
            class="rounded-full bg-emerald-500 px-6 py-2.5 text-sm font-semibold text-white transition hover:bg-emerald-600 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {{ saving ? '保存中...' : (isEdit ? '更新' : '保存') }}
          </button>
          <router-link
            to="/drones"
            class="rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-600 transition hover:bg-slate-50"
          >
            取消
          </router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { fetchDrone, createDrone, updateDrone } from '@/api/drone'
import { logoutApi } from '@/api/auth'
import MessageBar from '@/components/MessageBar.vue'
import type { Drone } from '@/types'

const route = useRoute()
const router = useRouter()

/** 根据路由判断是否为编辑模式 */
const droneId = computed(() => {
  const id = route.params.id
  return id ? Number(id) : null
})
const isEdit = computed(() => droneId.value !== null)

// 表单数据
const form = reactive({
  droneCode: '',
  model: '',
  usageScenario: '',
  payloadKg: null as number | null,
  enduranceMinutes: null as number | null,
  status: 'ACTIVE',
  aiAttributesJson: '',
})

const aiMode = ref(isEdit.value ? 'KEEP' : 'REGENERATE')
const jsonPlaceholder = computed(() => aiMode.value === 'MANUAL' ? '{"key": "value"}' : '')
const loadedDrone = ref<Drone | null>(null)
const editBaselineUpdatedAt = ref<string | null>(null) // 用于乐观并发控制的时间戳基准
const saving = ref(false)
const errorMsg = ref('')
const loadingDetail = ref(false)

function aiSourceLabel(code: string) {
  if (code === 'MANUAL_OVERRIDE') return '手工覆盖'
  if (code === 'RULE_BASED_AI') return '规则生成'
  return code || '—'
}

function formatTs(ts: string | null) {
  if (!ts) return '—'
  return ts.replace('T', ' ').replace(/\.\d+$/, '')
}

/** 客户端数字校验，与服务端 DroneCreateRequest 约束保持一致 */
function validateNumbers(): boolean {
  const pk = form.payloadKg
  const em = form.enduranceMinutes
  if (pk === null || pk === undefined || em === null || em === undefined) {
    errorMsg.value = '载重与续航不能为空'
    return false
  }
  if (Number.isNaN(pk) || Number.isNaN(em)) {
    errorMsg.value = '载重与续航须为有效数字'
    return false
  }
  if (pk < 0 || pk > 500) {
    errorMsg.value = '载重须在 0～500 kg 之间'
    return false
  }
  if (em < 1 || em > 720) {
    errorMsg.value = '续航须在 1～720 分钟之间'
    return false
  }
  return true
}

/** 手工模式下校验 JSON 格式 */
function validateAiJson(): boolean {
  if (aiMode.value !== 'MANUAL') return true
  const raw = form.aiAttributesJson.trim()
  if (!raw) {
    errorMsg.value = '手工覆盖模式下请填写 AI 属性 JSON'
    return false
  }
  try {
    JSON.parse(raw)
  } catch (e: any) {
    errorMsg.value = 'AI 属性 JSON 无效：' + (e.message || String(e))
  }
  return true
}

/** 构建提交的请求体 */
function buildPayload() {
  return {
    droneCode: form.droneCode.trim(),
    model: form.model.trim(),
    usageScenario: form.usageScenario.trim(),
    payloadKg: Number(form.payloadKg),
    enduranceMinutes: Number(form.enduranceMinutes),
    status: form.status,
    aiAttributesMode: aiMode.value,
    aiAttributesJson: form.aiAttributesJson.trim(),
  }
}

async function doSave() {
  saving.value = true
  errorMsg.value = ''
  try {
    const payload = buildPayload()
    const apiCall = isEdit.value ? updateDrone(droneId.value!, payload) : createDrone(payload)
    const { data } = await apiCall
    if (data.success) {
      router.push('/drones')
    } else {
      errorMsg.value = data.message || '保存失败'
    }
  } catch {
    errorMsg.value = '保存失败，请稍后重试'
  } finally {
    saving.value = false
  }
}

async function handleSubmit() {
  errorMsg.value = ''
  if (!validateNumbers()) return
  if (!validateAiJson()) return

  if (!isEdit.value) {
    doSave()
    return
  }

  // 编辑时进行乐观并发检查：重新获取数据，对比 updatedAt
  try {
    const { data } = await fetchDrone(droneId.value!)
    if (!data.success) {
      errorMsg.value = data.message || '无法校验并发修改'
      return
    }
    const latest = data.data?.updatedAt
    if (editBaselineUpdatedAt.value && latest && String(latest) !== String(editBaselineUpdatedAt.value)) {
      if (!window.confirm('该无人机数据可能已被他人修改，仍要保存吗？')) return
    }
    doSave()
  } catch {
    errorMsg.value = '校验失败，请稍后重试'
  }
}

async function handleLogout() {
  try {
    await logoutApi()
  } finally {
    router.push('/login')
  }
}

/** 编辑模式时加载无人机详情填充表单 */
onMounted(async () => {
  if (!isEdit.value) return

  loadingDetail.value = true
  errorMsg.value = ''
  try {
    const { data } = await fetchDrone(droneId.value!)
    if (!data.success || !data.data) {
      errorMsg.value = data.message || '加载失败'
      return
    }
    const d = data.data
    loadedDrone.value = d
    editBaselineUpdatedAt.value = d.updatedAt
    form.droneCode = d.droneCode
    form.model = d.model
    form.usageScenario = d.usageScenario
    form.payloadKg = d.payloadKg
    form.enduranceMinutes = d.enduranceMinutes
    form.status = d.status || 'ACTIVE'
    form.aiAttributesJson = d.aiAttributesJson || ''
    aiMode.value = 'KEEP'
  } catch {
    errorMsg.value = '加载详情失败'
  } finally {
    loadingDetail.value = false
  }
})
</script>
