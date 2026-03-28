<template>
  <div>
    <!-- Summary cards -->
    <div v-if="bills.length>0" style="display:grid;grid-template-columns:repeat(3,1fr);gap:16px;margin-bottom:20px">
      <div class="card" style="padding:20px;display:flex;align-items:center;gap:14px">
        <div style="width:46px;height:46px;border-radius:12px;background:#eff6ff;display:flex;align-items:center;justify-content:center;flex-shrink:0">
          <svg style="width:22px;height:22px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/></svg>
        </div>
        <div>
          <div style="font-size:12px;color:#64748b;font-weight:500">累计账单</div>
          <div style="font-size:22px;font-weight:900;color:#0f172a;margin-top:2px">¥{{ totalAmount }}</div>
        </div>
      </div>
      <div class="card" style="padding:20px;display:flex;align-items:center;gap:14px">
        <div style="width:46px;height:46px;border-radius:12px;background:#f0fdf4;display:flex;align-items:center;justify-content:center;flex-shrink:0">
          <svg style="width:22px;height:22px;color:#16a34a" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
        </div>
        <div>
          <div style="font-size:12px;color:#64748b;font-weight:500">已缴纳</div>
          <div style="font-size:22px;font-weight:900;color:#16a34a;margin-top:2px">¥{{ paidAmount }}</div>
        </div>
      </div>
      <div class="card" style="padding:20px;display:flex;align-items:center;gap:14px">
        <div style="width:46px;height:46px;border-radius:12px;background:#fef2f2;display:flex;align-items:center;justify-content:center;flex-shrink:0">
          <svg style="width:22px;height:22px;color:#dc2626" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
        </div>
        <div>
          <div style="font-size:12px;color:#64748b;font-weight:500">待缴纳</div>
          <div style="font-size:22px;font-weight:900;color:#dc2626;margin-top:2px">¥{{ unpaidAmount }}</div>
        </div>
      </div>
    </div>

    <div class="table-wrap">
      <div class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>账单日期</th><th>房租</th><th>水用量</th><th>水费</th><th>电用量</th><th>电费</th><th>合计</th><th>缴费状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="bills.length===0" class="empty-row"><td colspan="8">暂无账单记录</td></tr>
            <tr v-for="b in bills" :key="b.id">
              <td style="font-weight:600">{{ b.date }}</td>
              <td>¥{{ b.rent }}</td>
              <td style="color:#1e40af">{{ b.waterUsage?.toFixed(1) }} 吨</td>
              <td style="color:#1e40af">¥{{ b.waterCost }}</td>
              <td style="color:#b45309">{{ b.elecUsage?.toFixed(1) }} 度</td>
              <td style="color:#b45309">¥{{ b.elecCost }}</td>
              <td style="font-weight:800;color:#4f46e5;font-size:15px">¥{{ b.total }}</td>
              <td>
                <span :class="['badge', b.status==='paid'?'badge-green':'badge-red']">
                  {{ b.status==='paid' ? '已缴纳' : '待缴纳' }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { billApi } from '../../api/index.js'

const bills = ref([])

const totalAmount = computed(() => bills.value.reduce((s, b) => s + parseFloat(b.total), 0).toFixed(2))
const paidAmount = computed(() => bills.value.filter(b => b.status==='paid').reduce((s, b) => s + parseFloat(b.total), 0).toFixed(2))
const unpaidAmount = computed(() => bills.value.filter(b => b.status!=='paid').reduce((s, b) => s + parseFloat(b.total), 0).toFixed(2))

onMounted(async () => {
  try { bills.value = (await billApi.list()).data } catch(e) {}
})
</script>
