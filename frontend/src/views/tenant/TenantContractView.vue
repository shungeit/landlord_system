<template>
  <div style="max-width:800px">
    <div v-if="room">
      <!-- Status banner -->
      <div :style="`background:${room.contractStatus==='signed'?'linear-gradient(135deg,#059669,#10b981)':'linear-gradient(135deg,#d97706,#f59e0b)'};border-radius:16px;padding:22px 28px;margin-bottom:20px;display:flex;align-items:center;justify-content:space-between`">
        <div>
          <div style="font-size:13px;color:rgba(255,255,255,0.85);font-weight:500;margin-bottom:6px">合同状态</div>
          <div style="font-size:22px;font-weight:900;color:white">{{ room.contractStatus==='signed' ? '已签约' : '待签约' }}</div>
          <div style="font-size:13px;color:rgba(255,255,255,0.75);margin-top:4px">
            {{ room.contractStatus==='signed' ? `合同已生效 · 签署于 ${room.signDate || '未知日期'}` : '合同尚未签署，请联系管理员或点击下方按钮签署' }}
          </div>
        </div>
        <div style="display:flex;flex-direction:column;gap:8px;align-items:flex-end">
          <button v-if="room.contractStatus==='unsigned'" class="btn btn-primary" @click="openSign">
            <svg style="width:15px;height:15px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z"/></svg>
            签署电子合同
          </button>
          <button v-else class="btn btn-secondary btn-sm" @click="openSign">
            <svg style="width:14px;height:14px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"/></svg>
            查看 / 导出
          </button>
        </div>
      </div>

      <!-- Contract details grid -->
      <div class="card">
        <div class="card-title">
          <svg style="width:18px;height:18px;color:#4f46e5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
          合同信息
        </div>
        <div class="grid-2" style="gap:12px">
          <div v-for="(item,i) in contractItems" :key="i" style="padding:14px;background:#f8fafc;border-radius:12px">
            <div style="font-size:11px;color:#94a3b8;text-transform:uppercase;letter-spacing:0.5px;font-weight:600;margin-bottom:4px">{{ item.label }}</div>
            <div :style="`font-weight:700;color:${item.accent||'#0f172a'};font-size:${item.large?'19px':'15px'}`">{{ item.value }}</div>
          </div>
        </div>
      </div>

      <div style="display:grid;grid-template-columns:1fr 1fr;gap:14px;margin-top:14px">
        <div style="background:#eff6ff;border:1px solid #bfdbfe;border-radius:14px;padding:18px">
          <div style="font-size:12px;color:#1e40af;font-weight:700;margin-bottom:8px">起始水表读数</div>
          <div style="font-size:24px;font-weight:900;color:#0f172a">{{ room.startWater }}</div>
          <div style="font-size:12px;color:#64748b;margin-top:4px">吨</div>
        </div>
        <div style="background:#fffbeb;border:1px solid #fcd34d;border-radius:14px;padding:18px">
          <div style="font-size:12px;color:#92400e;font-weight:700;margin-bottom:8px">起始电表读数</div>
          <div style="font-size:24px;font-weight:900;color:#0f172a">{{ room.startElec }}</div>
          <div style="font-size:12px;color:#64748b;margin-top:4px">度</div>
        </div>
      </div>
    </div>

    <div v-else style="text-align:center;padding:80px;background:white;border-radius:16px;border:1px solid #e2e8f0;color:#94a3b8">
      <svg style="width:56px;height:56px;margin:0 auto 16px;color:#e2e8f0" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
      暂无合同信息
    </div>

    <!-- Contract modal (same as admin) -->
    <div v-if="showModal" class="modal-mask" @click.self="showModal=false">
      <div class="modal-box modal-contract">
        <div style="background:linear-gradient(135deg,#4f46e5,#7c3aed);padding:20px 24px;display:flex;align-items:center;justify-content:space-between;border-radius:24px 24px 0 0;flex-shrink:0">
          <div style="display:flex;align-items:center;gap:12px;color:white">
            <div style="padding:8px;background:rgba(255,255,255,0.2);border-radius:10px">
              <svg style="width:22px;height:22px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
            </div>
            <span style="font-size:18px;font-weight:700">电子合同签署</span>
          </div>
          <div style="display:flex;gap:8px">
            <button @click="exportPDF" style="display:flex;align-items:center;gap:6px;background:rgba(255,255,255,0.15);border:1px solid rgba(255,255,255,0.25);color:white;padding:7px 14px;border-radius:10px;font-size:13px;font-weight:600;cursor:pointer">
              <svg style="width:15px;height:15px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
              导出 PDF
            </button>
            <button @click="showModal=false" class="modal-close-white">✕</button>
          </div>
        </div>

        <div style="flex:1;overflow-y:auto;padding:20px 24px;background:#f8fafc">
          <div id="tenantContractContent" class="contract-doc">
            <div style="text-align:center;margin-bottom:18px;padding-bottom:12px;border-bottom:2px solid #0f172a">
              <h2 style="font-size:22px;font-weight:900;color:#0f172a;letter-spacing:6px;margin-bottom:0">房屋租赁合同</h2>
            </div>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:4px 24px;border:1px solid #d1d5db;padding:10px 14px;border-radius:4px;margin-bottom:14px;font-weight:600;color:#1e293b">
              <div>甲方（出租人）：<strong>智慧房东</strong></div>
              <div>电话号码：<strong>138****8888</strong></div>
              <div>乙方（承租人）：<strong>{{ room?.tenant }}</strong></div>
              <div>电话号码：<strong>{{ room?.phone }}</strong></div>
            </div>
            <p style="margin-bottom:12px;text-align:justify;text-indent:2em;line-height:1.7">根据双方平等自愿协商，就甲方将其合法拥有的房屋出租给乙方使用事宜，订立本合同。</p>
            <div style="margin-bottom:12px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>一、房屋地址</p>
              <p style="padding-left:14px;line-height:1.7">泰兴市虹桥镇九圩村虹桥组&nbsp;<strong>{{ room?.id }}</strong>&nbsp;号&nbsp;<strong>{{ room?.building }}</strong>&nbsp;室。</p>
            </div>
            <div style="margin-bottom:12px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>二、租赁期限及约定</p>
              <div style="padding-left:14px;line-height:1.7">
                <p>1、租赁期&nbsp;<strong>{{ leasePeriodYears }}</strong>&nbsp;年，自&nbsp;<strong>{{ room?.leaseStart }}</strong>&nbsp;至&nbsp;<strong>{{ room?.leaseEnd || '无固定期限' }}</strong>&nbsp;止。</p>
                <p>2、月租金大写&nbsp;<strong>{{ rentCN }}</strong>&nbsp;元整（小写¥<strong>{{ room?.rent }}</strong>&nbsp;元），押金大写&nbsp;<strong>{{ depositCN }}</strong>&nbsp;元（小写¥<strong>{{ room?.deposit || 0 }}</strong>&nbsp;元）。</p>
                <p>3、乙方承诺租赁该房屋仅作普通住房使用。</p>
                <p>4、提前终止合同须提前5天告知对方；租期未满押金不予退还。</p>
                <p>5、租金每月1号起计，先交后租；水费20元/月/人，电费按表实交月底结算。</p>
              </div>
            </div>
            <div style="margin-bottom:12px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>三、房屋修缮与使用</p>
              <div style="padding-left:14px;line-height:1.7">
                <p>1、甲方保证出租房使用安全；乙方应合理使用，损坏自费维修。</p>
                <p>2、租赁期内安全事故由承租人承担，出租方不负责任。</p>
                <p>3、乙方退房时需结清费用，保持房屋完好，甲方退还押金。</p>
              </div>
            </div>
            <div style="margin-bottom:12px">
              <p class="contract-section-title"><span class="contract-section-bar"></span>四、争议解决</p>
              <p style="padding-left:14px;line-height:1.7">双方纠纷先协商，协商不成由当地人民法院仲裁解决。</p>
            </div>
            <p style="margin-bottom:16px;line-height:1.7;font-weight:600">五、本协议一式两份，甲乙各执一份，签字后即行生效。</p>
            <div style="margin-top:20px;padding-top:16px;border-top:1px solid #d1d5db;display:flex;justify-content:space-between;align-items:flex-end;gap:20px;flex-wrap:wrap">
              <div style="min-width:140px">
                <p style="font-weight:700;margin-bottom:16px">甲方（签字）：</p>
                <div style="font-size:20px;color:#0f172a;font-family:serif;margin-bottom:4px;font-weight:700">智慧房东</div>
                <p style="font-size:11px;color:#64748b">（电子签章已验证）</p>
              </div>
              <div style="min-width:140px">
                <p style="font-weight:700;margin-bottom:16px">乙方（签字）：</p>
                <div v-if="room?.contractStatus==='signed'">
                  <div style="font-size:20px;color:#0f172a;font-family:serif;margin-bottom:4px;font-weight:700">{{ room?.tenant }}</div>
                  <div style="display:inline-flex;align-items:center;gap:4px;background:#dcfce7;color:#166534;padding:3px 10px;border-radius:4px;font-size:11px;font-weight:700;margin-top:4px">
                    <svg style="width:11px;height:11px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="3"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/></svg>
                    已电子签署 · {{ room?.signDate }}
                  </div>
                </div>
                <div v-else>
                  <div style="font-size:20px;color:#0f172a;font-family:serif;margin-bottom:4px;font-weight:700">{{ room?.tenant }}</div>
                  <p style="font-size:11px;color:#64748b">（待确认签署）</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div style="padding:16px 24px;background:white;border-top:1px solid #f1f5f9;display:flex;justify-content:flex-end;gap:10px;border-radius:0 0 24px 24px;flex-shrink:0">
          <button class="btn btn-secondary" @click="showModal=false">关闭</button>
          <button v-if="room?.contractStatus==='unsigned'" class="btn btn-primary" :disabled="saving" @click="confirmSign">
            <svg style="width:16px;height:16px" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
            {{ saving ? '签署中...' : '确认电子签署' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, inject } from 'vue'
import { roomApi } from '../../api/index.js'

const showToast = inject('showToast')
const room = ref(null)
const showModal = ref(false)
const saving = ref(false)

const contractItems = computed(() => {
  const r = room.value
  if (!r) return []
  return [
    { label: '房号', value: r.id, large: true },
    { label: '楼栋', value: r.building },
    { label: '租客姓名', value: r.tenant || '-' },
    { label: '手机号', value: r.phone || '-' },
    { label: '月租金', value: `¥${r.rent}`, accent: '#4f46e5', large: true },
    { label: '押金', value: `¥${r.deposit || 0}` },
    { label: '租期开始', value: r.leaseStart || '-' },
    { label: '租期结束', value: r.leaseEnd || '长期' },
  ]
})

const leasePeriodYears = computed(() => {
  const r = room.value
  if (!r?.leaseStart || !r?.leaseEnd) return '_'
  const diff = (new Date(r.leaseEnd) - new Date(r.leaseStart)) / (1000 * 60 * 60 * 24 * 365)
  return Math.round(diff) || 1
})

const rentCN = computed(() => digitUppercase(room.value?.rent))
const depositCN = computed(() => digitUppercase(room.value?.deposit || 0))

function digitUppercase(n) {
  const num = parseFloat(n) || 0
  if (num === 0) return '零'
  const digits = ['零','壹','贰','叁','肆','伍','陆','柒','捌','玖']
  const units = ['','拾','佰','仟']
  const bigUnits = ['','万','亿']
  const str = Math.floor(Math.abs(num)).toString()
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
      if (d !== 0) { grpStr += digits[d] + units[3-i] }
      else if (grpStr && !grpStr.endsWith('零')) { grpStr += '零' }
    }
    grpStr = grpStr.replace(/零+$/,'')
    if (grpStr) result += grpStr + bigUnits[groups.length-1-g]
  }
  return result.replace(/零([万亿])/g,'$1').replace(/零+/g,'零').replace(/^零/,'') || '零'
}

