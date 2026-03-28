<template>
  <div>
    <div class="toolbar">
      <div class="toolbar-left">
        <span style="font-size:13px;color:#64748b">管理系统用户账号与权限</span>
      </div>
      <button class="btn btn-primary" @click="openAdd">
        <svg style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"/></svg>
        新建用户
      </button>
    </div>

    <div class="table-wrap">
      <div class="table-scroll">
        <table>
          <thead>
            <tr><th>用户名</th><th>角色</th><th>关联房间</th><th>注册时间</th><th style="text-align:right">操作</th></tr>
          </thead>
          <tbody>
            <tr v-if="users.length===0" class="empty-row"><td colspan="5">暂无用户</td></tr>
            <tr v-for="u in users" :key="u.id">
              <td>
                <div style="display:flex;align-items:center;gap:10px">
                  <div style="width:32px;height:32px;border-radius:50%;background:linear-gradient(135deg,#4f46e5,#7c3aed);display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;color:white;flex-shrink:0">
                    {{ u.username.charAt(0).toUpperCase() }}
                  </div>
                  <span style="font-weight:600;color:#0f172a">{{ u.username }}</span>
                </div>
              </td>
              <td>
                <span :class="['badge', u.role==='ADMIN'?'badge-purple':'badge-teal']">
                  {{ u.role === 'ADMIN' ? '管理员' : '租户' }}
                </span>
              </td>
              <td style="color:#64748b">{{ u.roomId || '-' }}</td>
              <td class="text-sm text-muted">{{ u.createdAt?.split('T')[0] || '-' }}</td>
              <td>
                <div class="action-group" style="justify-content:flex-end">
                  <button class="action-btn action-btn-primary" @click="openEdit(u)">编辑</button>
                  <button class="action-btn action-btn-warning" @click="openResetPw(u)">重置密码</button>
                  <button class="action-btn action-btn-danger" @click="deleteUser(u.id)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Add/Edit Modal -->
    <div v-if="showModal" class="modal-mask" @click.self="showModal=false">
      <div class="modal-box modal-sm">
        <div class="modal-header">
          <div class="modal-title" style="display:flex;align-items:center;gap:8px">
            <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"/></svg>
            {{ isEdit ? '编辑用户' : '新建用户' }}
          </div>
          <button class="modal-close" @click="showModal=false">✕</button>
        </div>
        <div class="modal-body" style="display:flex;flex-direction:column;gap:14px">
          <div class="form-group">
            <label class="form-label">用户名 *</label>
            <input v-model="form.username" :disabled="isEdit" style="width:100%" />
          </div>
          <div v-if="!isEdit" class="form-group">
            <label class="form-label">密码 *</label>
            <input v-model="form.password" type="password" style="width:100%" />
          </div>
          <div class="form-group">
            <label class="form-label">角色</label>
            <select v-model="form.role" style="width:100%">
              <option value="TENANT">租户</option>
              <option value="ADMIN">管理员</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">关联房间（可选，租户填写）</label>
            <input v-model="form.roomId" placeholder="如：101" style="width:100%" />
          </div>
          <div class="info-box">
            <svg style="width:14px;height:14px;flex-shrink:0" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
            <span>管理员拥有所有权限，租户只能查看自己的房间和账单</span>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showModal=false">取消</button>
          <button class="btn btn-primary" :disabled="saving" @click="saveUser">{{ saving ? '保存中...' : '确认' }}</button>
        </div>
      </div>
    </div>

    <!-- Reset Password Modal -->
    <div v-if="showPwModal" class="modal-mask" @click.self="showPwModal=false">
      <div class="modal-box modal-sm">
        <div class="modal-header">
          <div class="modal-title">重置密码 — {{ pwUser.username }}</div>
          <button class="modal-close" @click="showPwModal=false">✕</button>
        </div>
        <div class="modal-body" style="display:flex;flex-direction:column;gap:14px">
          <div class="form-group">
            <label class="form-label">新密码 *</label>
            <input v-model="newPw" type="password" placeholder="输入新密码" style="width:100%" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showPwModal=false">取消</button>
          <button class="btn btn-primary" :disabled="saving" @click="resetPw">重置</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, inject } from 'vue'
import { userApi } from '../api/index.js'

const showToast = inject('showToast')
const users = ref([])
const saving = ref(false)
const showModal = ref(false)
const showPwModal = ref(false)
const isEdit = ref(false)
const pwUser = ref({})
const newPw = ref('')
const form = reactive({ id: null, username: '', password: '', role: 'TENANT', roomId: '' })

async function load() { try { users.value = (await userApi.list()).data } catch(e) {} }

function openAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, username: '', password: '', role: 'TENANT', roomId: '' })
  showModal.value = true
}

function openEdit(u) {
  isEdit.value = true
  Object.assign(form, { id: u.id, username: u.username, password: '', role: u.role, roomId: u.roomId || '' })
  showModal.value = true
}

async function saveUser() {
  saving.value = true
  try {
    if (isEdit.value) {
      await userApi.update(form.id, { role: form.role, roomId: form.roomId || null })
    } else {
      await userApi.create({ username: form.username, password: form.password, role: form.role, roomId: form.roomId || null })
    }
    showModal.value = false
    showToast(isEdit.value ? '用户已更新' : '用户创建成功')
    load()
  } catch(e) { showToast(e.response?.data?.message||'操作失败', 'error') }
  finally { saving.value = false }
}

function openResetPw(u) { pwUser.value = u; newPw.value = ''; showPwModal.value = true }

async function resetPw() {
  if (!newPw.value) { showToast('请输入新密码', 'error'); return }
  saving.value = true
  try {
    await userApi.update(pwUser.value.id, { password: newPw.value })
    showPwModal.value = false
    showToast('密码已重置')
  } catch(e) { showToast('操作失败', 'error') }
  finally { saving.value = false }
}

async function deleteUser(id) {
  if (!confirm('确认删除该用户？')) return
  try { await userApi.remove(id); showToast('删除成功'); load() }
  catch(e) { showToast(e.response?.data?.message||'删除失败', 'error') }
}

onMounted(load)
</script>
