<template>
  <div style="max-width:660px;display:flex;flex-direction:column;gap:20px">

    <!-- Account Security -->
    <div class="card">
      <div class="card-title">
        <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" /></svg>
        账号安全
      </div>

      <div style="background:#f8fafc;border-radius:14px;padding:16px;display:flex;align-items:center;gap:14px;margin-bottom:20px">
        <div style="width:48px;height:48px;border-radius:50%;background:linear-gradient(135deg,#4f46e5,#7c3aed);display:flex;align-items:center;justify-content:center;font-size:18px;font-weight:800;color:white;flex-shrink:0">
          {{ authStore.username.charAt(0).toUpperCase() }}
        </div>
        <div>
          <div style="font-weight:700;color:#0f172a;font-size:15px">{{ authStore.username }}</div>
          <div style="font-size:12.5px;color:#64748b">{{ authStore.isAdmin ? '管理员' : '租户' }}</div>
        </div>
      </div>

      <div style="display:flex;flex-direction:column;gap:14px">
        <div class="grid-2" style="gap:12px">
          <template v-if="authStore.isAdmin">
            <div class="form-group" style="grid-column:1/-1">
              <label class="form-label">修改用户名（管理员可改）</label>
              <input v-model="newUsername" placeholder="留空则不修改" style="width:100%" />
            </div>
          </template>
          <div class="form-group">
            <label class="form-label">当前密码 *</label>
            <input v-model="oldPw" type="password" placeholder="请输入当前密码" style="width:100%" />
          </div>
          <div class="form-group">
            <label class="form-label">新密码</label>
            <input v-model="newPw" type="password" placeholder="留空则不修改" style="width:100%" />
          </div>
          <div class="form-group">
            <label class="form-label">确认新密码</label>
            <input v-model="confirmPw" type="password" placeholder="再次输入新密码" style="width:100%" />
          </div>
        </div>
        <div style="padding-top:4px">
          <button class="btn btn-primary" @click="updateAccount">保存账号信息</button>
        </div>
      </div>
    </div>

    <!-- System Settings (admin only) -->
    <div v-if="authStore.isAdmin" class="card">
      <div class="card-title">
        <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
        系统设置
      </div>
      <div style="display:flex;flex-direction:column;gap:14px">
        <div class="grid-2" style="gap:12px">
          <div class="form-group">
            <label class="form-label">水费单价（元/吨）</label>
            <input v-model.number="settings.waterPrice" type="number" min="0" step="0.01" style="width:100%" />
            <span class="form-hint">当前：¥{{ settings.waterPrice }}/吨</span>
          </div>
          <div class="form-group">
            <label class="form-label">电费单价（元/度）</label>
            <input v-model.number="settings.elecPrice" type="number" min="0" step="0.001" style="width:100%" />
            <span class="form-hint">当前：¥{{ settings.elecPrice }}/度</span>
          </div>
        </div>
        <div>
          <button class="btn btn-primary" @click="saveSettings">保存设置</button>
        </div>
      </div>
    </div>

    <!-- Info card -->
    <div class="card" style="background:linear-gradient(135deg,#eff6ff,#f0fdf4);border-color:#bfdbfe">
      <div style="font-size:13.5px;color:#374151">
        <div style="font-weight:700;margin-bottom:10px;display:flex;align-items:center;gap:6px">
          <svg style="width:16px;height:16px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
          系统信息
        </div>
        <div style="display:flex;flex-direction:column;gap:6px">
          <div>当前账号：<b>{{ authStore.username }}</b></div>
          <div>账号角色：<b>{{ authStore.isAdmin ? '管理员（拥有全部权限）' : '租户' }}</b></div>
          <div v-if="authStore.isTenant && authStore.roomId">关联房间：<b>{{ authStore.roomId }}</b></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, inject } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'
import { authApi, settingsApi } from '../api/index.js'

const showToast = inject('showToast')
const router = useRouter()
const authStore = useAuthStore()
const newUsername = ref('')
const oldPw = ref('')
const newPw = ref('')
const confirmPw = ref('')
const settings = reactive({ waterPrice: 5.5, elecPrice: 0.65 })

async function updateAccount() {
  if (!oldPw.value) { showToast('请输入当前密码', 'error'); return }
  if (newPw.value && newPw.value !== confirmPw.value) { showToast('两次密码不一致', 'error'); return }
  try {
    if (newPw.value) {
      await authApi.changePassword({ oldPassword: oldPw.value, newPassword: newPw.value })
      showToast('密码修改成功')
    }
    const nu = newUsername.value.trim()
    if (authStore.isAdmin && nu && nu !== authStore.username) {
      const res = await authApi.changeUsername({ newUsername: nu })
      authStore.updateUsername(res.data.username, res.data.token)
      showToast('用户名已修改，请重新登录')
      setTimeout(() => { authStore.logout(); router.push('/login') }, 1800)
      return
    }
    oldPw.value = ''; newPw.value = ''; confirmPw.value = ''; newUsername.value = ''
  } catch(e) { showToast(e.response?.data?.message || '操作失败', 'error') }
}

async function saveSettings() {
  try {
    await settingsApi.save({ waterPrice: settings.waterPrice, elecPrice: settings.elecPrice })
    showToast('设置已保存')
  } catch(e) { showToast('保存失败', 'error') }
}

onMounted(async () => {
  if (authStore.isAdmin) {
    try { const r = await settingsApi.get(); settings.waterPrice = r.data.waterPrice; settings.elecPrice = r.data.elecPrice } catch(e) {}
  }
})
</script>
