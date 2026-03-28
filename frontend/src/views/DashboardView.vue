<template>
  <div>
    <!-- Date filter bar + export -->
    <div style="background:white;border-radius:16px;border:1px solid #e2e8f0;padding:16px 20px;margin-bottom:20px;display:flex;flex-wrap:wrap;align-items:flex-end;gap:14px">
      <div style="flex:1;min-width:140px">
        <label style="display:block;font-size:11px;font-weight:700;color:#64748b;text-transform:uppercase;letter-spacing:0.7px;margin-bottom:6px">开始日期</label>
        <input v-model="filterStart" type="date" style="width:100%;padding:9px 12px;border:1px solid #e2e8f0;border-radius:10px;font-size:13.5px" @change="load" />
      </div>
      <div style="flex:1;min-width:140px">
        <label style="display:block;font-size:11px;font-weight:700;color:#64748b;text-transform:uppercase;letter-spacing:0.7px;margin-bottom:6px">结束日期</label>
        <input v-model="filterEnd" type="date" style="width:100%;padding:9px 12px;border:1px solid #e2e8f0;border-radius:10px;font-size:13.5px" @change="load" />
      </div>
      <button @click="exportBills" class="btn btn-success" style="white-space:nowrap;flex-shrink:0">
        <svg style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"/></svg>
        导出账单
      </button>
    </div>

    <!-- Room overview stats (all-time) -->
    <div class="grid-4" style="margin-bottom:20px">
      <div class="stat-card">
        <div class="stat-icon" style="background:#e0e7ff">
          <svg style="width:22px;height:22px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"/></svg>
        </div>
        <div class="stat-label">房源总数</div>
        <div class="stat-value" style="color:#4f46e5">{{ stats.totalRooms || 0 }}</div>
        <div class="stat-sub">套房源</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#d1fae5">
          <svg style="width:22px;height:22px;color:#10b981" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"/></svg>
        </div>
        <div class="stat-label">已出租</div>
        <div class="stat-value" style="color:#10b981">{{ stats.occupiedRooms || 0 }}</div>
        <div class="stat-sub">出租率 {{ occupancyRate }}%</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#fef3c7">
          <svg style="width:22px;height:22px;color:#f59e0b" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
        </div>
        <div class="stat-label">已收款</div>
        <div class="stat-value" style="color:#f59e0b;font-size:20px">¥{{ fmt(stats.paidTotal) }}</div>
        <div class="stat-sub">累计收款</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#fee2e2">
          <svg style="width:22px;height:22px;color:#ef4444" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
        </div>
        <div class="stat-label">待收款</div>
        <div class="stat-value" style="color:#ef4444;font-size:20px">¥{{ fmt(stats.unpaidTotal) }}</div>
        <div class="stat-sub">未收账款</div>
      </div>
    </div>

    <!-- 待办事项 -->
    <div style="margin-bottom:20px">
      <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:14px">
        <div style="font-size:18px;font-weight:800;color:#0f172a;display:flex;align-items:center;gap:8px">
          <svg style="width:20px;height:20px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/></svg>
          待办事项
        </div>
        <span style="background:#e0e7ff;color:#4338ca;font-size:12px;font-weight:700;padding:4px 12px;border-radius:9999px">{{ activePendingCount }} 项待处理</span>
      </div>

      <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:16px;padding:16px;display:flex;flex-direction:column;gap:10px">
        <div v-if="pendingTasks.length===0" style="text-align:center;padding:40px;color:#94a3b8;border:1px dashed #cbd5e1;border-radius:12px">
          暂无待办事项
        </div>
        <div v-for="t in pendingTasks" :key="`${t.roomId}-${t.type}`"
             :style="`display:flex;align-items:center;justify-content:space-between;gap:16px;padding:14px 18px;border-radius:14px;border:1px solid #e2e8f0;transition:box-shadow 0.15s;${t.status==='paid'?'background:#f8fafc;opacity:0.7':'background:white'}`"
             @mouseover="$event.currentTarget.style.boxShadow='0 2px 12px rgba(0,0,0,0.06)'"
             @mouseleave="$event.currentTarget.style.boxShadow=''">
          <div style="display:flex;align-items:center;gap:14px">
            <div :style="`width:42px;height:42px;border-radius:50%;display:flex;align-items:center;justify-content:center;flex-shrink:0;${t.status==='paid'?'background:#f1f5f9;color:#94a3b8':t.type==='bill'?'background:#fff7ed;color:#ea580c':'background:#eff6ff;color:#2563eb'}`">
              <svg v-if="t.status==='paid'" style="width:18px;height:18px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/></svg>
              <svg v-else-if="t.type==='bill'" style="width:18px;height:18px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
              <svg v-else style="width:18px;height:18px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2"/></svg>
            </div>
            <div>
              <div style="font-weight:700;color:#0f172a;font-size:14px">{{ t.building }} {{ t.roomId }} — {{ t.tenant }}</div>
              <div style="font-size:12px;color:#64748b;margin-top:2px">
                {{ t.status==='paid' ? '已完成收款' : t.status==='unpaid' ? '待收账单' : '本月尚未生成账单' }}
              </div>
            </div>
          </div>
          <div style="display:flex;align-items:center;gap:10px;flex-shrink:0">
            <div style="font-size:18px;font-weight:900;color:#0f172a">¥{{ fmt(t.amount) }}</div>
            <label v-if="t.status==='unpaid'" style="display:flex;align-items:center;gap:6px;font-size:12.5px;color:#4f46e5;font-weight:600;background:#e0e7ff;padding:5px 12px;border-radius:9999px;cursor:pointer">
              <input type="checkbox" style="accent-color:#4f46e5" @change="togglePay(t.billId)" />
              标记收款
            </label>
            <span v-if="t.status==='paid'" style="font-size:12px;background:#dcfce7;color:#166534;padding:4px 10px;border-radius:9999px;font-weight:700">已完结</span>
            <router-link v-if="t.type==='rent'" to="/meters" style="font-size:12px;background:white;color:#0ea5e9;border:1px solid #bae6fd;padding:5px 12px;border-radius:9999px;font-weight:600;text-decoration:none">去抄表</router-link>
          </div>
        </div>
      </div>
    </div>

    <!-- Filtered financial stats -->
    <div class="grid-4" style="margin-bottom:20px">
      <div v-for="(card, i) in finCards" :key="i" class="card" style="padding:20px">
        <div style="display:flex;justify-content:space-between;align-items:flex-start">
          <div>
            <div style="font-size:11px;font-weight:700;color:#64748b;text-transform:uppercase;letter-spacing:0.5px;margin-bottom:8px">{{ card.label }}</div>
            <div :style="`font-size:24px;font-weight:900;color:${card.color}`">¥{{ fmt(card.value) }}</div>
          </div>
          <div :style="`width:44px;height:44px;border-radius:12px;background:${card.bg};display:flex;align-items:center;justify-content:center;flex-shrink:0`">
            <svg :style="`width:22px;height:22px;color:${card.color}`" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
          </div>
        </div>
        <div style="font-size:11px;color:#94a3b8;margin-top:6px">{{ filterStart }} ~ {{ filterEnd }}</div>
      </div>
    </div>

    <!-- Chart + Recent bills -->
    <div class="grid-2" style="gap:20px">
      <!-- Chart -->
      <div class="card">
        <div class="card-title">
          <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"/></svg>
          费用趋势对比
        </div>
        <div style="height:260px">
          <canvas ref="chartRef"></canvas>
        </div>
      </div>

      <!-- Recent bills -->
      <div class="card">
        <div class="card-title">
          <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
          近期账单明细
        </div>
        <div style="display:flex;flex-direction:column;gap:10px;max-height:260px;overflow-y:auto">
          <div v-if="recentBills.length===0" style="text-align:center;color:#94a3b8;padding:40px">暂无账单记录</div>
          <div v-for="b in recentBills" :key="b.id"
               style="display:flex;justify-content:space-between;align-items:center;padding:12px 14px;background:#f8fafc;border-radius:12px;border:1px solid #f1f5f9">
            <div>
              <div style="font-weight:700;color:#0f172a;font-size:13.5px">{{ b.roomId }} — {{ b.tenant }}</div>
              <div style="font-size:12px;color:#64748b;margin-top:2px">{{ b.date }} &nbsp;·&nbsp; 水¥{{ fmt(b.waterCost) }} 电¥{{ fmt(b.elecCost) }}</div>
            </div>
            <div style="text-align:right">
              <div style="font-weight:800;color:#0f172a;font-size:15px">¥{{ fmt(b.total) }}</div>
              <span :class="['badge', b.status==='paid'?'badge-green':'badge-yellow']" style="margin-top:4px">
                {{ b.status==='paid' ? '已收款' : '待收款' }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Chart, registerables } from 'chart.js'
