<template>
  <div class="page">
    <h1 class="page-title">AI 企业安全核查</h1>
    <p class="page-desc">输入企业信息和岗位描述，AI 将自动分析风险并给出安全建议</p>

    <div class="card form-card">
      <el-form :model="form" label-width="120px">
        <el-form-item label="公司名称">
          <el-input v-model="form.companyName" placeholder="请输入公司全称" />
        </el-form-item>
        <el-form-item label="统一社会信用代码">
          <el-input v-model="form.creditCode" placeholder="18位信用代码（选填）" />
        </el-form-item>
        <el-form-item label="岗位描述">
          <el-input v-model="form.jobDescription" type="textarea" :rows="5" placeholder="粘贴岗位描述内容，AI 将分析风险关键词" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="doCheck">🔍 开始安全核查</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <template v-if="result">
      <h2 class="section-title">核查结果</h2>
      <div class="result-card" :class="riskClass">
        <div class="result-header">
          <div class="score-circle" :class="riskClass">
            <span class="score-num">{{ result.safetyScore }}</span>
            <span class="score-label">安全评分</span>
          </div>
          <div class="result-tags">
            <span class="tag" :class="result.enterpriseStatus === '存续' ? 'tag-success' : 'tag-error'">{{ result.enterpriseStatus }}</span>
            <span class="tag" :class="'tag-' + result.riskLevel">{{ result.riskLevel }}</span>
          </div>
        </div>
        <div class="result-body">
          <div class="result-row">
            <span class="result-label">风险说明</span>
            <span>{{ result.riskDescription || '未发现明显风险' }}</span>
          </div>
          <div class="result-row">
            <span class="result-label">报名建议</span>
            <span :class="result.riskLevel === '高风险' ? 'text-error' : 'text-success'">{{ result.suggestion }}</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { aiCheck } from '../../api/ai'

const form = reactive({ companyName: '', creditCode: '', jobDescription: '' })
const result = ref(null)
const loading = ref(false)

const riskClass = computed(() => {
  if (!result.value) return ''
  return { '低风险': 'risk-low', '中风险': 'risk-mid', '高风险': 'risk-high' }[result.value.riskLevel] || ''
})

const doCheck = async () => {
  if (!form.companyName && !form.jobDescription) { ElMessage.warning('请至少填写公司名称或岗位描述'); return }
  loading.value = true
  try { const res = await aiCheck(form); result.value = res.data } catch (e) {} finally { loading.value = false }
}
const resetForm = () => { form.companyName = ''; form.creditCode = ''; form.jobDescription = ''; result.value = null }
</script>

<style scoped>
.page { max-width: 800px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; }
.page-desc { color: var(--color-steel); font-size: 14px; margin: 6px 0 24px; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 28px; }
.section-title { font-size: 18px; font-weight: 600; color: var(--color-ink); margin: 28px 0 16px; }

.result-card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 28px; border-left: 4px solid var(--color-hairline-strong); }
.result-card.risk-low { border-left-color: var(--color-success); background: var(--tint-mint); }
.result-card.risk-mid { border-left-color: var(--color-warning); background: var(--tint-peach); }
.result-card.risk-high { border-left-color: var(--color-error); background: #fde0e0; }

.result-header { display: flex; align-items: center; gap: 24px; margin-bottom: 20px; }
.score-circle { width: 80px; height: 80px; border-radius: var(--radius-full); background: var(--color-canvas); display: flex; flex-direction: column; align-items: center; justify-content: center; border: 3px solid var(--color-hairline-strong); }
.score-circle.risk-low { border-color: var(--color-success); }
.score-circle.risk-mid { border-color: var(--color-warning); }
.score-circle.risk-high { border-color: var(--color-error); }
.score-num { font-size: 26px; font-weight: 700; color: var(--color-ink); }
.score-label { font-size: 11px; color: var(--color-stone); }
.result-tags { display: flex; gap: 10px; }
.tag { font-size: 13px; font-weight: 600; padding: 4px 12px; border-radius: var(--radius-full); }
.tag-success { background: var(--tint-mint); color: #1a6e2a; }
.tag-error { background: #fde0e0; color: #9e1b1b; }
.tag-低风险 { background: var(--tint-mint); color: #1a6e2a; }
.tag-中风险 { background: var(--tint-peach); color: #793400; }
.tag-高风险 { background: #fde0e0; color: #9e1b1b; }

.result-body { display: flex; flex-direction: column; gap: 12px; }
.result-row { display: flex; gap: 12px; font-size: 14px; }
.result-label { color: var(--color-stone); min-width: 80px; flex-shrink: 0; }
.text-error { color: var(--color-error); font-weight: 500; }
.text-success { color: var(--color-success); font-weight: 500; }
</style>
