<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">报名管理 — 岗位 #{{ jobId }}</h1>
      <el-button @click="router.back()">返回</el-button>
    </div>
    <div class="card">
      <el-table :data="applications" stripe v-loading="loading">
        <el-table-column prop="id" label="报名ID" width="80" />
        <el-table-column prop="studentId" label="学生ID" width="90" />
        <el-table-column prop="applyTime" label="报名时间" width="160">
          <template #default="{ row }">{{ formatDate(row.applyTime, 16) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <span class="status-tag" :class="'status-' + row.status">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-button size="small" type="success" @click="handleHire(row)">录用</el-button>
              <el-button size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
            </template>
            <template v-if="row.status === 2">
              <el-button size="small" type="primary" @click="handleComplete(row)">标记完成</el-button>
              <el-button size="small" type="warning" @click="handleBreak(row)">标记违约</el-button>
            </template>
            <span v-if="row.status >= 3" style="color:var(--color-muted);font-size:13px">—</span>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="applications.length === 0 && !loading" class="empty"><p>📋 暂无报名记录</p></div>
      <div class="pagination" v-if="total > 0">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadApplications" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getJobApplications, hireApplication, rejectApplication, completeApplication, markBreak } from '../../api/application'
import { formatDate } from '../../utils/format'

const route = useRoute(); const router = useRouter(); const jobId = route.params.jobId
const applications = ref([]); const total = ref(0); const currentPage = ref(1); const pageSize = ref(10); const loading = ref(false)
const statusText = (s) => ({ 1: '待确认', 2: '已录用', 3: '已拒绝', 4: '已完成', 5: '违约' }[s] || '未知')

const loadApplications = async () => {
  loading.value = true
  try { const res = await getJobApplications(jobId, { page: currentPage.value, size: pageSize.value }); applications.value = res.data.records; total.value = res.data.total } catch (e) {} finally { loading.value = false }
}
const handleHire = async (row) => { await ElMessageBox.confirm('确定录用该学生？'); await hireApplication(row.id); ElMessage.success('已录用'); loadApplications() }
const handleReject = async (row) => { await ElMessageBox.confirm('确定拒绝？', '确认', { type: 'warning' }); await rejectApplication(row.id); ElMessage.success('已拒绝'); loadApplications() }
const handleComplete = async (row) => { await ElMessageBox.confirm('标记已完成？'); await completeApplication(row.id); ElMessage.success('已标记完成'); loadApplications() }
const handleBreak = async (row) => { await ElMessageBox.confirm('标记违约？学生违约次数+1，达到3次自动拉黑。', '标记违约', { type: 'warning' }); await markBreak(row.id); ElMessage.success('已标记违约'); loadApplications() }
onMounted(loadApplications)
</script>

<style scoped>
.page { max-width: 1200px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 24px; }
.status-tag { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: var(--radius-full); }
.status-1 { background: var(--color-surface); color: var(--color-slate); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.status-4 { background: var(--tint-sky); color: #0761d1; }
.status-5 { background: var(--tint-peach); color: #793400; }
.empty { text-align: center; padding: 40px 0; color: var(--color-steel); }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