import { dashboardApi, billApi } from '../api/index.js'
import api from '../api/index.js'

Chart.register(...registerables)

const stats = ref({})
const recentBills = ref([])
const pendingTasks = ref([])
const chartRef = ref(null)
let chartInstance = null

const today = new Date()
const firstDay = new Date(today.getFullYear(), today.getMonth(), 1)
const lastDay  = new Date(today.getFullYear(), today.getMonth() + 1, 0)
const filterStart = ref(firstDay.toISOString().split('T')[0])
const filterEnd   = ref(lastDay.toISOString().split('T')[0])

const occupancyRate = computed(() => {
  if (!stats.value.totalRooms) return 0
  return Math.round((stats.value.occupiedRooms / stats.value.totalRooms) * 100)
})

const activePendingCount = computed(() =>
  pendingTasks.value.filter(t => t.status === 'unbilled' || t.status === 'unpaid').length
)

const finCards = computed(() => [
  { label: '应收总额', value: stats.value.filterTotal, color: '#4f46e5', bg: '#e0e7ff' },
  { label: '房租收入', value: stats.value.filterRent,  color: '#10b981', bg: '#d1fae5' },
  { label: '水费收入', value: stats.value.filterWater, color: '#0ea5e9', bg: '#e0f2fe' },
  { label: '电费收入', value: stats.value.filterElec,  color: '#f59e0b', bg: '#fef3c7' },
])

