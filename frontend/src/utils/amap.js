import AMapLoader from '@amap/amap-jsapi-loader'

let AMapInstance = null

/**
 * 加载高德地图 JS API（单例）
 * @returns {Promise<typeof AMap>}
 */
export async function loadAMap() {
  if (AMapInstance) return AMapInstance

  AMapInstance = await AMapLoader.load({
    key: import.meta.env.VITE_AMAP_KEY,
    securityJsCode: import.meta.env.VITE_AMAP_SECURITY_KEY,
    version: '2.0',
    plugins: [
      'AMap.Geocoder',      // 地理编码
      'AMap.PlaceSearch',   // POI 搜索
      'AMap.AutoComplete',  // 输入提示
    ],
  })

  return AMapInstance
}
