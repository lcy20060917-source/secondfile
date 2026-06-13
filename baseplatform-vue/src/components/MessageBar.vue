<!-- 消息提示条，支持 success/error 两种类型，带淡入淡出动画 -->
<template>
  <Transition name="fade">
    <div
      v-if="visible"
      :class="[
        'rounded-xl px-4 py-3 text-sm font-medium',
        type === 'error' ? 'bg-red-50 text-red-700 border border-red-200' : 'bg-emerald-50 text-emerald-700 border border-emerald-200',
      ]"
    >
      {{ message }}
    </div>
  </Transition>
</template>

<script setup lang="ts">
defineProps<{
  type: 'success' | 'error'
  message: string
  visible: boolean
}>()
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
