<template>
  <div class="page">
    <div class="page-header">
      <h1>浏览兼职</h1>
      <div class="search-box">
        <SvgIcon name="search" :size="16" />
        <input v-model="keyword" placeholder="搜索岗位关键词..." @keyup.enter="loadJobs" />
      </div>
    </div>

    <div class="job-grid">
      <div v-for="(job, i) in jobs" :key="job.id" class="job-card" :class="tintClass(i)">
        <div class="card-top">
          <h3>{{ job.title }}</h3>
          <span class="salary-tag">{{ job.salary || '面议' }}</span>
        </div>
        <p class="card-desc">{{ job.description }}</p>
        <div class="card-meta">
          <span><SvgIcon name="location" :size="14" /> {{ job.location || '未填写' }}</span>
          <span><SvgIcon name="clock" :size="14" /> {{ formatDate(job.createTime) }}</span>
        </div>
        <div class="card-actions">
          <el-button type="primary" size="small" @click="handleApply(job)">立即报名</el-button>
          <el-button size="small" @click="showDetail(job)">查看详情</el-button>
        </div>
      </div>
    </div>

    <div v-if="jobs.length === 0 && !loading" class="empty-state">
      <div class="empty-icon">📋</div>
      <p>暂无岗位信息</p>
    </div>

    <div class="pagination" v-if="total > 0">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="pageSize"
                     v-model:current-page="currentPage" @current-change="loadJobs" />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="currentJob?.title" width="560px">
      <template v-if="currentJob">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="薪资">{{ currentJob.salary || '面议' }}</el-descriptions-item>
          <el-descriptions-item label="工作地点">
            {{ currentJob.location || '未填写' }}
            <el-button
              v-if="currentJob.latitude && currentJob.longitude"
              type="primary"
              link
              size="small"
              style="margin-left: 8px"
              @click="mapVisible = true"
            >
              在地图上显示
            </el-button>
          </el-descriptions-item>
          <el-descriptions-item label="岗位描述">{{ currentJob.description }}</el-descriptions-item>
          <el-descriptions-item label="任职要求">{{ currentJob.requirements || '无特殊要求' }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>

    <!-- 地图弹窗 -->
    <el-dialog v-model="mapVisible" title="工作地点" width="640px" destroy-on-close>
      <MapView
        v-if="currentJob?.latitude && currentJob?.longitude"
        :latitude="currentJob.latitude"
        :longitude="currentJob.longitude"
        :address="currentJob.location"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getJobList } from '../../api/job'
import { applyJob } from '../../api/application'
import { formatDate } from '../../utils/format'
import MapView from '../../components/MapView.vue'

const jobs = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const loading = ref(false)
const detailVisible = ref(false)
const currentJob = ref(null)
const mapVisible = ref(false)

const tintColors = ['', 'tint-peach', 'tint-mint', 'tint-sky', 'tint-lavender', 'tint-yellow', 'tint-rose']
const tintClass = (i) => tintColors[i % tintColors.length]

const loadJobs = async () => {
  loading.value = true
  try {
    const res = await getJobList({ page: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined })
    jobs.value = res.data.records
    total.value = res.data.total
  } catch (e) {} finally { loading.value = false }
}

const handleApply = async (job) => {
  try {
    await ElMessageBox.confirm(`确定报名「${job.title}」吗？`, '确认报名', { confirmButtonText: '确定', cancelButtonText: '取消' })
    await applyJob(job.id)
    ElMessage.success('报名成功，等待商家确认')
  } catch (e) {}
}

const showDetail = (job) => { currentJob.value = job; detailVisible.value = true }

onMounted(loadJobs)
</script>

<style scoped>
.page { max-width: 1200px; }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-ink);
  letter-spacing: -0.5px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
  background: var(--color-canvas);
  border: 1px solid var(--color-hairline-strong);
  border-radius: var(--radius-md);
  padding: 8px 14px;
  width: 280px;
  color: var(--color-steel);
}
.search-box input {
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  color: var(--color-ink);
  width: 100%;
  font-family: inherit;
}
.search-box input::placeholder { color: var(--color-muted); }

.job-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 16px;
}

.job-card {
  background: var(--color-canvas);
  border: 1px solid var(--color-hairline);
  border-radius: var(--radius-lg);
  padding: 22px;
  transition: box-shadow 0.2s, transform 0.15s;
}
.job-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

/* 彩色卡片变体 */
.job-card.tint-peach { background: var(--tint-peach); border-color: transparent; }
.job-card.tint-mint { background: var(--tint-mint); border-color: transparent; }
.job-card.tint-sky { background: var(--tint-sky); border-color: transparent; }
.job-card.tint-lavender { background: var(--tint-lavender); border-color: transparent; }
.job-card.tint-yellow { background: var(--tint-yellow); border-color: transparent; }
.job-card.tint-rose { background: var(--tint-rose); border-color: transparent; }

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}
.card-top h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-ink);
}

.salary-tag {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  background: var(--color-success);
  padding: 3px 10px;
  border-radius: var(--radius-full);
  white-space: nowrap;
}

.card-desc {
  font-size: 14px;
  color: var(--color-slate);
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--color-stone);
  margin-bottom: 14px;
}
.card-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-actions { display: flex; gap: 8px; }

.empty-state {
  text-align: center;
  padding: 60px 0;
  color: var(--color-steel);
}
.empty-icon { font-size: 48px; margin-bottom: 12px; }

.pagination { margin-top: 24px; display: flex; justify-content: center; }
</style>
