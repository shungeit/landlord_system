<template>
  <div>
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="search-wrap">
          <svg class="search-icon" style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" /></svg>
          <input v-model="search" class="search-input" placeholder="搜索房号/楼栋/租客..." />
        </div>
        <select v-model="filterStatus" style="padding:9px 12px;border:1px solid var(--border);border-radius:12px;font-size:13.5px;background:white;box-shadow:0 1px 2px rgba(0,0,0,0.04)">
          <option value="">全部状态</option>
          <option value="occupied">已出租</option>
          <option value="vacant">空置</option>
        </select>
      </div>
      <button class="btn btn-primary" @click="openAddModal">
        <svg style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" /></svg>
        新增房源
      </button>
    </div>

    <div class="table-wrap">
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>房号</th><th>楼栋</th><th>状态</th><th>租客</th><th>月租金</th><th>合同</th><th style="text-align:right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="filtered.length === 0" class="empty-row"><td colspan="7">暂无房源数据</td></tr>
            <tr v-for="room in filtered" :key="room.id">
              <td>
                <div style="display:flex;align-items:center;gap:10px">
                  <img v-if="room.photo" :src="room.photo" style="width:40px;height:40px;border-radius:10px;object-fit:cover;border:1px solid #e2e8f0;flex-shrink:0" />
                  <span style="font-weight:700;color:#0f172a">{{ room.id }}</span>
                </div>
              </td>
              <td style="color:#64748b;font-weight:500">{{ room.building }}</td>
              <td>
                <span :class="['badge', room.status==='occupied'?'badge-red':'badge-green']">
                  {{ room.status==='occupied' ? '已出租' : '空置' }}
                </span>
              </td>
              <td>{{ room.tenant || '-' }}</td>
              <td style="font-weight:700;color:#4f46e5">¥{{ room.rent }}</td>
              <td>
                <span v-if="room.status==='occupied'" :class="['badge', room.contractStatus==='signed'?'badge-green':'badge-yellow']">
                  {{ room.contractStatus==='signed' ? '已签约' : '未签约' }}
                </span>
                <span v-else class="text-muted text-sm">-</span>
              </td>
              <td>
                <div class="action-group" style="justify-content:flex-end">
                  <template v-if="room.status==='vacant'">
                    <button class="action-btn action-btn-success" @click="openCheckin(room)">办理入住</button>
                    <button class="action-btn action-btn-primary" @click="openEdit(room)">编辑</button>
                    <button class="action-btn action-btn-danger" @click="deleteRoom(room.id)">删除</button>
                  </template>
                  <template v-else>
                    <button class="action-btn action-btn-danger" @click="doCheckout(room.id)">退租</button>
                    <button v-if="room.contractStatus==='unsigned'" class="action-btn action-btn-success" @click="signContract(room.id)">签约</button>
                  </template>
                  <button class="action-btn action-btn-primary" @click="openPhotoUpload(room)" title="上传图片">
                    <svg style="width:12px;height:12px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>
                    图片
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Add Room Modal -->
    <div v-if="showAddModal" class="modal-mask" @click.self="showAddModal=false">
      <div class="modal-box modal-sm">
        <div class="modal-header">
          <div class="modal-title" style="display:flex;align-items:center;gap:8px">
            <svg style="width:20px;height:20px;color:#10b981" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" /></svg>
            新增房源
          </div>
          <button class="modal-close" @click="showAddModal=false">✕</button>
        </div>
        <form @submit.prevent="addRoom">
          <div class="modal-body" style="display:flex;flex-direction:column;gap:16px">
            <div class="grid-2" style="gap:12px">
              <div class="form-group">
                <label class="form-label">楼栋 *</label>
                <input v-model="addForm.building" placeholder="如：A栋" required style="width:100%" />
              </div>
              <div class="form-group">
                <label class="form-label">房号 *</label>
                <input v-model="addForm.id" placeholder="如：101" required style="width:100%" />
              </div>
            </div>
            <div class="form-group">
              <label class="form-label">月租金（元）*</label>
              <input v-model.number="addForm.rent" type="number" min="0" required style="width:100%" />
            </div>
            <div class="form-group">
              <label class="form-label" style="margin-bottom:8px">房间照片</label>
              <label style="display:flex;align-items:center;justify-content:center;width:100%;height:100px;border:2px dashed #cbd5e1;border-radius:12px;cursor:pointer;background:#f8fafc;transition:all 0.2s" @mouseover="$event.target.style.borderColor='#4f46e5'" @mouseleave="$event.target.style.borderColor='#cbd5e1'">
                <input type="file" accept="image/*" @change="handleAddPhoto" style="display:none" />
                <div style="text-align:center;pointer-events:none">
                  <svg style="width:28px;height:28px;color:#94a3b8;margin:0 auto 4px" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>
                  <p style="font-size:12px;color:#94a3b8">点击上传图片（可选）</p>
                </div>
              </label>
              <img v-if="addPhotoPreview" :src="addPhotoPreview" style="width:100%;border-radius:10px;margin-top:10px;max-height:160px;object-fit:cover" />
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="showAddModal=false">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">{{ saving ? '添加中...' : '确认添加' }}</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Edit Modal -->
    <div v-if="showEditModal" class="modal-mask" @click.self="showEditModal=false">
      <div class="modal-box modal-sm">
        <div class="modal-header">
          <div class="modal-title">编辑房源 — {{ editForm.id }}</div>
          <button class="modal-close" @click="showEditModal=false">✕</button>
        </div>
        <form @submit.prevent="saveEdit">
          <div class="modal-body" style="display:flex;flex-direction:column;gap:14px">
            <div class="form-group">
              <label class="form-label">楼栋</label>
              <input v-model="editForm.building" style="width:100%" />
            </div>
            <div class="form-group">
              <label class="form-label">月租金（元）</label>
              <input v-model.number="editForm.rent" type="number" min="0" style="width:100%" />
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="showEditModal=false">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Check-in Modal -->
    <div v-if="showCheckinModal" class="modal-mask" @click.self="showCheckinModal=false">
      <div class="modal-box modal-lg">
        <div class="modal-header-gradient">
          <div class="modal-title-white" style="display:flex;align-items:center;gap:8px">
            <svg style="width:20px;height:20px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"/></svg>
            办理入住 — 房号 {{ checkinForm.roomId }}
          </div>
          <button class="modal-close-white" @click="showCheckinModal=false">✕</button>
        </div>
        <form @submit.prevent="doCheckin">
          <div class="modal-body">
            <div class="info-box" style="margin-bottom:20px">
              <svg style="width:16px;height:16px;flex-shrink:0;margin-top:1px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
              <span>提示：入住后系统将自动创建租户账号（账号：手机号，密码：身份证后6位）</span>
            </div>
            <div style="display:flex;flex-direction:column;gap:20px">
              <div>
                <div style="font-weight:700;color:#0f172a;margin-bottom:12px;display:flex;align-items:center;gap:6px;font-size:14px">
                  <svg style="width:16px;height:16px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/></svg>
                  租客信息
                </div>
                <div class="grid-2" style="gap:12px">
                  <div class="form-group">
                    <label class="form-label">姓名 *</label>
                    <input v-model="checkinForm.tenant" required style="width:100%" />
                  </div>
                  <div class="form-group">
                    <label class="form-label">手机号（登录账号）*</label>
                    <input v-model="checkinForm.phone" required style="width:100%" />
                  </div>
                  <div class="form-group" style="grid-column:1/-1">
                    <label class="form-label">身份证号（密码来源：后6位）</label>
                    <input v-model="checkinForm.idCard" maxlength="18" style="width:100%" />
                  </div>
                </div>
              </div>
              <div style="border-top:1px solid #f1f5f9;padding-top:16px">
                <div style="font-weight:700;color:#0f172a;margin-bottom:12px;display:flex;align-items:center;gap:6px;font-size:14px">
                  <svg style="width:16px;height:16px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
                  租赁信息
                </div>
                <div class="grid-2" style="gap:12px">
                  <div class="form-group">
                    <label class="form-label">月租金（元）*</label>
                    <input v-model.number="checkinForm.rent" type="number" min="0" required style="width:100%" />
                  </div>
                  <div class="form-group">
                    <label class="form-label">押金（元）</label>
                    <input v-model.number="checkinForm.deposit" type="number" min="0" style="width:100%" />
                  </div>
                  <div class="form-group">
                    <label class="form-label">入住日期 *</label>
                    <input v-model="checkinForm.leaseStart" type="date" required style="width:100%" />
                  </div>
                  <div class="form-group">
                    <label class="form-label">租期</label>
                    <select v-model.number="checkinForm.leasePeriod" style="width:100%">
                      <option :value="3">3个月</option>
                      <option :value="6">6个月</option>
                      <option :value="12">12个月</option>
                      <option :value="0">无固定周期</option>
                    </select>
                  </div>
                </div>
              </div>
              <div style="border-top:1px solid #f1f5f9;padding-top:16px">
                <div style="font-weight:700;color:#0f172a;margin-bottom:12px;display:flex;align-items:center;gap:6px;font-size:14px">
                  <svg style="width:16px;height:16px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 7h6m0 10v-3m-3 3h.01M9 17h.01M9 14h.01M12 14h.01M15 11h.01M12 11h.01M9 11h.01M7 21h10a2 2 0 002-2V5a2 2 0 00-2-2H7a2 2 0 00-2 2v14a2 2 0 002 2z"/></svg>
                  入住底数登记
                </div>
                <div class="grid-2" style="gap:12px">
                  <div class="form-group">
                    <label class="form-label">水表底数</label>
                    <input v-model.number="checkinForm.startWater" type="number" min="0" step="0.01" style="width:100%" />
                  </div>
                  <div class="form-group">
                    <label class="form-label">电表底数</label>
                    <input v-model.number="checkinForm.startElec" type="number" min="0" step="0.01" style="width:100%" />
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="showCheckinModal=false">取消</button>
            <button type="submit" class="btn btn-success" :disabled="saving">{{ saving ? '处理中...' : '确认签约入住' }}</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Photo Upload Modal -->
    <div v-if="showPhotoModal" class="modal-mask" @click.self="showPhotoModal=false">
      <div class="modal-box modal-sm">
        <div class="modal-header">
          <div class="modal-title">上传房源图片 — {{ photoRoomId }}</div>
          <button class="modal-close" @click="showPhotoModal=false">✕</button>
        </div>
        <div class="modal-body" style="display:flex;flex-direction:column;gap:14px">
          <label style="display:flex;align-items:center;justify-content:center;width:100%;height:100px;border:2px dashed #cbd5e1;border-radius:12px;cursor:pointer;background:#f8fafc">
            <input type="file" accept="image/*" @change="handlePhoto" style="display:none" />
            <div style="text-align:center">
              <svg style="width:24px;height:24px;color:#94a3b8;margin:0 auto 4px" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>
              <p style="font-size:12px;color:#94a3b8">点击选择图片</p>
            </div>
          </label>
          <img v-if="photoPreview" :src="photoPreview" style="width:100%;border-radius:10px;max-height:200px;object-fit:cover" />
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showPhotoModal=false">取消</button>
          <button class="btn btn-primary" :disabled="!photoFile||saving" @click="uploadPhoto">上传</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, inject } from 'vue'