async function exportBills() {
  try {
    const res = await api.get('/bills/export', {
      params: { startDate: filterStart.value, endDate: filterEnd.value },
      responseType: 'blob'
    })
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `账单导出_${filterStart.value}_${filterEnd.value}.csv`
    a.click()
    URL.revokeObjectURL(url)
  } catch(e) {}
}

function fmt(v) { return v != null ? Number(v).toFixed(2) : '0.00' }

async function load() {
  try {
    const res = await dashboardApi.stats(filterStart.value, filterEnd.value)
    stats.value = res.data
    recentBills.value = res.data.recentBills || []
    pendingTasks.value = res.data.pendingTasks || []
    renderChart(res.data.monthlyChart || {})
  } catch(e) {}
}

async function togglePay(billId) {
  if (!billId) return
  try {
    await billApi.togglePay(billId)
    await load()
  } catch(e) {}
}

function renderChart(monthly) {
  if (chartInstance) chartInstance.destroy()
  const labels = Object.keys(monthly).sort().slice(-6)
  const water = labels.map(l => monthly[l][0])
  const elec  = labels.map(l => monthly[l][1])
  const rent  = labels.map(l => monthly[l][2])
  if (!chartRef.value) return
  chartInstance = new Chart(chartRef.value, {
    type: 'bar',
    data: {
      labels,
      datasets: [
        { label: '房租 (¥)', data: rent,  backgroundColor: '#818cf8', borderRadius: 6 },
        { label: '水费 (¥)', data: water, backgroundColor: '#38bdf8', borderRadius: 6 },
        { label: '电费 (¥)', data: elec,  backgroundColor: '#fbbf24', borderRadius: 6 },
      ]
    },
    options: {
      responsive: true, maintainAspectRatio: false,
      scales: {
        y: { beginAtZero: true, grid: { borderDash: [4,4], color: '#f1f5f9' } },
        x: { grid: { display: false } }
      },
      plugins: { legend: { position: 'bottom', labels: { padding: 16, font: { size: 12 } } } }
    }
  })
}

onMounted(load)
</script>
