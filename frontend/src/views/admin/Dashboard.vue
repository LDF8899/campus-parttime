<template>
  <div class="page">
    <h1 class="page-title">数据仪表盘</h1>

    <!-- 今日概览 -->
    <div class="section-label">今日概览</div>
    <div class="highlight-grid">
      <div class="highlight-card card-peach">
        <div class="hl-num">{{ today.newUsers }}</div>
        <div class="hl-label">新注册用户</div>
      </div>
      <div class="highlight-card card-mint">
        <div class="hl-num">{{ today.newJobs }}</div>
        <div class="hl-label">新发布岗位</div>
      </div>
      <div class="highlight-card card-sky">
        <div class="hl-num">{{ today.newApps }}</div>
        <div class="hl-label">新报名申请</div>
      </div>
    </div>

    <!-- 核心数据 -->
    <div class="section-label">核心数据</div>
    <div class="core-grid">
      <!-- 用户 -->
      <div class="card">
        <h3 class="card-title"><SvgIcon name="users" :size="18" /> 用户</h3>
        <div class="data-list">
          <div class="data-row"><span>总用户</span><strong>{{ userStats.total }}</strong></div>
          <div class="data-row"><span>学生</span><strong>{{ userStats.students }}</strong></div>
          <div class="data-row"><span>商家</span><strong>{{ userStats.businesses }}</strong></div>
          <div class="data-row warn"><span>待审核商家</span><strong>{{ userStats.pendingBusiness }}</strong></div>
          <div class="data-row danger"><span>已拉黑</span><strong>{{ userStats.blacklisted }}</strong></div>
        </div>
      </div>

      <!-- 岗位 -->
      <div class="card">
        <h3 class="card-title"><SvgIcon name="briefcase" :size="18" /> 岗位</h3>
        <div class="data-list">
          <div class="data-row"><span>总岗位</span><strong>{{ jobStats.total }}</strong></div>
          <div class="data-row success"><span>已通过</span><strong>{{ jobStats.approved }}</strong></div>
          <div class="data-row warn"><span>待审核</span><strong>{{ jobStats.pending }}</strong></div>
          <div class="data-row danger"><span>已拒绝</span><strong>{{ jobStats.rejected }}</strong></div>
        </div>
      </div>

      <!-- 报名 -->
      <div class="card">
        <h3 class="card-title"><SvgIcon name="document" :size="18" /> 报名</h3>
        <div class="data-list">
          <div class="data-row"><span>总报名</span><strong>{{ appStats.total }}</strong></div>
          <div class="data-row warn"><span>待确认</span><strong>{{ appStats.pending }}</strong></div>
          <div class="data-row success"><span>已录用</span><strong>{{ appStats.hired }}</strong></div>
          <div class="data-row"><span>已完成</span><strong>{{ appStats.completed }}</strong></div>
          <div class="data-row danger"><span>违约</span><strong>{{ appStats.break }}</strong></div>
        </div>
      </div>

      <!-- 评价 -->
      <div class="card">
        <h3 class="card-title"><SvgIcon name="monitor" :size="18" /> 其他</h3>
        <div class="data-list">
          <div class="data-row"><span>总评价</span><strong>{{ evalStats.total }}</strong></div>
          <div class="data-row"><span>完成率</span><strong>{{ completionRate }}%</strong></div>
          <div class="data-row"><span>违约率</span><strong>{{ breakRate }}%</strong></div>
        </div>
      </div>
    </div>

    <!-- 最近动态 -->
    <div class="section-label">最近动态</div>
    <div class="recent-grid">
      <div class="card">
        <h3 class="card-title">最近注册用户</h3>
        <div v-for="u in recentUsers" :key="u.id" class="recent-item">
          <div class="recent-avatar">{{ (u.realName || u.username || '?')[0] }}</div>
          <div class="recent-info">
            <span class="recent-name">{{ u.realName || u.username }}</span>
            <span class="recent-meta">{{ roleText(u.role) }} · {{ formatDate(u.createTime, 16) }}</span>
          </div>
          <span class="role-tag" :class="'role-' + u.role">{{ roleText(u.role) }}</span>
        </div>
        <div v-if="recentUsers.length === 0" class="empty-mini">暂无</div>
      </div>
      <div class="card">
        <h3 class="card-title">最近发布岗位</h3>
        <div v-for="j in recentJobs" :key="j.id" class="recent-item">
          <div class="recent-info">
            <span class="recent-name">{{ j.title }}</span>
            <span class="recent-meta">{{ j.salary || '面议' }} · {{ formatDate(j.createTime, 16) }}</span>
          </div>
          <span class="status-tag" :class="'status-' + j.status">{{ jobStatusText(j.status) }}</span>
        </div>
        <div v-if="recentJobs.length === 0" class="empty-mini">暂无</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAdminStats } from '../../api/stats'