import { roomApi } from '../api/index.js'

const showToast = inject('showToast')
const rooms = ref([])
const search = ref('')
const filterStatus = ref('')
const saving = ref(false)
const showAddModal = ref(false)
const showEditModal = ref(false)
const showCheckinModal = ref(false)
const showPhotoModal = ref(false)
const photoRoomId = ref('')
const photoFile = ref(null)
const photoPreview = ref('')
const addPhotoPreview = ref('')
const addPhotoFile = ref(null)

const addForm = reactive({ id: '', building: '', rent: 1500 })
const editForm = reactive({ id: '', building: '', rent: 0 })
const checkinForm = reactive({ roomId: '', tenant: '', phone: '', idCard: '', rent: 0, leaseStart: '', leasePeriod: 12, startWater: 0, startElec: 0, deposit: 0 })

const filtered = computed(() => {
  let list = rooms.value
  if (search.value) {
    const s = search.value.toLowerCase()
    list = list.filter(r => r.id.toLowerCase().includes(s) || (r.building||'').toLowerCase().includes(s) || (r.tenant||'').toLowerCase().includes(s))
  }
  if (filterStatus.value) list = list.filter(r => r.status === filterStatus.value)
  return list
})

async function load() {
  try { rooms.value = (await roomApi.list()).data } catch(e) {}
}

