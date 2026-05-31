<template>
  <div class="page">
    <h1 class="page-title">岗位审核</h1>
    <div class="card">
      <el-table :data="jobs" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="businessId" label="商家ID" width="80" />
        <el-table-column prop="title" label="岗位标题" min-width="140" />
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="salary" label="薪资" width="110">
          <template #default="{ row }">{{ row.salary || '面议' }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="140" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提交时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="handleAudit(row, 2)">通过</el-button>
            <el-button size="small" type="danger" @click="handleAudit(row, 3)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="jobs.length === 0 && !loading" class="empty"><p>✅ 暂无待审核岗位</p></div>
      <div class="pagination" v-if="total > 0">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadJobs" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="审核岗位" width="420px">
      <el-form label-width="70px">
        <el-form-item label="岗位"><span>{{ auditTarget?.title }}</span></el-form-item>
        <el-form-item label="结果">
          <span class="status-tag" :class="auditStatus === 2 ? 'status-2' : 'status-3'">{{ auditStatus === 2 ? '通过' : '拒绝' }}</span>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="auditRemark" type="textarea" :rows="3" placeholder="可选填审核意见" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAudit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingJobs, auditJob } from '../../api/admin'
import { formatDate } from '../../utils/format'

const jobs = ref([]); const total = ref(0); const currentPage = ref(1); const pageSize = ref(10); const loading = ref(false)
const dialogVisible = ref(false); const auditTarget = ref(null); const auditStatus = ref(2); const auditRemark = ref(''); const submitting = ref(false)

const loadJobs = async () => { loading.value = true; try { const res = await getPendingJobs({ page: currentPage.value, size: pageSize.value }); jobs.value = res.data.records; total.value = res.data.total } catch (e) {} finally { loading.value = false } }
const handleAudit = (row, status) => { auditTarget.value = row; auditStatus.value = status; auditRemark.value = ''; dialogVisible.value = true }
const submitAudit = async () => { submitting.value = true; try { await auditJob({ id: auditTarget.value.id, status: auditStatus.value, remark: auditRemark.value }); ElMessage.success(auditStatus.value === 2 ? '已通过' : '已拒绝'); dialogVisible.value = false; loadJobs() } catch (e) {} finally { submitting.value = false } }
onMounted(loadJobs)
</script>

<style scoped>
.page { max-width: 1200px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 20px; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 24px; }
.status-tag { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: var(--radius-full); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.empty { text-align: center; padding: 40px 0; color: var(--color-steel); }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
