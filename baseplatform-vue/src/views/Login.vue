<!-- 登录页——用户名/密码表单，调用后端认证接口 -->
<template>
  <div class="flex min-h-screen items-center justify-center bg-gradient-to-br from-slate-100 to-slate-200 px-4">
    <div class="w-full max-w-sm rounded-2xl bg-white p-8 shadow-xl shadow-slate-200/50">
      <div class="mb-8 text-center">
        <div class="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-xl bg-emerald-500">
          <svg class="h-6 w-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8" />
          </svg>
        </div>
        <h1 class="text-xl font-bold text-slate-800">无人机管理系统</h1>
        <p class="mt-1 text-sm text-slate-500">请登录以继续</p>
      </div>

      <MessageBar type="error" :message="errorMsg" :visible="!!errorMsg" />

      <form class="mt-4 space-y-4" @submit.prevent="handleLogin">
        <div>
          <label class="mb-1 block text-sm font-semibold text-slate-700">用户名</label>
          <input
            v-model="username"
            type="text"
            class="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm transition focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
            placeholder="admin"
            required
            autocomplete="username"
          />
        </div>
        <div>
          <label class="mb-1 block text-sm font-semibold text-slate-700">密码</label>
          <input
            v-model="password"
            type="password"
            class="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm transition focus:border-emerald-500 focus:outline-none focus:ring-2 focus:ring-emerald-500/20"
            placeholder="admin123"
            required
            autocomplete="current-password"
          />
        </div>
        <button
          type="submit"
          :disabled="loading"
          class="w-full rounded-lg bg-emerald-500 py-2.5 text-sm font-semibold text-white transition hover:bg-emerald-600 disabled:cursor-not-allowed disabled:opacity-60"
        >
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <p class="mt-6 text-center text-xs text-slate-400">
        演示账号 admin / admin123
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { loginApi } from '@/api/auth'
import MessageBar from '@/components/MessageBar.vue'

const router = useRouter()
const username = ref('')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

async function handleLogin() {
  errorMsg.value = ''
  loading.value = true
  try {
    const { data } = await loginApi(username.value, password.value)
    if (data.success) {
      router.push('/drones')
      return
    }
    errorMsg.value = data.message || '登录失败'
  } catch {
    errorMsg.value = '登录请求失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>
