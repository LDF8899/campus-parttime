/**
 * 格式化日期，兼容 string / timestamp / Jackson array
 * @param {any} val - 日期值
 * @param {number} len - 截取长度 10=日期 16=日期+时间
 */
export function formatDate(val, len = 10) {
  if (!val) return ''
  if (typeof val === 'string') return val.substring(0, len)
  if (typeof val === 'number') {
    const d = new Date(val)
    return len <= 10 ? d.toLocaleDateString('zh-CN') : d.toLocaleString('zh-CN')
  }
  if (Array.isArray(val)) {
    const [y, m, d, h = 0, mi = 0] = val
    const date = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    if (len <= 10) return date
    return `${date} ${String(h).padStart(2, '0')}:${String(mi).padStart(2, '0')}`
  }
  return String(val)
}
