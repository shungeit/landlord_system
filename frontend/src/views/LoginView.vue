<template>
  <div class="auth-container">
    <div class="shape shape-1"></div>
    <div class="shape shape-2"></div>
    <div class="shape shape-3"></div>

    <div class="glass-card">
      <div style="text-align:center;margin-bottom:36px">
        <div style="display:inline-flex;align-items:center;justify-content:center;width:72px;height:72px;border-radius:20px;background:rgba(255,255,255,0.2);backdrop-filter:blur(10px);margin-bottom:20px;box-shadow:0 8px 32px rgba(0,0,0,0.2)">
          <svg style="width:36px;height:36px;color:white" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
          </svg>
        </div>
        <h1 style="font-size:26px;font-weight:900;color:white;letter-spacing:-0.5px">智慧租赁管理平台</h1>
        <p style="color:rgba(255,255,255,0.65);margin-top:8px;font-size:13.5px">专业的房屋租赁解决方案</p>
      </div>

      <form @submit.prevent="submit" style="display:flex;flex-direction:column;gap:18px">
        <div>
          <input v-model="form.username" type="text" class="auth-input" placeholder="请输入用户名" required autocomplete="username" />
        </div>
        <div>
          <input v-model="form.password" type="password" class="auth-input" placeholder="请输入密码" required autocomplete="current-password" />
        </div>

        <div v-if="error" style="background:rgba(239,68,68,0.15);border:1px solid rgba(239,68,68,0.3);color:#fca5a5;padding:10px 14px;border-radius:10px;font-size:13px;text-align:center">
          {{ error }}
        </div>

        <button type="submit" class="auth-btn" :disabled="loading">
          <span v-if="loading" class="spinner" style="border-top-color:#4f46e5"></span>
          {{ loading ? '登录中...' : '安全登录' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { authApi } from '../api/index.js'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '' })

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const res = await authApi.login({ username: form.username, password: form.password })
    authStore.setAuth(res.data)
    router.push(res.data.role === 'ADMIN' ? '/dashboard' : '/tenant/home')
  } catch (e) {
    error.value = e.response?.data?.message || '用户名或密码错误'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1e1b4b 0%, #312e81 100%);
  position: relative; overflow: hidden;
  display: flex; align-items: center; justify-content: center;
}
.shape {
  position: absolute; border-radius: 50%;
  filter: blur(80px); opacity: 0.4;
  animation: float 25s infinite linear;
}
.shape-1 { top: -10%; left: -10%; width: 600px; height: 600px; background: #6366f1; animation-duration: 30s; }
.shape-2 { bottom: -10%; right: -10%; width: 700px; height: 700px; background: #8b5cf6; animation-duration: 40s; animation-direction: reverse; }
.shape-3 { top: 40%; left: 60%; width: 500px; height: 500px; background: #ec4899; animation-duration: 25s; }
@keyframes float {
  0% { transform: translate(0,0) rotate(0deg); }
  50% { transform: translate(50px,-50px) rotate(180deg); }
  100% { transform: translate(0,0) rotate(360deg); }
}
.glass-card {
  background: rgba(255,255,255,0.1);
  backdrop-filter: blur(25px);
  border: 1px solid rgba(255,255,255,0.2);
  box-shadow: 0 25px 50px rgba(0,0,0,0.3);
  border-radius: 28px;
  width: 100%; max-width: 420px;
  padding: 48px 44px;
  position: relative; z-index: 10;
  animation: slideUp 0.7s cubic-bezier(0.16,1,0.3,1) forwards;
}
@keyframes slideUp {
  from { opacity: 0; transform: translateY(60px) scale(0.95); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}
.auth-input {
  width: 100%;
  background: rgba(255,255,255,0.15);
  border: 1px solid rgba(255,255,255,0.25);
  border-radius: 14px;
  padding: 14px 18px;
  color: white;
  font-size: 15px;
  transition: all 0.3s;
  font-family: inherit;
}
.auth-input::placeholder { color: rgba(255,255,255,0.55); }
.auth-input:focus {
  outline: none;
  background: rgba(255,255,255,0.22);
  border-color: rgba(255,255,255,0.55);
  box-shadow: 0 0 0 3px rgba(255,255,255,0.1);
}
.auth-btn {
  width: 100%;
  background: white;
  color: #1e1b4b;
  font-weight: 800;
  padding: 15px;
  border-radius: 14px;
  border: none;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 20px rgba(0,0,0,0.2);
  letter-spacing: 0.025em;
  display: flex; align-items: center; justify-content: center; gap: 8px;
}
.auth-btn:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 8px 28px rgba(0,0,0,0.28); background: #f8fafc; }
.auth-btn:disabled { opacity: 0.7; cursor: not-allowed; }
@media (max-width: 480px) {
  .glass-card { padding: 36px 24px; border-radius: 20px; margin: 16px; max-width: 100%; }
}
.spinner {
  width: 16px; height: 16px; border-radius: 50%;
  border: 2px solid rgba(79,70,229,0.3);
  border-top-color: #4f46e5;
  animation: spin 0.6s linear infinite; display: inline-block;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