function openSign() { showModal.value = true }

async function confirmSign() {
  if (!room.value) return
  if (!confirm(`确认签署该合同吗？签署后合同将正式生效。`)) return
  saving.value = true
  try {
    const updated = (await roomApi.signContract(room.value.id)).data
    room.value = updated
    showToast('合同签署成功')
  } catch(e) {
    showToast(e.response?.data?.message || '签署失败', 'error')
  } finally { saving.value = false }
}

async function exportPDF() {
  try {
    const { default: html2canvas } = await import('html2canvas')
    const { default: jsPDF } = await import('jspdf')
    const el = document.getElementById('tenantContractContent')
    showToast('正在生成PDF，请稍候...')
    const canvas = await html2canvas(el, { scale: 2, useCORS: true, backgroundColor: '#ffffff' })
    const imgData = canvas.toDataURL('image/png')
    const pdf = new jsPDF('p', 'mm', 'a4')
    const pW = pdf.internal.pageSize.getWidth()
    const pH = pdf.internal.pageSize.getHeight()
    const imgH = (canvas.height * pW) / canvas.width
    let left = imgH; let pos = 0
    pdf.addImage(imgData, 'PNG', 0, pos, pW, imgH)
    left -= pH
    while (left > 0) { pos = left - imgH; pdf.addPage(); pdf.addImage(imgData, 'PNG', 0, pos, pW, imgH); left -= pH }
    pdf.save(`租赁合同_${room.value?.tenant}_${room.value?.id}.pdf`)
    showToast('PDF导出成功')
  } catch(e) { showToast('PDF生成失败', 'error') }
}

onMounted(async () => {
  try {
    const rooms = (await roomApi.list()).data
    room.value = rooms.length > 0 ? rooms[0] : null
  } catch(e) {}
})
</script>

<style scoped>
.contract-doc {
  background: white;
  padding: 20px 24px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  font-size: 13px;
  line-height: 1.7;
  color: #374151;
  font-family: 'Noto Serif SC', Georgia, 'SimSun', serif;
}
.contract-section-title {
  font-size: 14px; font-weight: 800; color: #0f172a;
  margin-bottom: 6px; display: flex; align-items: center; gap: 8px;
}
.contract-section-bar {
  display: inline-block; width: 3px; height: 16px;
  background: #0f172a; border-radius: 2px; flex-shrink: 0;
}
@media (max-width: 768px) {
  .contract-doc { padding: 16px 12px; font-size: 12px; }
}
</style>
