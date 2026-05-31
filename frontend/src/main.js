import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

import App from './App.vue'
import router from './router'
import SvgIcon from './assets/icons/index.js'

// Notion 设计主题（必须在 element-plus 之后加载以覆盖默认样式）
import './assets/notion.css'

const app = createApp(App)

// 注册全局 SVG 图标组件
app.component('SvgIcon', SvgIcon)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
