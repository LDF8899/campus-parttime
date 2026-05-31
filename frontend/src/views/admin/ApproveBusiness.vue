<template>
  <div class="page">
    <h1 class="page-title">商家审核</h1>
    <div class="card">
      <el-table :data="businesses" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" width="170" />
        <el-table-column prop="createTime" label="注册时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="handleApprove(row, 2)">通过</el-button>
            <el-button size="small" type="danger" @click="handleApprove(row, 3)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="businesses.length === 0 && !loading" class="empty"><p>✅ 暂无待审核商家</p></div>
      <div class="pagination" v-if="total > 0">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadBusinesses" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingBusinesses, approveBusiness } from '../../api/admin'
import { formatDate } from '../../utils/format'

const businesses = ref([]); const total = ref(0); const currentPage = ref(1); const pageSize = ref(10); const loading = ref(false)

const loadBusinesses = async () => { loading.value = true; try { const res = await getPendingBusinesses({ page: currentPage.value, size: pageSize.value }); businesses.value = res.data.records; total.value = res.data.total } catch (e) {} finally { loading.value = false } }
const handleApprove = async (row, status) => { const action = status === 2 ? '通过' : '拒绝'; await ElMessageBox.confirm(`确定${action}商家「${row.realName || row.username}」？`, `确认${action}`); await approveBusiness({ id: row.id, status }); ElMessage.success(`已${action}`); loadBusinesses() }
onMounted(loadBusinesses)
</script>

<style scoped>
.page { max-width: 1200px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 20px; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 24px; }
.empty { text-align: center; padding: 40px 0; color: var(--color-steel); }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
