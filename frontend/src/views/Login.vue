<template>
  <div class="magazine-page">
    <!-- Fixed background image -->
    <div class="bg-fixed"></div>

    <!-- Scroll progress indicator -->
    <div class="scroll-progress" :style="{ width: scrollProgress + '%' }"></div>

    <!-- Navigation hint -->
    <div class="scroll-hint" :class="{ hidden: scrollY > 200 }">
      <span class="hint-text">向下滚动探索</span>
      <div class="hint-arrow">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
          <path d="M12 4v16m0 0l-6-6m6 6l6-6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
    </div>

    <!-- Section 1: Hero -->
    <section class="section section-hero">
      <div class="section-inner" :style="{ opacity: heroOpacity, transform: `translateY(${heroTranslate}px)` }">
        <div class="hero-tag">CAMPUS PART-TIME</div>
        <h1 class="hero-title">
          <span class="line">连接校园</span>
          <span class="line">与机遇</span>
        </h1>
        <p class="hero-sub">安全、便捷、可信赖的校园兼职平台</p>
        <div class="hero-divider"></div>
      </div>
    </section>

    <!-- Section 2: Stats -->
    <section class="section section-stats">
      <div class="section-inner" :class="{ visible: visibleSections.stats }">
        <div class="section-label">平台数据</div>
        <div class="stats-grid">
          <div class="stat-item" v-for="(stat, i) in stats" :key="i"
               :style="{ transitionDelay: i * 120 + 'ms' }"
               :class="{ visible: visibleSections.stats }">
            <div class="stat-number">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- Section 3: Features -->
    <section class="section section-features">
      <div class="section-inner" :class="{ visible: visibleSections.features }">
        <div class="section-label">核心优势</div>
        <div class="features-list">
          <div class="feature-card" v-for="(feat, i) in features" :key="i"
               :style="{ transitionDelay: i * 150 + 'ms' }"
               :class="{ visible: visibleSections.features }">
            <div class="feature-icon">{{ feat.icon }}</div>
            <div class="feature-content">
              <h3>{{ feat.title }}</h3>
              <p>{{ feat.desc }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Section 4: Roles -->
    <section class="section section-roles">
      <div class="section-inner" :class="{ visible: visibleSections.roles }">
        <div class="section-label">多重身份</div>
        <div class="roles-row">
          <div class="role-card" v-for="(role, i) in roles" :key="i"
               :style="{ transitionDelay: i * 150 + 'ms' }"
               :class="{ visible: visibleSections.roles }">
            <div class="role-icon">{{ role.icon }}</div>
            <h3>{{ role.title }}</h3>
            <p>{{ role.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Section 5: Login -->
    <section class="section section-login">
      <div class="section-inner" :class="{ visible: visibleSections.login }">
        <div class="login-glass">
          <div class="glass-header">
            <div class="glass-logo">&#x1F393;</div>
            <h2>欢迎回来</h2>
            <p>登录你的校园兼职账户</p>
          </div>

          <el-form :model="form" :rules="rules" ref="formRef" label-width="0" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="请输入密码"
                        size="large" show-password @keyup.enter="handleLogin" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" class="login-btn"
                         :loading="loading" @click="handleLogin">
                登 录
              </el-button>
            </el-form-item>
          </el-form>

          <div class="login-footer">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { nextTick } from 'vue'
import { login } from '../api/user'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await login(form)
    userStore.setLoginInfo(res.data)
    ElMessage.success('登录成功')
    await nextTick()
    const role = res.data.role
    const target = role === 'admin' ? '/admin' : role === 'business' ? '/business' : '/student'
    await router.push(target)
  } catch (e) {} finally { loading.value = false }
}

// Scroll state
const scrollY = ref(0)
const scrollProgress = ref(0)
const visibleSections = reactive({
  stats: false,
  features: false,
  roles: false,
  login: false
})

const heroOpacity = computed(() => {
  return Math.max(0, 1 - scrollY.value / 600)
})
const heroTranslate = computed(() => {
  return scrollY.value * 0.3
})

// Data
const stats = [
  { value: '10,000+', label: '活跃用户' },
  { value: '5,000+', label: '岗位发布' },
  { value: '98%', label: '满意度' },
  { value: '24h', label: '极速响应' }
]

const features = [
  { icon: '🛡️', title: '企业认证', desc: '所有入驻企业均经过严格资质审核，确保岗位真实可靠' },
  { icon: '🤖', title: 'AI 安全检测', desc: '智能识别可疑岗位，为你的求职之路保驾护航' },
  { icon: '⚡', title: '极速匹配', desc: '基于技能与偏好的智能推荐，让好工作主动找到你' },
  { icon: '📊', title: '全程追踪', desc: '从投递到入职，每一步状态清晰可见' }
]

const roles = [
  { icon: '🎓', title: '学生', desc: '浏览岗位、投递简历、追踪进度，开启你的职业旅程' },
  { icon: '🏢', title: '企业', desc: '发布岗位、管理招聘、发现优秀校园人才' },
  { icon: '⚙️', title: '管理员', desc: '平台监管、资质审核、保障生态健康运行' }
]

// Intersection Observer for sections
let observers = []

function checkSectionVisibility() {
  const vh = window.innerHeight
  const sections = ['stats', 'features', 'roles', 'login']
  sections.forEach(key => {
    const el = document.querySelector(`.section-${key}`)
    if (el) {
      const rect = el.getBoundingClientRect()
      if (rect.top < vh * 0.75) {
        visibleSections[key] = true
      }
    }
  })
}

function onScroll() {
  scrollY.value = window.scrollY
  const docHeight = document.documentElement.scrollHeight - window.innerHeight
  scrollProgress.value = docHeight > 0 ? (scrollY.value / docHeight) * 100 : 0
  checkSectionVisibility()
}

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  checkSectionVisibility()
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
})
</script>

