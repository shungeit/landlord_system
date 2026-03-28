<template>
  <div>
    <!-- Empty state -->
    <div v-if="occupiedRooms.length === 0"
         style="text-align:center;padding:80px;background:white;border-radius:16px;border:1px solid #e2e8f0;color:#94a3b8">
      <svg style="width:56px;height:56px;margin:0 auto 16px;color:#e2e8f0" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"/></svg>
      暂无已出租房源，无需抄表
    </div>

    <!-- Room meter cards -->
    <div v-else class="grid-2" style="gap:20px">
      <div v-for="room in occupiedRooms" :key="room.id"
           style="background:white;border-radius:20px;border:1px solid #e2e8f0;box-shadow:0 1px 3px rgba(0,0,0,0.04);padding:24px;transition:box-shadow 0.2s"
           @mouseover="$event.currentTarget.style.boxShadow='0 4px 20px rgba(0,0,0,0.08)'"
           @mouseleave="$event.currentTarget.style.boxShadow='0 1px 3px rgba(0,0,0,0.04)'">
        <!-- Card header -->
        <div style="display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:20px;padding-bottom:20px;border-bottom:1px solid #f1f5f9">
          <div>
            <div style="font-size:17px;font-weight:800;color:#0f172a">{{ room.building }} - {{ room.id }}</div>
            <div style="font-size:13px;color:#64748b;margin-top:3px">租客：{{ room.tenant }} &nbsp;·&nbsp; 月租：¥{{ room.rent }}</div>
            <div style="font-size:12px;margin-top:4px">
              <span v-if="lastMeterDate(room.id)" style="color:#4f46e5">上次抄表：{{ lastMeterDate(room.id) }}</span>
              <span v-else style="color:#94a3b8">暂无抄表记录</span>
            </div>
          </div>
          <button class="btn btn-primary btn-sm" @click="confirmBill(room)" style="flex-shrink:0">生成账单</button>
        </div>

        <!-- Water + Elec panels -->
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:14px;margin-bottom:16px">
          <!-- Water -->
          <div style="background:#eff6ff;border:1px solid #bfdbfe;border-radius:14px;padding:16px">
            <div style="display:flex;align-items:center;gap:6px;margin-bottom:12px;color:#1e40af;font-weight:700;font-size:12px;text-transform:uppercase;letter-spacing:0.5px">
              <svg style="width:14px;height:14px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M19.428 15.428a2 2 0 00-1.022-.547l-2.384-.477a6 6 0 00-3.86.517l-.318.158a6 6 0 01-3.86.517L6.05 15.21a2 2 0 00-1.806.547M8 4h8l-1 1v5.172a2 2 0 00.586 1.414l5 5c1.26 1.26.367 3.414-1.415 3.414H4.828c-1.782 0-2.674-2.154-1.414-3.414l5-5A2 2 0 009 10.172V5L8 4z"/></svg>
              水费
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
              <span style="font-size:12px;color:#64748b">上期</span>
              <span style="font-size:13px;font-weight:700;color:#0f172a;font-family:monospace">{{ room.waterReading?.toFixed(2) }}</span>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
              <span style="font-size:12px;font-weight:700;color:#374151">本期</span>
              <input v-model.number="meterInputs[room.id].water" type="number" min="0" step="0.01"
                     style="width:120px;padding:4px 8px;border:1px solid #93c5fd;border-radius:8px;font-size:13px;text-align:right;outline:none"
                     placeholder="读数" />
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span style="font-size:12px;font-weight:700;color:#374151">用量</span>
              <span style="font-size:13px;font-weight:700;color:#1e40af;font-family:monospace">{{ calcWaterUsage(room) }}</span>
            </div>
          </div>
          <!-- Elec -->
          <div style="background:#fffbeb;border:1px solid #fcd34d;border-radius:14px;padding:16px">
            <div style="display:flex;align-items:center;gap:6px;margin-bottom:12px;color:#92400e;font-weight:700;font-size:12px;text-transform:uppercase;letter-spacing:0.5px">
              <svg style="width:14px;height:14px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M13 10V3L4 14h7v7l9-11h-7z"/></svg>
              电费
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
              <span style="font-size:12px;color:#64748b">上期</span>
              <span style="font-size:13px;font-weight:700;color:#0f172a;font-family:monospace">{{ room.elecReading?.toFixed(2) }}</span>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
              <span style="font-size:12px;font-weight:700;color:#374151">本期</span>
              <input v-model.number="meterInputs[room.id].elec" type="number" min="0" step="0.01"
                     style="width:120px;padding:4px 8px;border:1px solid #fcd34d;border-radius:8px;font-size:13px;text-align:right;outline:none"
                     placeholder="读数" />
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span style="font-size:12px;font-weight:700;color:#374151">用量</span>
              <span style="font-size:13px;font-weight:700;color:#92400e;font-family:monospace">{{ calcElecUsage(room) }}</span>
            </div>
          </div>
        </div>

        <!-- Card footer: prices + total -->
        <div style="display:flex;justify-content:space-between;align-items:flex-end;padding-top:14px;border-top:1px solid #f1f5f9">
          <div style="font-size:12px;color:#94a3b8;display:flex;gap:12px">
            <span>水费 ¥{{ settings.waterPrice }}/吨</span>
            <span>电费 ¥{{ settings.elecPrice }}/度</span>
          </div>
          <div style="text-align:right">
            <div style="font-size:11px;color:#94a3b8;font-weight:500;margin-bottom:2px">应收合计</div>
            <div style="font-size:24px;font-weight:900;color:#0f172a">{{ calcTotal(room) }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Bills history section -->
    <div style="margin-top:40px">
      <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:16px">
        <div style="font-size:17px;font-weight:800;color:#0f172a;display:flex;align-items:center;gap:8px">
          <svg style="width:18px;height:18px;color:#94a3b8" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
          近三个月账单历史
        </div>
        <button @click="exportBills" class="btn btn-secondary btn-sm">
          <svg style="width:14px;height:14px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"/></svg>
          导出CSV
        </button>
      </div>

      <div class="table-wrap">
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>日期</th><th>房号</th><th>租客</th><th>用量明细</th><th>金额</th><th>状态</th><th style="text-align:right">操作</th></tr>
            </thead>
            <tbody>
              <tr v-if="recentBills.length===0" class="empty-row"><td colspan="7">近三个月暂无账单</td></tr>
              <tr v-for="b in recentBills" :key="b.id">
                <td style="font-weight:600;font-family:monospace">{{ b.date }}</td>
                <td><code style="font-size:12px;background:#f1f5f9;padding:2px 8px;border-radius:6px">{{ b.roomId }}</code></td>
                <td>{{ b.tenant || '-' }}</td>
                <td style="color:#64748b;font-size:12.5px;font-family:monospace">水:{{ b.waterUsage?.toFixed(1) }}t &nbsp;电:{{ b.elecUsage?.toFixed(1) }}kW·h</td>
                <td style="font-weight:700;color:#0ea5e9">¥{{ b.total }}</td>
                <td>
                  <span :class="['badge', b.status==='paid'?'badge-green':'badge-yellow']">
                    {{ b.status==='paid' ? '已收款' : '待收款' }}
                  </span>
                </td>
                <td>
                  <div class="action-group" style="justify-content:flex-end">
                    <button class="action-btn action-btn-primary" @click="openEdit(b)" title="编辑账单">编辑</button>
                    <button :class="['action-btn', b.status==='paid'?'action-btn-warning':'action-btn-success']" @click="togglePay(b.id)">
                      {{ b.status==='paid' ? '标记未收' : '标记收款' }}
                    </button>
                    <button class="action-btn action-btn-danger" @click="deleteBill(b.id)">删除</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Confirm modal -->
    <div v-if="confirmModal.show" class="modal-mask" @click.self="confirmModal.show=false">
      <div class="modal-box modal-sm">
        <div class="modal-header-gradient">
          <div class="modal-title-white" style="display:flex;align-items:center;gap:8px">
            <svg style="width:18px;height:18px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
            确认生成账单
          </div>
          <button class="modal-close-white" @click="confirmModal.show=false">✕</button>
        </div>
        <div class="modal-body">
          <div style="font-size:13px;color:#64748b;margin-bottom:14px">请核对以下账单信息，确认无误后点击确认按钮。</div>
          <div style="display:flex;flex-direction:column;gap:8px">
            <div v-for="(item,i) in confirmModal.details" :key="i"
                 style="display:flex;justify-content:space-between;align-items:center;padding:8px 12px;background:#f8fafc;border-radius:10px">
              <span style="font-size:13px;color:#64748b">{{ item.label }}</span>
              <span :style="`font-size:13px;font-weight:700;color:${item.accent||'#0f172a'}`">{{ item.value }}</span>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="confirmModal.show=false">取消</button>
          <button class="btn btn-primary" :disabled="saving" @click="executeBill">{{ saving ? '生成中...' : '确认生成' }}</button>
        </div>
      </div>
    </div>

    <!-- Edit bill modal -->
    <div v-if="editModal.show" class="modal-mask" @click.self="editModal.show=false">
      <div class="modal-box modal-sm">
        <div class="modal-header">
          <div class="modal-title">编辑账单 — {{ editModal.bill.roomId }}</div>
          <button class="modal-close" @click="editModal.show=false">✕</button>
        </div>
        <div class="modal-body" style="display:flex;flex-direction:column;gap:14px">
          <div style="display:flex;gap:12px;padding:10px 14px;background:#f8fafc;border-radius:10px;font-size:13px;color:#64748b">
            <span>房号：<b style="color:#0f172a">{{ editModal.bill.roomId }}</b></span>
            <span>租客：<b style="color:#0f172a">{{ editModal.bill.tenant }}</b></span>
          </div>
          <div class="form-group">
            <label class="form-label">房租（元）</label>
            <input v-model.number="editModal.bill.rent" type="number" min="0" style="width:100%" @input="updateEditTotal" />
          </div>
          <div class="form-group">
            <label class="form-label">水费（元）</label>
            <input v-model.number="editModal.bill.waterCost" type="number" min="0" step="0.01" style="width:100%" @input="updateEditTotal" />
          </div>
          <div class="form-group">
            <label class="form-label">电费（元）</label>
            <input v-model.number="editModal.bill.elecCost" type="number" min="0" step="0.01" style="width:100%" @input="updateEditTotal" />
          </div>
          <div style="display:flex;justify-content:space-between;align-items:center;padding:12px 14px;background:#eff6ff;border-radius:10px">
            <span style="font-size:13px;color:#64748b;font-weight:600">合计应收</span>
            <span style="font-size:22px;font-weight:900;color:#4f46e5">¥{{ editModal.total }}</span>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="editModal.show=false">取消</button>
          <button class="btn btn-primary" :disabled="saving" @click="saveEdit">{{ saving ? '保存中...' : '保存修改' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, inject } from 'vue'
import { roomApi, billApi, settingsApi } from '../api/index.js'
import api from '../api/index.js'

const showToast = inject('showToast')
const rooms = ref([])
const bills = ref([])
const saving = ref(false)
const settings = ref({ waterPrice: 5.5, elecPrice: 0.65 })

// Per-room meter inputs: { [roomId]: { water: '', elec: '' } }
const meterInputs = reactive({})

const confirmModal = reactive({ show: false, details: [], pendingData: null })
const editModal = reactive({ show: false, bill: {}, total: '0.00' })

const occupiedRooms = computed(() => rooms.value.filter(r => r.status === 'occupied'))

const threeMonthsAgo = computed(() => {
  const d = new Date(); d.setMonth(d.getMonth() - 3); return d
})
const recentBills = computed(() =>
  bills.value.filter(b => new Date(b.date) >= threeMonthsAgo.value)
             .sort((a, b) => new Date(b.date) - new Date(a.date))
)

async function exportBills() {
  try {
    const d = new Date(); d.setMonth(d.getMonth() - 3)
    const start = d.toISOString().split('T')[0]
    const end = new Date().toISOString().split('T')[0]
    const res = await api.get('/bills/export', { params: { startDate: start, endDate: end }, responseType: 'blob' })
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url; a.download = `账单_近三个月_${end}.csv`; a.click()
    URL.revokeObjectURL(url)
  } catch(e) {}
}

function lastMeterDate(roomId) {
  const roomBills = bills.value.filter(b => b.roomId === roomId).sort((a, b) => new Date(b.date) - new Date(a.date))
  return roomBills.length > 0 ? roomBills[0].date : null
}

function ensureInput(room) {
  if (!meterInputs[room.id]) meterInputs[room.id] = { water: '', elec: '' }
}

function calcWaterUsage(room) {
  ensureInput(room)
  const v = meterInputs[room.id].water
  if (v === '' || v === null || v === undefined) return '0.0'
  return Math.max(0, v - room.waterReading).toFixed(1)
}

function calcElecUsage(room) {
  ensureInput(room)
  const v = meterInputs[room.id].elec
  if (v === '' || v === null || v === undefined) return '0.0'
  return Math.max(0, v - room.elecReading).toFixed(1)
}

function calcTotal(room) {
  const waterUsage = parseFloat(calcWaterUsage(room))
  const elecUsage = parseFloat(calcElecUsage(room))
  const waterCost = waterUsage * settings.value.waterPrice
  const elecCost = elecUsage * settings.value.elecPrice
  const total = parseFloat(room.rent) + waterCost + elecCost
  return '¥' + total.toFixed(2)
}

function confirmBill(room) {
  ensureInput(room)
  const curWater = meterInputs[room.id].water
  const curElec = meterInputs[room.id].elec
  if (curWater === '' || curWater === null || curWater === undefined ||
      curElec === '' || curElec === null || curElec === undefined) {
    showToast('请输入完整的读数', 'error'); return
  }
  if (curWater < room.waterReading || curElec < room.elecReading) {
    showToast('本期读数不能小于上期读数', 'error'); return
  }
  const waterUsage = Math.max(0, curWater - room.waterReading)
  const elecUsage = Math.max(0, curElec - room.elecReading)
  const waterCost = waterUsage * settings.value.waterPrice
  const elecCost = elecUsage * settings.value.elecPrice
  const total = parseFloat(room.rent) + waterCost + elecCost

  confirmModal.details = [
    { label: '房源', value: `${room.building} ${room.id}` },
    { label: '租客', value: room.tenant },
    { label: '水表读数', value: `${room.waterReading} → ${curWater}` },
    { label: '电表读数', value: `${room.elecReading} → ${curElec}` },
    { label: '水费用量', value: `${waterUsage.toFixed(1)} 吨` },
    { label: '电费用量', value: `${elecUsage.toFixed(1)} 度` },
    { label: '房租', value: `¥${parseFloat(room.rent).toFixed(2)}` },
    { label: '水费', value: `¥${waterCost.toFixed(2)}` },
    { label: '电费', value: `¥${elecCost.toFixed(2)}` },
    { label: '合计应收', value: `¥${total.toFixed(2)}`, accent: '#4f46e5' },
  ]
  confirmModal.pendingData = { roomId: room.id, date: new Date().toISOString().split('T')[0], newWaterReading: curWater, newElecReading: curElec }
  confirmModal.show = true
}

async function executeBill() {
  if (!confirmModal.pendingData) return
  saving.value = true
  try {
    await billApi.create(confirmModal.pendingData)
    const roomId = confirmModal.pendingData.roomId
    if (meterInputs[roomId]) { meterInputs[roomId].water = ''; meterInputs[roomId].elec = '' }
    confirmModal.show = false
    confirmModal.pendingData = null
    showToast('账单生成成功')
    await Promise.all([loadRooms(), loadBills()])
  } catch(e) {
    showToast(e.response?.data?.message || '生成失败', 'error')
  } finally { saving.value = false }
}

function openEdit(b) {
  editModal.bill = { id: b.id, roomId: b.roomId, tenant: b.tenant, rent: parseFloat(b.rent), waterCost: parseFloat(b.waterCost), elecCost: parseFloat(b.elecCost) }
  updateEditTotal()
  editModal.show = true
}

function updateEditTotal() {
  const t = (editModal.bill.rent || 0) + (editModal.bill.waterCost || 0) + (editModal.bill.elecCost || 0)
  editModal.total = t.toFixed(2)
}

async function saveEdit() {
  saving.value = true
  try {
    await billApi.update(editModal.bill.id, { rent: editModal.bill.rent, waterCost: editModal.bill.waterCost, elecCost: editModal.bill.elecCost })
    editModal.show = false
    showToast('账单修改成功')
    loadBills()
  } catch(e) { showToast('操作失败', 'error') }
  finally { saving.value = false }
}

async function togglePay(id) {
  try { await billApi.togglePay(id); loadBills() } catch(e) {}
}

async function deleteBill(id) {
  if (!confirm('确认撤销该账单？此操作不可撤销。')) return
  try { await billApi.remove(id); showToast('账单已撤销'); loadBills() }
  catch(e) { showToast(e.response?.data?.message || '删除失败', 'error') }
}

async function loadRooms() {
  const data = (await roomApi.list()).data
  rooms.value = data
  data.filter(r => r.status === 'occupied').forEach(r => {
    if (!meterInputs[r.id]) meterInputs[r.id] = { water: '', elec: '' }
  })
}

async function loadBills() {
  try { bills.value = (await billApi.list()).data } catch(e) {}
}

onMounted(async () => {
  await Promise.all([loadRooms(), loadBills()])
  try { settings.value = (await settingsApi.get()).data } catch(e) {}
})
</script>