function openAddModal() {
  Object.assign(addForm, { id: '', building: '', rent: 1500 })
  addPhotoPreview.value = ''
  addPhotoFile.value = null
  showAddModal.value = true
}

function handleAddPhoto(e) {
  const file = e.target.files[0]
  if (!file) return
  addPhotoFile.value = file
  const reader = new FileReader()
  reader.onload = ev => { addPhotoPreview.value = ev.target.result }
  reader.readAsDataURL(file)
}

async function addRoom() {
  saving.value = true
  try {
    const room = (await roomApi.add({ id: addForm.id, building: addForm.building, rent: addForm.rent })).data
    if (addPhotoFile.value) {
      const fd = new FormData(); fd.append('file', addPhotoFile.value)
      await roomApi.uploadPhoto(room.id, fd)
    }
    showAddModal.value = false
    showToast('房源添加成功')
    load()
  } catch(e) { showToast(e.response?.data?.message || '添加失败', 'error') }
  finally { saving.value = false }
}

function openEdit(room) {
  Object.assign(editForm, { id: room.id, building: room.building, rent: room.rent })
  showEditModal.value = true
}

async function saveEdit() {
  saving.value = true
  try {
    await roomApi.update(editForm.id, { building: editForm.building, rent: editForm.rent })
    showEditModal.value = false
    showToast('保存成功')
    load()
  } catch(e) { showToast('保存失败', 'error') }
  finally { saving.value = false }
}

