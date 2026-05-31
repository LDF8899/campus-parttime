<template>
  <div class="page">
    <h1 class="page-title">个人中心</h1>

    <div class="profile-grid">
      <!-- 个人信息卡片 -->
      <div class="card profile-card">
        <div class="avatar-section">
          <div class="avatar">{{ (info.realName || info.username || '?')[0] }}</div>
          <h2>{{ info.realName || info.username }}</h2>
          <span class="role-badge">学生</span>
        </div>
        <div class="info-list">
          <div class="info-row"><span class="label">用户名</span><span>{{ info.username }}</span></div>
          <div class="info-row"><span class="label">手机号</span><span>{{ info.phone || '未填写' }}</span></div>
          <div class="info-row"><span class="label">邮箱</span><span>{{ info.email || '未填写' }}</span></div>
        </div>
        <div v-if="info.isBlacklisted" class="blacklist-alert">
          ⚠️ 因违约已被拉黑至 {{ info.blacklistEndTime?.substring(0, 10) }}
        </div>
        <div v-else-if="info.breakCount > 0" class="break-warning">
          违约次数：{{ info.breakCount }} / 3
        </div>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-area">
        <div class="stat-grid">
          <div class="stat-card" v-for="s in statItems" :key="s.label">
            <div class="stat-num" :style="{ color: s.color }">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>

        <!-- 最近报名 -->
        <div class="card">
          <h3 class="section-title">最近报名</h3>
          <div v-if="recentApps.length === 0" class="empty-mini">暂无报名记录</div>
          <div v-for="app in recentApps" :key="app.id" class="recent-item">
            <div class="recent-left">
              <span class="recent-id">#{{ app.jobId }}</span>
              <span class="recent-time">{{ formatDate(app.applyTime, 16) }}</span>
            </div>
            <span class="status-tag" :class="'status-' + app.status">{{ statusText(app.status) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getStudentStats } from '../../api/stats'
import { formatDate } from '../../utils/format'

const info = ref({})
const recentApps = ref([])

const statusText = (s) => ({ 1: '待确认', 2: '已录用', 3: '已拒绝', 4: '已完成', 5: '违约' }[s] || '未知')

const statItems = computed(() => {
  const st = info.value.stats || {}
  return [
    { label: '总报名', value: st.total || 0, color: 'var(--color-ink)' },
    { label: '待确认', value: st.pending || 0, color: 'var(--color-slate)' },
    { label: '已录用', value: st.hired || 0, color: 'var(--color-success)' },
    { label: '已完成', value: st.completed || 0, color: 'var(--color-link)' },
    { label: '已拒绝', value: st.rejected || 0, color: 'var(--color-error)' },
    { label: '违约', value: st.break || 0, color: 'var(--color-warning)' },
  ]
})

onMounted(async () => {
  try {
    const res = await getStudentStats()
    info.value = res.data
    recentApps.value = res.data.recentApplications || []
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
.avatar { width: 64px; height: 64px; border-radius: var(--radius-full); background: var(--color-primary-light); color: var(--color-primary); display: flex; align-items: center; justify-content: center; font-size: 28px; font-weight: 700; margin: 0 auto 12px; }
.avatar-section h2 { font-size: 20px; font-weight: 600; color: var(--color-ink); }
.role-badge { font-size: 12px; font-weight: 600; background: var(--tint-sky); color: #0761d1; padding: 3px 12px; border-radius: var(--radius-full); display: inline-block; margin-top: 6px; }

.info-list { text-align: left; }
.info-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid var(--color-hairline-soft); font-size: 14px; }
.info-row:last-child { border-bottom: none; }
.label { color: var(--color-stone); }

.blacklist-alert { margin-top: 16px; padding: 12px; background: #fde0e0; color: #9e1b1b; border-radius: var(--radius-md); font-size: 13px; font-weight: 500; }
.break-warning { margin-top: 16px; padding: 12px; background: var(--tint-peach); color: #793400; border-radius: var(--radius-md); font-size: 13px; font-weight: 500; }

.stats-area { display: flex; flex-direction: column; gap: 20px; }

.stat-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.stat-card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 20px; text-align: center; }
.stat-num { font-size: 28px; font-weight: 700; }
.stat-label { font-size: 13px; color: var(--color-stone); margin-top: 4px; }

.section-title { font-size: 16px; font-weight: 600; color: var(--color-ink); margin-bottom: 14px; }
.empty-mini { text-align: center; padding: 24px 0; color: var(--color-muted); font-size: 14px; }

.recent-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid var(--color-hairline-soft); }
.recent-item:last-child { border-bottom: none; }
.recent-left { display: flex; gap: 12px; align-items: center; }
.recent-id { font-size: 13px; font-weight: 600; color: var(--color-primary); }
.recent-time { font-size: 13px; color: var(--color-stone); }

.status-tag { font-size: 12px; font-weight: 600; padding: 3px 10px; border-radius: var(--radius-full); }
.status-1 { background: var(--color-surface); color: var(--color-slate); }
.status-2 { background: var(--tint-mint); color: #1a6e2a; }
.status-3 { background: #fde0e0; color: #9e1b1b; }
.status-4 { background: var(--tint-sky); color: #0761d1; }
.status-5 { background: var(--tint-peach); color: #793400; }
</style>
