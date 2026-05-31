/**
 * SVG 矢量图标组件库 — Notion 风格
 * 使用方式：<SvgIcon name="briefcase" :size="20" />
 */
import { h } from 'vue'

const icons = {
  // 浏览兼职 — 公文包
  briefcase: `<path d="M4 7a2 2 0 012-2h12a2 2 0 012 2v10a2 2 0 01-2 2H6a2 2 0 01-2-2V7z" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M9 7V5a1 1 0 011-1h4a1 1 0 011 1v2" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M4 13h16" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 我的报名 — 文档
  document: `<path d="M6 3a1 1 0 00-1 1v16a1 1 0 001 1h12a1 1 0 001-1V8l-6-5H6z" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M13 3v5h5" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M9 13h6M9 17h4" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // AI安全核查 — 盾牌
  shield: `<path d="M12 3l8 4v5c0 5.25-3.5 9.74-8 11-4.5-1.26-8-5.75-8-11V7l8-4z" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M9 12l2 2 4-4" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 发布岗位 — 编辑
  edit: `<path d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 我的岗位 — 列表
  list: `<path d="M4 6h16M4 12h16M4 18h16" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/>`,

  // 岗位审核 — 勾选
  checked: `<path d="M9 12l2 2 4-4" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/><rect x="3" y="3" width="18" height="18" rx="3" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 商家审核 — 印章
  stamp: `<path d="M6 20h12M8 16h8M5 12a4 4 0 118 0 4 4 0 01-8 0z" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M9 12l2-6 2 6" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 用户管理 — 用户
  users: `<circle cx="9" cy="7" r="3.5" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M2 21v-2a5 5 0 0110 0v2" stroke="currentColor" stroke-width="1.5" fill="none"/><circle cx="18" cy="8" r="2.5" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M22 21v-1.5a4 4 0 00-5-3.87" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 退出 — 电源
  logout: `<path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M16 17l5-5-5-5M21 12H9" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>`,

  // 搜索
  search: `<circle cx="11" cy="11" r="7" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M21 21l-4.35-4.35" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/>`,

  // 位置
  location: `<path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z" stroke="currentColor" stroke-width="1.5" fill="none"/><circle cx="12" cy="9" r="2.5" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 时间
  clock: `<circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M12 7v5l3 3" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/>`,

  // 添加
  plus: `<path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/>`,

  // 箭头左
  arrowLeft: `<path d="M19 12H5M12 19l-7-7 7-7" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>`,

  // 监控/仪表盘
  monitor: `<rect x="2" y="3" width="20" height="14" rx="2" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M8 21h8M12 17v4" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/>`,

  // 学生帽
  student: `<path d="M2 10l10-5 10 5-10 5-10-5z" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M6 12v5c0 2 3 4 6 4s6-2 6-4v-5" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M22 10v6" stroke="currentColor" stroke-width="1.5" fill="none" stroke-linecap="round"/>`,

  // 商店
  store: `<path d="M3 9l1.5-5h15L21 9" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M3 9v11a1 1 0 001 1h16a1 1 0 001-1V9" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M9 21V13h6v8" stroke="currentColor" stroke-width="1.5" fill="none"/>`,

  // 齿轮
  settings: `<circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="1.5" fill="none"/><path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 01-2.83 2.83l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-4 0v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83-2.83l.06-.06A1.65 1.65 0 004.68 15a1.65 1.65 0 00-1.51-1H3a2 2 0 010-4h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 012.83-2.83l.06.06A1.65 1.65 0 009 4.68a1.65 1.65 0 001-1.51V3a2 2 0 014 0v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 2.83l-.06.06A1.65 1.65 0 0019.4 9a1.65 1.65 0 001.51 1H21a2 2 0 010 4h-.09a1.65 1.65 0 00-1.51 1z" stroke="currentColor" stroke-width="1.5" fill="none"/>`,
}

export default {
  name: 'SvgIcon',
  props: {
    name: { type: String, required: true },
    size: { type: [Number, String], default: 18 },
    color: { type: String, default: 'currentColor' },
  },
  setup(props) {
    return () => {
      const svg = icons[props.name]
      if (!svg) return null
      return h('svg', {
        width: props.size,
        height: props.size,
        viewBox: '0 0 24 24',
        fill: 'none',
        xmlns: 'http://www.w3.org/2000/svg',
        style: { color: props.color, flexShrink: 0 },
        innerHTML: svg,
      })
    }
  },
}