<style scoped>
.magazine-page {
  position: relative;
}

/* Fixed background */
.bg-fixed {
  position: fixed;
  inset: 0;
  z-index: -1;
  background: url('/111.png') center/cover no-repeat;
}


/* Scroll progress bar */
.scroll-progress {
  position: fixed;
  top: 0;
  left: 0;
  height: 3px;
  background: linear-gradient(90deg, #000, rgba(0,0,0,0.6));
  z-index: 100;
  transition: width 0.1s linear;
}

/* Scroll hint */
.scroll-hint {
  position: fixed;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 10;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  transition: opacity 0.6s ease;
}

.scroll-hint.hidden {
  opacity: 0;
  pointer-events: none;
}

.hint-text {
  color: #000;
  font-weight: 700;
  font-size: 13px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.hint-arrow {
  color: #000;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(8px); }
}

/* Sections base */
.section {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.section-inner {
  max-width: 1000px;
  width: 100%;
  padding: 60px 40px;
}

/* ---- Section 1: Hero ---- */
.section-hero .section-inner {
  text-align: center;
  transition: opacity 0.1s linear, transform 0.1s linear;
}

.hero-tag {
  display: inline-block;
  font-size: 11px;
  letter-spacing: 6px;
  color: #000;
  font-weight: 700;
  border: 1px solid rgba(0, 0, 0, 0.25);
  padding: 8px 20px;
  border-radius: 100px;
  margin-bottom: 40px;
}

.hero-title {
  font-size: clamp(48px, 8vw, 96px);
  font-weight: 700;
  color: #000;
  line-height: 1.1;
  margin: 0;
  letter-spacing: -2px;
}

.hero-title .line {
  display: block;
}

.hero-sub {
  font-size: 18px;
  color: #000;
  margin-top: 24px;
  font-weight: 700;
  letter-spacing: 1px;
}

.hero-divider {
  width: 48px;
  height: 1px;
  background: rgba(0, 0, 0, 0.35);
  margin: 40px auto 0;
}

/* ---- Section 2: Stats ---- */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  text-align: center;
}

.stat-item {
  padding: 40px 16px;
  border: 1px solid rgba(0, 0, 0, 0.12);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.06);
  backdrop-filter: blur(8px);
  opacity: 0;
  transform: translateY(30px);
  transition: opacity 0.6s ease, transform 0.6s ease;
}

.stat-item.visible {
  opacity: 1;
  transform: translateY(0);
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  color: #000;
  letter-spacing: -1px;
}

.stat-label {
  font-size: 13px;
  color: #000;
  font-weight: 700;
  margin-top: 8px;
  letter-spacing: 1px;
}

.section-label {
  font-size: 12px;
  letter-spacing: 4px;
  text-transform: uppercase;
  color: #000;
  font-weight: 700;
  margin-bottom: 40px;
  text-align: center;
}

/* ---- Section 3: Features ---- */
.features-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-card {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 28px 32px;
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(8px);
  opacity: 0;
  transform: translateX(-40px);
  transition: opacity 0.6s ease, transform 0.6s ease;
}

.feature-card.visible {
  opacity: 1;
  transform: translateX(0);
}

.feature-card:hover {
  background: rgba(255, 255, 255, 0.09);
  border-color: rgba(0, 0, 0, 0.18);
}

.feature-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.feature-content h3 {
  font-size: 17px;
  font-weight: 700;
  color: #000;
  margin: 0 0 6px;
}

.feature-content p {
  font-size: 14px;
  color: #000;
  font-weight: 700;
  margin: 0;
  line-height: 1.6;
}

/* ---- Section 4: Roles ---- */
.roles-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.role-card {
  text-align: center;
  padding: 48px 24px;
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(8px);
  opacity: 0;
  transform: translateY(40px);
  transition: opacity 0.6s ease, transform 0.6s ease;
}

.role-card.visible {
  opacity: 1;
  transform: translateY(0);
}

.role-card:hover {
  background: rgba(255, 255, 255, 0.09);
  border-color: rgba(0, 0, 0, 0.18);
  transform: translateY(-4px);
}

.role-icon {
  font-size: 40px;
  margin-bottom: 20px;
}

.role-card h3 {
  font-size: 18px;
  font-weight: 700;
  color: #000;
  margin: 0 0 10px;
}

.role-card p {
  font-size: 14px;
  color: #000;
  font-weight: 700;
  margin: 0;
  line-height: 1.6;
}

/* ---- Section 5: Login ---- */
.section-login .section-inner {
  display: flex;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transform: translateY(50px);
  transition: opacity 0.8s ease, transform 0.8s ease;
}

.section-login .section-inner.visible {
  opacity: 1;
  transform: translateY(0);
}

.login-glass {
  width: 420px;
  padding: 44px 36px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(24px) saturate(1.4);
  -webkit-backdrop-filter: blur(24px) saturate(1.4);
  border: 1px solid rgba(0, 0, 0, 0.18);
  border-radius: 20px;
  box-shadow: 0 32px 64px rgba(0, 0, 0, 0.3);
}

.glass-header {
  text-align: center;
  margin-bottom: 32px;
}

.glass-logo {
  font-size: 40px;
  margin-bottom: 16px;
}

.glass-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #000;
  margin: 0 0 8px;
}

