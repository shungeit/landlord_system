<template>
  <div>
    <!-- Search / filter toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <div class="search-wrap">
          <svg class="search-icon" style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/></svg>
          <input v-model="search" class="search-input" placeholder="搜索租客/房号..." />
        </div>
        <select v-model="filterStatus" style="padding:9px 12px;border:1px solid var(--border);border-radius:12px;font-size:13.5px;background:white">
          <option value="">全部合同</option>
          <option value="signed">已签约</option>
          <option value="unsigned">未签约</option>
        </select>
      </div>
    </div>

    <!-- Empty state -->
    <div v-if="filtered.length===0"
         style="text-align:center;padding:80px;background:white;border-radius:16px;border:1px solid #e2e8f0;color:#94a3b8">
      <svg style="width:56px;height:56px;margin:0 auto 16px;color:#e2e8f0" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
      暂无有效合同
    </div>

    <!-- Contract cards -->
    <div style="display:flex;flex-direction:column;gap:14px">
      <div v-for="r in filtered" :key="r.id"
           class="contract-card"
           @mouseover="$event.currentTarget.style.boxShadow='0 4px 20px rgba(0,0,0,0.10)'"
           @mouseleave="$event.currentTarget.style.boxShadow='0 1px 3px rgba(0,0,0,0.04)'">
        <!-- Left info -->
        <div style="flex:1;min-width:0">
          <div style="display:flex;align-items:center;gap:10px;margin-bottom:10px;flex-wrap:wrap">
            <span style="font-size:18px;font-weight:800;color:#0f172a">{{ r.tenant }}</span>
            <span class="badge badge-blue">租约中</span>
            <span :class="['badge', r.contractStatus==='signed'?'badge-green':'badge-yellow']" style="display:inline-flex;align-items:center;gap:3px">
              <svg v-if="r.contractStatus==='signed'" style="width:11px;height:11px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="3"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/></svg>
              <svg v-else style="width:11px;height:11px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
              {{ r.contractStatus==='signed' ? '已签约' : '未签约' }}
            </span>
          </div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:5px 20px">
            <span style="font-size:13px;color:#64748b">房源：<b style="color:#374151">{{ r.building }} {{ r.id }}</b></span>
            <span style="font-size:13px;color:#64748b">电话：<b style="color:#374151">{{ r.phone || '-' }}</b></span>
            <span style="font-size:13px;color:#64748b">身份证：<span style="color:#374151">{{ r.idCard || '-' }}</span></span>
            <span style="font-size:13px;color:#64748b">押金：<b style="color:#374151">¥{{ r.deposit || 0 }}</b></span>
          </div>
          <div v-if="r.contractStatus==='signed' && r.signDate"
               style="margin-top:8px;display:inline-block;font-size:12px;color:#16a34a;background:#f0fdf4;padding:3px 10px;border-radius:6px">
            签约时间：{{ r.signDate }}
          </div>
        </div>

        <!-- Right actions -->
        <div class="contract-card-right">
          <div style="text-align:right">
            <div style="font-size:11px;color:#94a3b8;text-transform:uppercase;letter-spacing:0.5px;font-weight:600">租期至</div>
            <div style="font-weight:800;color:#374151;font-size:16px;margin-top:2px">{{ r.leaseEnd || '长期' }}</div>
            <div style="font-size:20px;font-weight:900;color:#4f46e5;margin-top:4px">¥{{ r.rent }}/月</div>
          </div>
          <div style="display:flex;flex-direction:column;gap:8px;width:100%">
            <button v-if="r.contractStatus==='unsigned'" class="btn btn-primary" style="justify-content:center" @click="openSign(r)">
              <svg style="width:15px;height:15px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z"/></svg>
              签署电子合同
            </button>
            <button v-else class="btn btn-secondary btn-sm" style="justify-content:center" @click="openSign(r)">
              <svg style="width:14px;height:14px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"/></svg>
              查看 / 导出
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Contract sign modal -->
    <div v-if="signModal.show" class="modal-mask" @click.self="signModal.show=false">
      <div class="modal-box modal-contract">
        <!-- Gradient header -->
        <div style="background:linear-gradient(135deg,#4f46e5,#7c3aed);padding:20px 24px;display:flex;align-items:center;justify-content:space-between;border-radius:24px 24px 0 0;flex-shrink:0">
          <div style="display:flex;align-items:center;gap:12px;color:white">
            <div style="padding:8px;background:rgba(255,255,255,0.2);border-radius:10px">
              <svg style="width:22px;height:22px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
            </div>
            <span style="font-size:18px;font-weight:700">电子合同签署</span>
          </div>
          <div style="display:flex;gap:8px">
            <button @click="exportPDF" style="display:flex;align-items:center;gap:6px;background:rgba(255,255,255,0.15);border:1px solid rgba(255,255,255,0.25);color:white;padding:7px 14px;border-radius:10px;font-size:13px;font-weight:600;cursor:pointer;transition:background 0.15s" @mouseover="$event.currentTarget.style.background='rgba(255,255,255,0.25)'" @mouseleave="$event.currentTarget.style.background='rgba(255,255,255,0.15)'">
              <svg style="width:15px;height:15px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
              导出 PDF
            </button>
            <button @click="signModal.show=false" class="modal-close-white">✕</button>
          </div>
        </div>

        <!-- Contract content area -->
        <div style="flex:1;overflow-y:auto;padding:28px 32px;background:#f8fafc">
          <div id="contractContent" class="contract-doc">
            <!-- Title -->
            <div style="text-align:center;margin-bottom:16px;padding-bottom:12px;border-bottom:2px solid #374151">
              <h2 style="font-size:22px;font-weight:900;color:#0f172a;letter-spacing:6px;margin-bottom:0">房屋租赁合同</h2>
            </div>

            <!-- Parties -->
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:4px 24px;border:1px solid #d1d5db;padding:10px 14px;margin-bottom:12px;font-size:13px;font-weight:600;color:#1e293b">
              <div>甲方（出租人）：<strong>智慧房东</strong></div>
              <div>电话号码：<strong>138****8888</strong></div>
              <div>乙方（承租人）：<strong>{{ signModal.room?.tenant }}</strong></div>
              <div>电话号码：<strong>{{ signModal.room?.phone }}</strong></div>
            </div>

            <!-- Intro -->
            <p style="margin-bottom:10px;text-align:justify;text-indent:2em;line-height:1.7;font-size:13px">根据甲乙双方在平等、自愿、互利的基础上，经协商一致，为明确双方之间的权利义务关系，就甲方将其合法拥有的房屋出租给乙方使用，乙方承租甲方房屋事宜，订立本合同。</p>

            <!-- Section 1 -->
            <div style="margin-bottom:8px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>一、房屋地址</p>
              <p style="padding-left:14px;line-height:1.7;font-size:13px">泰兴市虹桥镇九圩村虹桥组 <strong>{{ signModal.room?.id }}</strong> 号 <strong>{{ signModal.room?.building }}</strong> 室。</p>
            </div>

            <!-- Section 2 -->
            <div style="margin-bottom:8px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>二、租赁期限及约定</p>
              <div style="padding-left:14px;display:flex;flex-direction:column;gap:4px;line-height:1.7;font-size:13px">
                <p>1、该房屋性质为年住房，最低租赁期 <strong>{{ leasePeriodYears }}</strong> 年，自 <strong>{{ signModal.room?.leaseStart }}</strong> 至 <strong>{{ signModal.room?.leaseEnd || '无固定期限' }}</strong> 止。</p>
                <p style="text-align:justify">2、房屋租金：每月为大写 <strong>{{ rentCN }}</strong> 元整（小写¥<strong>{{ signModal.room?.rent }}</strong> 元），另交押金为大写 <strong>{{ depositCN }}</strong> 元（小写¥<strong>{{ signModal.room?.deposit || 0 }}</strong> 元）。房屋终止租赁，甲方验收无误后，将押金退还乙方，不计算利息。</p>
                <p>3、乙方向甲方承诺，租赁该房屋仅作普通住房使用。</p>
                <p>4、租赁期间任何一方提出终止合同，须提前5天告知对方，甲方不得拒绝退还押金，但房屋剩余租金不退；否则租赁期未满押金不予退还。</p>
                <p>5、租赁期满甲方有权收回出租房，乙方续租须提前5天通知甲方，经甲方同意后重新签订租赁合同。</p>
                <p style="text-align:justify">6、租金每月1号起计算，先交后租；水费按人头算 <strong>20元/月/人</strong>，洗衣机水费 <strong>10元/月/人</strong>，跟房租一起付；电费按表实交，月底结算。</p>
              </div>
            </div>

            <!-- Section 3 -->
            <div style="margin-bottom:8px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>三、房屋修缮与使用</p>
              <div style="padding-left:14px;display:flex;flex-direction:column;gap:4px;line-height:1.7;font-size:13px">
                <p>1、在租赁期内，甲方应保证出租房的使用安全。</p>
                <p>2、乙方应合理使用房屋及附属设施，如因使用不当造成损坏，乙方自费负责维修。</p>
                <p style="text-align:justify">3、租赁期内承租人是该房屋的实际管理人，房屋内发生的所有安全事故由承租人承担，出租方不承担任何责任；承租方拖欠房租超过 <strong>5天</strong> 出租方有权立即无条件收回房屋。</p>
                <p>4、乙方交还房屋时，需结清所有费用，保持房屋完好整洁，甲方退还押金。</p>
              </div>
            </div>

            <!-- Section 4 -->
            <div style="margin-bottom:8px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>四、争议解决办法</p>
              <p style="padding-left:14px;line-height:1.7;font-size:13px">若甲乙双方因意见不一致造成纠纷，先协商解决，协商不成由当地人民法院仲裁解决。</p>
            </div>

            <!-- Section 5 -->
            <div style="margin-bottom:12px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>五、本协议一式两份，甲乙各执一份，签字后即行生效。</p>
              <p style="padding-left:14px;font-size:12px;color:#6b7280;line-height:1.6">备注：本合同电子版具有法律效力，签署即代表双方认可合同条款。</p>
            </div>

            <!-- Signatures -->
            <div style="margin-top:16px;padding-top:12px;border-top:1px solid #374151;display:flex;justify-content:space-between;align-items:flex-end;gap:20px">
              <div style="text-align:center;min-width:160px">
                <p style="font-size:13px;font-weight:700;margin-bottom:14px;color:#0f172a">甲方（签字）：</p>
                <div style="font-size:20px;color:#0f172a;font-family:serif;margin-bottom:6px">智慧房东</div>
                <div style="width:100px;height:1px;background:#374151;margin:0 auto 4px"></div>
                <p style="font-size:11px;color:#6b7280">（电子签章已验证）</p>
              </div>
              <div style="text-align:center;min-width:160px">
                <p style="font-size:13px;font-weight:700;margin-bottom:14px;color:#0f172a">乙方（签字）：</p>
                <div style="font-size:20px;color:#0f172a;font-family:serif;margin-bottom:6px">{{ signModal.room?.tenant }}</div>
                <div style="width:100px;height:1px;background:#374151;margin:0 auto 4px"></div>
                <div v-if="signModal.room?.contractStatus==='signed'" style="font-size:11px;color:#166534;font-weight:600;margin-top:6px">
                  已电子签署（{{ signModal.room?.signDate }}）
                </div>
                <p v-else style="font-size:11px;color:#6b7280">（待签署）</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Footer -->
        <div style="padding:16px 24px;background:white;border-top:1px solid #f1f5f9;display:flex;justify-content:flex-end;gap:10px;border-radius:0 0 24px 24px;flex-shrink:0">
          <button class="btn btn-secondary" @click="signModal.show=false">暂不签署</button>
          <button v-if="signModal.room?.contractStatus==='unsigned'" class="btn btn-primary" :disabled="saving" @click="confirmSign">
            <svg style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
            {{ saving ? '签署中...' : '确认电子签署' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, inject } from 'vue'
import { roomApi } from '../api/index.js'

const showToast = inject('showToast')
const rooms = ref([])
const search = ref('')
const filterStatus = ref('')
const saving = ref(false)
const signModal = reactive({ show: false, room: null })

const occupiedRooms = computed(() => rooms.value.filter(r => r.status === 'occupied'))
const filtered = computed(() => {
  let list = occupiedRooms.value
  if (search.value) {
    const s = search.value.toLowerCase()
    list = list.filter(r => r.id.toLowerCase().includes(s) || (r.tenant||'').toLowerCase().includes(s))
  }
  if (filterStatus.value) list = list.filter(r => r.contractStatus === filterStatus.value)
  return list
})

const leasePeriodYears = computed(() => {
  const r = signModal.room
  if (!r?.leaseStart || !r?.leaseEnd) return '_'
  const diff = (new Date(r.leaseEnd) - new Date(r.leaseStart)) / (1000 * 60 * 60 * 24 * 365)
  return Math.round(diff) || 1
})

const rentCN = computed(() => digitUppercase(signModal.room?.rent))
const depositCN = computed(() => digitUppercase(signModal.room?.deposit || 0))

function digitUppercase(n) {
  const num = parseFloat(n) || 0
  if (num === 0) return '零'
  const digits = ['零','壹','贰','叁','肆','伍','陆','柒','捌','玖']
  const units = ['','拾','佰','仟']
  const bigUnits = ['','万','亿']
  const integer = Math.floor(Math.abs(num))
  const str = integer.toString()
  let result = ''
  const groups = []
  let tmp = str
  while (tmp.length > 4) { groups.unshift(tmp.slice(-4)); tmp = tmp.slice(0,-4) }
  groups.unshift(tmp)
  for (let g = 0; g < groups.length; g++) {
    const grp = groups[g].padStart(4,'0')
    let grpStr = ''
    for (let i = 0; i < grp.length; i++) {
      const d = parseInt(grp[i])
      const u = units[3-i]
      if (d !== 0) { grpStr += digits[d] + u }
      else if (grpStr && !grpStr.endsWith('零')) { grpStr += '零' }
    }
    grpStr = grpStr.replace(/零+$/,'')
    if (grpStr) result += grpStr + bigUnits[groups.length-1-g]
  }
  return result.replace(/零([万亿])/g,'$1').replace(/零+/g,'零').replace(/^零/,'') || '零'
}

async function load() {
  try { rooms.value = (await roomApi.list()).data } catch(e) {}
}

function openSign(room) {
  signModal.room = room
  signModal.show = true
}

async function confirmSign() {
  if (!signModal.room) return
  if (!confirm(`确认代表租客 ${signModal.room.tenant} 签署该合同吗？签署后合同将正式生效。`)) return
  saving.value = true
  try {
    const updated = (await roomApi.signContract(signModal.room.id)).data
    signModal.room = updated
    rooms.value = rooms.value.map(r => r.id === updated.id ? updated : r)
    showToast('合同签署成功')
  } catch(e) {
    showToast(e.response?.data?.message || '签署失败', 'error')
  } finally { saving.value = false }
}

async function exportPDF() {
  try {
    const { default: html2canvas } = await import('html2canvas')
    const { default: jsPDF } = await import('jspdf')
    const el = document.getElementById('contractContent')
    showToast('正在生成PDF，请稍候...')
    const canvas = await html2canvas(el, { scale: 2, useCORS: true, backgroundColor: '#ffffff' })
    const imgData = canvas.toDataURL('image/png')
    const pdf = new jsPDF('p', 'mm', 'a4')
    const pW = pdf.internal.pageSize.getWidth()
    const pH = pdf.internal.pageSize.getHeight()
    const imgH = (canvas.height * pW) / canvas.width
    let left = imgH
    let pos = 0
    pdf.addImage(imgData, 'PNG', 0, pos, pW, imgH)
    left -= pH
    while (left > 0) {
      pos = left - imgH
      pdf.addPage()
      pdf.addImage(imgData, 'PNG', 0, pos, pW, imgH)
      left -= pH
    }
    const name = signModal.room ? `租赁合同_${signModal.room.tenant}_${signModal.room.id}.pdf` : '租赁合同.pdf'
    pdf.save(name)
    showToast('PDF导出成功')
  } catch(e) {
    showToast('PDF生成失败，请重试', 'error')
    console.error(e)
  }
}

onMounted(load)
</script>

<style scoped>
.contract-card {
  background: white;
  padding: 24px 28px;
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
  transition: box-shadow 0.2s;
}
.contract-card-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
  border-left: 1px solid #f1f5f9;
  padding-left: 24px;
  flex-shrink: 0;
  min-width: 160px;
}

.contract-doc {
  background: white;
  padding: 48px;
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  font-size: 14px;
  line-height: 1.8;
  color: #374151;
  font-family: 'Noto Serif SC', Georgia, 'SimSun', serif;
}
.contract-section-title {
  font-size: 16px;
  font-weight: 800;
  color: #0f172a;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.contract-section-bar {
  display: inline-block;
  width: 4px;
  height: 20px;
  background: #4f46e5;
  border-radius: 2px;
}

@media (max-width: 768px) {
  .contract-card { flex-direction: column; padding: 18px 16px; gap: 16px; }
  .contract-card-right { border-left: none; border-top: 1px solid #f1f5f9; padding-left: 0; padding-top: 14px; width: 100%; align-items: flex-start; flex-direction: row; justify-content: space-between; align-items: center; }
  .contract-doc { padding: 20px 14px; font-size: 13px; }
}
</style>
