<template>
  <div class="page">
    <h1 class="page-title">用户管理</h1>
    <div class="card">
      <el-table :data="users" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="110" />
        <el-table-column prop="role" label="角色" width="80">
          <template #default="{ row }">
            <span class="role-tag" :class="'role-' + row.role">{{ roleText(row.role) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="110" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="status" label="状态" width="70">
          <template #default="{ row }">
            <span class="status-dot" :class="row.status === 1 ? 'dot-green' : 'dot-red'"></span>
            {{ row.status === 1 ? '正常' : '禁用' }}
          </template>
        </el-table-column>
        <el-table-column prop="breakCount" label="违约" width="70" />
        <el-table-column prop="approveStatus" label="审核" width="90">
          <template #default="{ row }">
            <template v-if="row.role === 'business'">
              <span class="status-tag" :class="'status-' + row.approveStatus">{{ { 1: '待审核', 2: '已通过', 3: '已拒绝' }[row.approveStatus] }}</span>
            </template>
            <span v-else style="color:var(--color-muted)">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.role !== 'admin'" size="small" :type="row.status === 1 ? 'danger' : 'success'" @click="handleToggle(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination" v-if="total > 0">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadUsers" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, toggleUserStatus } from '../../api/admin'
import { formatDate } from '../../utils/format'

const users = ref([]); const total = ref(0); const currentPage = ref(1); const pageSize = ref(10); const loading = ref(false)
const roleText = (r) => ({ student: '学生', business: '商家', admin: '管理员' }[r] || r)

const loadUsers = async () => { loading.value = true; try { const res = await getUserList({ page: currentPage.value, size: pageSize.value }); users.value = res.data.records; total.value = res.data.total } catch (e) {} finally { loading.value = false } }
const handleToggle = async (row) => { const action = row.status === 1 ? '禁用' : '启用'; await ElMessageBox.confirm(`确定${action}用户「${row.username}」？`, `确认${action}`, { type: 'warning' }); await toggleUserStatus(row.id); ElMessage.success(`已${action}`); loadUsers() }
onMounted(loadUsers)
</script>

<style scoped>
.page { max-width: 1200px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 20px; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 24px; }
.role-tag { font-size: 12px; font-weight: 600; padding: 2px 8px; border-radius: var(--radius-full); }
.role-student { background: var(--tint-sky); color: #0761d1; }
.role-business { background: var(--tint-peach); color: #793400; }
.role-admin { background: var(--tint-lavender); color: #391c57; }
.status-tag { font-size: 12px; font-weight: 600; padding: 2px 8px; border-radius: var(--radius-full); }
.status-1 { background: var(--color-surface); color: var(--color-slate); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.status-dot { display: inline-block; width: 6px; height: 6px; border-radius: 50%; margin-right: 4px; vertical-align: middle; }
.dot-green { background: var(--color-success); }
.dot-red { background: var(--color-error); }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
