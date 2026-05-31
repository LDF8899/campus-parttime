<template>
  <div class="page">
    <h1 class="page-title">商家中心</h1>

    <div class="profile-grid">
      <!-- 信息卡片 -->
      <div class="card profile-card">
        <div class="avatar-section">
          <div class="avatar">🏪</div>
          <h2>{{ info.realName || info.username }}</h2>
          <span class="role-badge" :class="info.approveStatus === 2 ? 'badge-ok' : 'badge-wait'">
            {{ { 1: '待审核', 2: '已认证', 3: '审核未通过' }[info.approveStatus] || '未知' }}
          </span>
        </div>
        <div class="info-list">
          <div class="info-row"><span class="label">用户名</span><span>{{ info.username }}</span></div>
          <div class="info-row"><span class="label">手机号</span><span>{{ info.phone || '未填写' }}</span></div>
          <div class="info-row"><span class="label">邮箱</span><span>{{ info.email || '未填写' }}</span></div>
        </div>
      </div>

      <div class="stats-area">
        <!-- 岗位统计 -->
        <div class="card">
          <h3 class="section-title">岗位数据</h3>
          <div class="stat-grid">
            <div class="stat-card" v-for="s in jobStatItems" :key="s.label">
              <div class="stat-num" :style="{ color: s.color }">{{ s.value }}</div>
              <div class="stat-label">{{ s.label }}</div>
            </div>
          </div>
        </div>

        <!-- 报名统计 -->
        <div class="card">
          <h3 class="section-title">报名数据</h3>
          <div class="stat-grid">
            <div class="stat-card" v-for="s in appStatItems" :key="s.label">
              <div class="stat-num" :style="{ color: s.color }">{{ s.value }}</div>
              <div class="stat-label">{{ s.label }}</div>
            </div>
          </div>
        </div>

        <!-- 最近岗位 -->
        <div class="card">
          <h3 class="section-title">最近发布的岗位</h3>
          <div v-if="recentJobs.length === 0" class="empty-mini">暂未发布岗位</div>
          <div v-for="job in recentJobs" :key="job.id" class="recent-item">
            <div class="recent-left">
              <span class="recent-title">{{ job.title }}</span>
              <span class="recent-salary">{{ job.salary || '面议' }}</span>
            </div>
            <span class="status-tag" :class="'status-' + job.status">{{ jobStatusText(job.status) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getBusinessStats } from '../../api/stats'

const info = ref({})
const recentJobs = ref([])

const jobStatusText = (s) => ({ 1: '待审核', 2: '已通过', 3: '已拒绝', 4: '已下架' }[s] || '未知')

const jobStatItems = computed(() => {
  const st = info.value.jobStats || {}
  return [
    { label: '总岗位', value: st.total || 0, color: 'var(--color-ink)' },
    { label: '已通过', value: st.approved || 0, color: 'var(--color-success)' },
    { label: '待审核', value: st.pending || 0, color: 'var(--color-warning)' },
    { label: '已拒绝', value: st.rejected || 0, color: 'var(--color-error)' },
    { label: '已下架', value: st.offline || 0, color: 'var(--color-stone)' },
  ]
})

const appStatItems = computed(() => {
  const st = info.value.appStats || {}
  return [
    { label: '总报名', value: st.total || 0, color: 'var(--color-ink)' },
    { label: '待确认', value: st.pending || 0, color: 'var(--color-warning)' },
    { label: '已录用', value: st.hired || 0, color: 'var(--color-success)' },
    { label: '已完成', value: st.completed || 0, color: 'var(--color-link)' },
  ]
})

onMounted(async () => {
  try {
    const res = await getBusinessStats()
    info.value = res.data
    recentJobs.value = res.data.recentJobs || []
  } catch (e) {}
})
</script>

<style scoped>
.page { max-width: 1000px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 24px; }

.profile-grid { display: grid; grid-template-columns: 300px 1fr; gap: 20px; }
@media (max-width: 800px) { .profile-grid { grid-template-columns: 1fr; } }

.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 24px; }

.profile-card { text-align: center; }
.avatar-section { margin-bottom: 20px; }
.avatar { width: 64px; height: 64px; border-radius: var(--radius-full); background: var(--tint-peach); display: flex; align-items: center; justify-content: center; font-size: 28px; margin: 0 auto 12px; }
.avatar-section h2 { font-size: 20px; font-weight: 600; color: var(--color-ink); }
.role-badge { font-size: 12px; font-weight: 600; padding: 3px 12px; border-radius: var(--radius-full); display: inline-block; margin-top: 6px; }
.badge-ok { background: var(--tint-mint); color: #1a6e2a; }
.badge-wait { background: var(--tint-peach); color: #793400; }

.info-list { text-align: left; }
.info-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid var(--color-hairline-soft); font-size: 14px; }
.info-row:last-child { border-bottom: none; }
.label { color: var(--color-stone); }

.stats-area { display: flex; flex-direction: column; gap: 20px; }

.stat-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(80px, 1fr)); gap: 12px; }
.stat-card { text-align: center; padding: 16px 8px; background: var(--color-surface); border-radius: var(--radius-md); }
.stat-num { font-size: 24px; font-weight: 700; }
.stat-label { font-size: 12px; color: var(--color-stone); margin-top: 2px; }

.section-title { font-size: 16px; font-weight: 600; color: var(--color-ink); margin-bottom: 14px; }
.empty-mini { text-align: center; padding: 24px 0; color: var(--color-muted); font-size: 14px; }

.recent-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid var(--color-hairline-soft); }
.recent-item:last-child { border-bottom: none; }
.recent-left { display: flex; flex-direction: column; gap: 2px; }
.recent-title { font-size: 14px; font-weight: 500; color: var(--color-ink); }
.recent-salary { font-size: 12px; color: var(--color-stone); }

.status-tag { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: var(--radius-full); }
.status-1 { background: var(--color-surface); color: var(--color-slate); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.status-4 { background: var(--tint-peach); color: #793400; }
</style>