import { formatDate } from '../../utils/format'

const userStats = ref({})
const jobStats = ref({})
const appStats = ref({})
const evalStats = ref({})
const today = ref({})
const recentUsers = ref([])
const recentJobs = ref([])

const roleText = (r) => ({ student: '学生', business: '商家', admin: '管理员' }[r] || r)
const jobStatusText = (s) => ({ 1: '待审核', 2: '已通过', 3: '已拒绝', 4: '已下架' }[s] || '未知')

const completionRate = computed(() => {
  const total = appStats.value.total || 0
  const completed = appStats.value.completed || 0
  return total > 0 ? Math.round(completed / total * 100) : 0
})
const breakRate = computed(() => {
  const total = appStats.value.total || 0
  const brk = appStats.value.break || 0
  return total > 0 ? Math.round(brk / total * 100) : 0
})

onMounted(async () => {
  try {
    const res = await getAdminStats()
    const d = res.data
    userStats.value = d.userStats || {}
    jobStats.value = d.jobStats || {}
    appStats.value = d.appStats || {}
    evalStats.value = d.evalStats || {}
    today.value = d.todayStats || {}
    recentUsers.value = d.recentUsers || []
    recentJobs.value = d.recentJobs || []
  } catch (e) {}
})
</script>

<style scoped>
.page { max-width: 1200px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 8px; }
.section-label { font-size: 13px; font-weight: 600; color: var(--color-stone); text-transform: uppercase; letter-spacing: 0.5px; margin: 24px 0 12px; }

/* 今日高亮 */
.highlight-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; margin-bottom: 8px; }
.highlight-card { padding: 22px; border-radius: var(--radius-lg); text-align: center; }
.card-peach { background: var(--tint-peach); }
.card-mint { background: var(--tint-mint); }
.card-sky { background: var(--tint-sky); }
.hl-num { font-size: 36px; font-weight: 700; color: var(--color-ink); }
.hl-label { font-size: 14px; color: var(--color-slate); margin-top: 4px; }

/* 核心数据 */
.core-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; }
@media (max-width: 900px) { .core-grid { grid-template-columns: repeat(2, 1fr); } }

.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 22px; }
.card-title { font-size: 15px; font-weight: 600; color: var(--color-ink); margin-bottom: 16px; display: flex; align-items: center; gap: 8px; }

.data-list { display: flex; flex-direction: column; gap: 8px; }
.data-row { display: flex; justify-content: space-between; align-items: center; font-size: 14px; color: var(--color-slate); padding: 6px 0; border-bottom: 1px solid var(--color-hairline-soft); }
.data-row:last-child { border-bottom: none; }
.data-row strong { font-size: 18px; font-weight: 700; color: var(--color-ink); }
.data-row.success strong { color: var(--color-success); }
.data-row.warn strong { color: var(--color-warning); }
.data-row.danger strong { color: var(--color-error); }

/* 最近动态 */
.recent-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
@media (max-width: 800px) { .recent-grid { grid-template-columns: 1fr; } }

.recent-item { display: flex; align-items: center; gap: 10px; padding: 10px 0; border-bottom: 1px solid var(--color-hairline-soft); }
.recent-item:last-child { border-bottom: none; }
.recent-avatar { width: 32px; height: 32px; border-radius: var(--radius-full); background: var(--color-primary-light); color: var(--color-primary); display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 600; flex-shrink: 0; }
.recent-info { flex: 1; display: flex; flex-direction: column; gap: 1px; min-width: 0; }
.recent-name { font-size: 14px; font-weight: 500; color: var(--color-ink); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.recent-meta { font-size: 12px; color: var(--color-stone); }

.role-tag { font-size: 11px; font-weight: 600; padding: 2px 8px; border-radius: var(--radius-full); }
.role-student { background: var(--tint-sky); color: #0761d1; }
.role-business { background: var(--tint-peach); color: #793400; }
.role-admin { background: var(--tint-lavender); color: #391c57; }

.status-tag { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: var(--radius-full); }
.status-1 { background: var(--color-surface); color: var(--color-slate); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.status-4 { background: var(--tint-peach); color: #793400; }

.empty-mini { text-align: center; padding: 24px 0; color: var(--color-muted); font-size: 14px; }
</style>
