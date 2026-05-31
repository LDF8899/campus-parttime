<template>
  <div class="page">
    <h1 class="page-title">我发布的岗位</h1>
    <div class="card">
      <el-table :data="jobs" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="岗位标题" min-width="160" />
        <el-table-column prop="salary" label="薪资" width="120">
          <template #default="{ row }">{{ row.salary || '面议' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <span class="status-tag" :class="'status-' + row.status">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewApplications(row)" :disabled="row.status !== 2">查看报名</el-button>
            <el-button size="small" type="warning" @click="handleOffline(row)" :disabled="row.status === 4">下架</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="jobs.length === 0 && !loading" class="empty"><p>📋 暂未发布岗位</p></div>
      <div class="pagination" v-if="total > 0">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadJobs" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyJobs, offlineJob } from '../../api/job'
import { formatDate } from '../../utils/format'

const router = useRouter()
const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const statusText = (s) => ({ 1: '待审核', 2: '已通过', 3: '已拒绝', 4: '已下架' }[s] || '未知')

const loadJobs = async () => {
  loading.value = true
  try { const res = await getMyJobs({ page: currentPage.value, size: pageSize.value }); jobs.value = res.data.records; total.value = res.data.total } catch (e) {} finally { loading.value = false }
}
const viewApplications = (job) => { router.push(`/business/applications/${job.id}`) }
const handleOffline = async (job) => {
  try { await ElMessageBox.confirm(`确定下架「${job.title}」吗？`, '确认下架', { type: 'warning' }); await offlineJob(job.id); ElMessage.success('已下架'); loadJobs() } catch (e) {}
}
onMounted(loadJobs)
</script>

<style scoped>
.page { max-width: 1200px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 20px; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 24px; }
.status-tag { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: var(--radius-full); }
.status-1 { background: var(--color-surface); color: var(--color-slate); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.status-4 { background: var(--tint-peach); color: #793400; }
.empty { text-align: center; padding: 40px 0; color: var(--color-steel); }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