.glass-header p {
  font-size: 14px;
  color: #000;
  font-weight: 700;
  margin: 0;
}

.login-form {
  margin-bottom: 8px;
}

.login-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(0, 0, 0, 0.15) !important;
  box-shadow: none !important;
  border-radius: 10px !important;
  height: 46px;
}

.login-form :deep(.el-input__wrapper:hover) {
  border-color: rgba(0, 0, 0, 0.3) !important;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(0, 0, 0, 0.45) !important;
}

.login-form :deep(.el-input__inner) {
  color: #000 !important;
  font-weight: 700 !important;
  font-size: 14px;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: rgba(0, 0, 0, 0.4) !important;
}

.login-form :deep(.el-input__suffix) {
  color: rgba(0, 0, 0, 0.45);
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 700;
  border-radius: 10px !important;
  background: rgba(0, 0, 0, 0.18) !important;
  border: 1px solid rgba(0, 0, 0, 0.25) !important;
  color: #000 !important;
  transition: all 0.3s ease;
}

.login-btn:hover {
  background: rgba(0, 0, 0, 0.3) !important;
  border-color: rgba(0, 0, 0, 0.4) !important;
}

.login-footer {
  text-align: center;
  font-size: 14px;
  color: #000;
  font-weight: 700;
  margin-top: 20px;
}

.login-footer a {
  color: #000;
  font-weight: 700;
  text-decoration: none;
  transition: color 0.2s;
}

.login-footer a:hover {
  color: #333;
}

/* Responsive */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .roles-row {
    grid-template-columns: 1fr;
  }
  .hero-title {
    font-size: 42px;
  }
  .login-glass {
    width: 90%;
    padding: 32px 24px;
  }
}
</style>
