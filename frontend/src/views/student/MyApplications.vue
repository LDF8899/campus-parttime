<template>
  <div class="page">
    <h1 class="page-title">我的报名</h1>

    <div v-if="breakInfo.isBlacklisted" class="alert alert-error">
      <strong>⚠️ 拉黑通知</strong> — 您因违约已被拉黑至 {{ breakInfo.blacklistEndTime }}，期间无法报名新岗位
    </div>
    <div v-else-if="breakInfo.breakCount > 0" class="alert alert-warn">
      当前违约次数：<strong>{{ breakInfo.breakCount }} / 3</strong>（达到3次将被拉黑1个月）
    </div>

    <div class="card">
      <el-table :data="applications" stripe v-loading="loading">
        <el-table-column prop="jobId" label="岗位ID" width="90" />
        <el-table-column prop="applyTime" label="报名时间" width="170">
          <template #default="{ row }">{{ formatDate(row.applyTime, 16) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <span class="status-tag" :class="'status-' + row.status">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
      </el-table>

      <div v-if="applications.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">📝</div><p>暂无报名记录</p>
      </div>

      <div class="pagination" v-if="total > 0">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize"
                       v-model:current-page="currentPage" @current-change="loadApplications" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyApplications, getBreakInfo } from '../../api/application'
import { formatDate } from '../../utils/format'

const applications = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const breakInfo = ref({ breakCount: 0, blacklistEndTime: null, isBlacklisted: false })

const statusText = (s) => ({ 1: '待确认', 2: '已录用', 3: '已拒绝', 4: '已完成', 5: '违约' }[s] || '未知')

const loadApplications = async () => {
  loading.value = true
  try {
    const res = await getMyApplications({ page: currentPage.value, size: pageSize.value })
    applications.value = res.data.records; total.value = res.data.total
  } catch (e) {} finally { loading.value = false }
}
const loadBreakInfo = async () => { try { const res = await getBreakInfo(); breakInfo.value = res.data } catch (e) {} }

onMounted(() => { loadApplications(); loadBreakInfo() })
</script>

<style scoped>
.page { max-width: 1200px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 20px; }
.alert { padding: 14px 18px; border-radius: var(--radius-md); font-size: 14px; margin-bottom: 16px; }
.alert-error { background: #fde0e0; color: #9e1b1b; }
.alert-warn { background: var(--tint-peach); color: #793400; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 24px; }
.status-tag { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: var(--radius-full); }
.status-1 { background: var(--color-surface); color: var(--color-slate); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.status-4 { background: var(--tint-sky); color: #0761d1; }
.status-5 { background: var(--tint-peach); color: #793400; }
.empty-state { text-align: center; padding: 48px 0; color: var(--color-steel); }
.empty-icon { font-size: 40px; margin-bottom: 8px; }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