async function deleteRoom(id) {
  if (!confirm(`确认删除房源 ${id}？`)) return
  try { await roomApi.remove(id); showToast('删除成功'); load() }
  catch(e) { showToast(e.response?.data?.message||'删除失败', 'error') }
}

function openCheckin(room) {
  Object.assign(checkinForm, { roomId: room.id, tenant: '', phone: '', idCard: '', rent: room.rent, leaseStart: new Date().toISOString().split('T')[0], leasePeriod: 12, startWater: 0, startElec: 0, deposit: 0 })
  showCheckinModal.value = true
}

async function doCheckin() {
  saving.value = true
  try {
    const res = await roomApi.checkin(checkinForm.roomId, checkinForm)
    showCheckinModal.value = false
    const account = res.data.tenantAccount
    const pwd = res.data.tenantPassword
    showToast(`入住成功！租户账号：${account}，初始密码：${pwd}`)
    load()
  } catch(e) { showToast(e.response?.data?.message||'操作失败', 'error') }
  finally { saving.value = false }
}

async function doCheckout(id) {
  if (!confirm('确认办理退租？房源将变为空置状态。')) return
  try { await roomApi.checkout(id); showToast('退租成功'); load() }
  catch(e) { showToast('操作失败', 'error') }
}

async function signContract(id) {
  try { await roomApi.signContract(id); showToast('合同已签约'); load() }
  catch(e) { showToast('操作失败', 'error') }
}

function openPhotoUpload(room) {
  photoRoomId.value = room.id
  photoFile.value = null
  photoPreview.value = room.photo || ''
  showPhotoModal.value = true
}
function handlePhoto(e) {
  const file = e.target.files[0]; if (!file) return
  photoFile.value = file
  const reader = new FileReader()
  reader.onload = ev => { photoPreview.value = ev.target.result }
  reader.readAsDataURL(file)
}
async function uploadPhoto() {
  saving.value = true
  try {
    const fd = new FormData(); fd.append('file', photoFile.value)
    await roomApi.uploadPhoto(photoRoomId.value, fd)
    showPhotoModal.value = false; showToast('图片上传成功'); load()
  } catch(e) { showToast('上传失败', 'error') }
  finally { saving.value = false }
}

onMounted(load)
</script>
