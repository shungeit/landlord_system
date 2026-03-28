<template>
  <div style="display:flex;flex-direction:column;gap:20px">
    <div v-if="room">
      <!-- Stat cards row -->
      <div class="grid-3" style="gap:16px;margin-bottom:20px">
        <div class="card" style="padding:20px;display:flex;align-items:center;gap:14px">
          <div style="width:46px;height:46px;border-radius:12px;background:#eff6ff;display:flex;align-items:center;justify-content:center;flex-shrink:0">
            <svg style="width:22px;height:22px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"/></svg>
          </div>
          <div>
            <div style="font-size:12px;color:#64748b;font-weight:500;letter-spacing:0.3px">我的房源</div>
            <div style="font-size:22px;font-weight:900;color:#0f172a;margin-top:2px">{{ room.id }}</div>
            <div style="font-size:12px;color:#64748b">{{ room.building }}</div>
          </div>
        </div>
        <div class="card" style="padding:20px;display:flex;align-items:center;gap:14px">
          <div style="width:46px;height:46px;border-radius:12px;background:#f0fdf4;display:flex;align-items:center;justify-content:center;flex-shrink:0">
            <svg style="width:22px;height:22px;color:#16a34a" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
          </div>
          <div>
            <div style="font-size:12px;color:#64748b;font-weight:500;letter-spacing:0.3px">月租金</div>
            <div style="font-size:22px;font-weight:900;color:#16a34a;margin-top:2px">¥{{ room.rent }}</div>
            <div style="font-size:12px;color:#64748b">每月应缴</div>
          </div>
        </div>
        <div class="card" style="padding:20px;display:flex;align-items:center;gap:14px">
          <div style="width:46px;height:46px;border-radius:12px;background:#fef2f2;display:flex;align-items:center;justify-content:center;flex-shrink:0">
            <svg style="width:22px;height:22px;color:#dc2626" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/></svg>
          </div>
          <div>
            <div style="font-size:12px;color:#64748b;font-weight:500;letter-spacing:0.3px">待缴账单</div>
            <div style="font-size:22px;font-weight:900;color:#dc2626;margin-top:2px">¥{{ unpaidTotal }}</div>
            <div style="font-size:12px;color:#64748b">{{ unpaidCount }} 笔未缴</div>
          </div>
        </div>
      </div>

      <!-- Meter readings -->
      <div class="grid-2" style="gap:16px;margin-bottom:20px">
        <div style="background:#eff6ff;border:1px solid #bfdbfe;border-radius:14px;padding:20px">
          <div style="display:flex;align-items:center;gap:6px;margin-bottom:8px;color:#1e40af;font-weight:700;font-size:13px">
            <svg style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M19.428 15.428a2 2 0 00-1.022-.547l-2.384-.477a6 6 0 00-3.86.517l-.318.158a6 6 0 01-3.86.517L6.05 15.21a2 2 0 00-1.806.547M8 4h8l-1 1v5.172a2 2 0 00.586 1.414l5 5c1.26 1.26.367 3.414-1.415 3.414H4.828c-1.782 0-2.674-2.154-1.414-3.414l5-5A2 2 0 009 10.172V5L8 4z" /></svg>
            水表读数
          </div>
          <div style="font-size:32px;font-weight:900;color:#0f172a">{{ room.waterReading?.toFixed(2) }}</div>
          <div style="font-size:13px;color:#64748b;margin-top:4px">吨 · 起始读数：{{ room.startWater }} 吨</div>
        </div>
        <div style="background:#fffbeb;border:1px solid #fcd34d;border-radius:14px;padding:20px">
          <div style="display:flex;align-items:center;gap:6px;margin-bottom:8px;color:#92400e;font-weight:700;font-size:13px">
            <svg style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M13 10V3L4 14h7v7l9-11h-7z" /></svg>
            电表读数
          </div>
          <div style="font-size:32px;font-weight:900;color:#0f172a">{{ room.elecReading?.toFixed(2) }}</div>
          <div style="font-size:13px;color:#64748b;margin-top:4px">度 · 起始读数：{{ room.startElec }} 度</div>
        </div>
      </div>

      <!-- Room photo + info -->
      <div class="card" style="margin-bottom:20px">
        <div class="card-title">
          <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"/></svg>
          房源信息
        </div>
        <div style="display:flex;gap:20px;align-items:flex-start">
          <div v-if="room.photo" style="width:120px;height:90px;border-radius:12px;overflow:hidden;flex-shrink:0">
            <img :src="room.photo" style="width:100%;height:100%;object-fit:cover" />
          </div>
          <div v-else style="width:120px;height:90px;border-radius:12px;background:#f1f5f9;display:flex;align-items:center;justify-content:center;flex-shrink:0">
            <svg style="width:36px;height:36px;color:#cbd5e1" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"/></svg>
          </div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px 24px;flex:1">
            <div><div style="font-size:11px;color:#94a3b8;font-weight:600;text-transform:uppercase;letter-spacing:0.5px;margin-bottom:3px">租客姓名</div><div style="font-weight:700;color:#0f172a">{{ room.tenant }}</div></div>
            <div><div style="font-size:11px;color:#94a3b8;font-weight:600;text-transform:uppercase;letter-spacing:0.5px;margin-bottom:3px">租期开始</div><div style="font-weight:600;color:#374151">{{ room.leaseStart || '-' }}</div></div>
            <div><div style="font-size:11px;color:#94a3b8;font-weight:600;text-transform:uppercase;letter-spacing:0.5px;margin-bottom:3px">手机号</div><div style="font-weight:600;color:#374151">{{ room.phone || '-' }}</div></div>
            <div><div style="font-size:11px;color:#94a3b8;font-weight:600;text-transform:uppercase;letter-spacing:0.5px;margin-bottom:3px">租期结束</div><div style="font-weight:600;color:#374151">{{ room.leaseEnd || '长期' }}</div></div>
          </div>
        </div>
      </div>

      <!-- Recent bills -->
      <div class="card">
        <div class="card-title">
          <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/></svg>
          最近账单
        </div>
        <div v-if="bills.length===0" style="text-align:center;padding:30px;color:#94a3b8">暂无账单记录</div>
        <div v-for="b in bills.slice(0,5)" :key="b.id"
             style="display:flex;justify-content:space-between;align-items:center;padding:14px 0;border-bottom:1px solid #f1f5f9">
          <div>
            <div style="font-weight:700;color:#0f172a">{{ b.date }}</div>
            <div style="font-size:12px;color:#94a3b8;margin-top:2px">房租 ¥{{ b.rent }} · 水费 ¥{{ b.waterCost }} · 电费 ¥{{ b.elecCost }}</div>
          </div>
          <div style="display:flex;align-items:center;gap:12px">
            <div style="font-size:20px;font-weight:900;color:#4f46e5">¥{{ b.total }}</div>
            <span :class="['badge', b.status==='paid'?'badge-green':'badge-red']">
              {{ b.status==='paid' ? '已缴纳' : '待缴纳' }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <div v-else style="text-align:center;padding:80px;background:white;border-radius:16px;border:1px solid #e2e8f0;color:#94a3b8">
      <svg style="width:56px;height:56px;margin:0 auto 16px;color:#e2e8f0" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"/></svg>
      暂无关联房间信息
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { roomApi, billApi } from '../../api/index.js'

const room = ref(null)
const bills = ref([])

const unpaidTotal = computed(() => bills.value.filter(b => b.status !== 'paid').reduce((s, b) => s + parseFloat(b.total), 0).toFixed(2))
const unpaidCount = computed(() => bills.value.filter(b => b.status !== 'paid').length)

onMounted(async () => {
  try {
    const rooms = (await roomApi.list()).data
    room.value = rooms.length > 0 ? rooms[0] : null
    if (room.value) {
      bills.value = (await billApi.list()).data
    }
  } catch(e) {}
})
</script>
