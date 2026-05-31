<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="sidebar-logo">
        <span class="logo-emoji">🎓</span>
        <span class="logo-text">学生端</span>
      </div>
      <nav class="sidebar-nav">
        <router-link v-for="item in menuItems" :key="item.path" :to="item.path"
                     class="nav-item" :class="{ active: route.path === item.path }">
          <SvgIcon :name="item.icon" :size="18" />
          <span>{{ item.label }}</span>
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <div class="user-info">
          <div class="user-avatar">{{ (userStore.realName || userStore.username || '?')[0] }}</div>
          <span class="user-name">{{ userStore.realName || userStore.username }}</span>
        </div>
        <button class="logout-btn" @click="handleLogout">
          <SvgIcon name="logout" :size="16" />
        </button>
      </div>
    </aside>
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menuItems = [
  { path: '/student/jobs', icon: 'briefcase', label: '浏览兼职' },
  { path: '/student/applications', icon: 'document', label: '我的报名' },
  { path: '/student/ai-check', icon: 'shield', label: 'AI安全核查' },
  { path: '/student/profile', icon: 'settings', label: '个人中心' },
]

const handleLogout = () => { userStore.logout(); router.push('/login') }
</script>

<style scoped>
.layout { display: flex; height: 100vh; }

.sidebar {
  width: var(--sidebar-width);
  background: var(--sidebar-bg);
  border-right: 1px solid var(--color-hairline);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-logo {
  padding: 20px 16px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid var(--color-hairline);
}
.logo-emoji { font-size: 22px; }
.logo-text { font-size: 15px; font-weight: 600; color: var(--color-ink); }

.sidebar-nav {
  flex: 1;
  padding: 8px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: var(--radius-md);
  font-size: 14px;
  color: var(--color-slate);
  text-decoration: none;
  transition: all 0.15s;
  margin-bottom: 2px;
}
.nav-item:hover { background: var(--color-hairline-soft); color: var(--color-ink); text-decoration: none; }
.nav-item.active {
  background: var(--color-primary-light);
  color: var(--color-primary);
  font-weight: 500;
}

.sidebar-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--color-hairline);
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.user-info { display: flex; align-items: center; gap: 8px; }
.user-avatar {
  width: 28px; height: 28px; border-radius: var(--radius-full);
  background: var(--color-primary-light); color: var(--color-primary);
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 600;
}
.user-name { font-size: 13px; color: var(--color-charcoal); }
.logout-btn {
  background: none; border: none; cursor: pointer; color: var(--color-stone);
  padding: 4px; border-radius: var(--radius-sm);
}
.logout-btn:hover { color: var(--color-error); background: #fde0e0; }

.main-content {
  flex: 1;
  background: var(--color-surface);
  overflow-y: auto;
  padding: 24px;
}
</style>
