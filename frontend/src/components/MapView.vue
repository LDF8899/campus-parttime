<template>
  <div class="map-view">
    <div ref="mapContainer" class="map-container"></div>
    <div v-if="address" class="address-bar">
      <SvgIcon name="location" :size="14" />
      <span>{{ address }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { loadAMap } from '../utils/amap'

const props = defineProps({
  latitude: { type: Number, default: null },
  longitude: { type: Number, default: null },
  address: { type: String, default: '' },
})

const mapContainer = ref(null)
let map = null
let marker = null
let infoWindow = null

const initMap = async () => {
  if (!props.latitude || !props.longitude || !mapContainer.value) return

  const AMap = await loadAMap()

  map = new AMap.Map(mapContainer.value, {
    zoom: 16,
    center: [props.longitude, props.latitude],
    resizeEnable: true,
  })

  marker = new AMap.Marker({
    position: [props.longitude, props.latitude],
    title: props.address || '工作地点',
  })
  marker.setMap(map)

  // 显示信息窗
  if (props.address) {
    infoWindow = new AMap.InfoWindow({
      content: `<div style="padding:4px 8px;font-size:13px;">${props.address}</div>`,
      offset: new AMap.Pixel(0, -30),
    })
    infoWindow.open(map, marker.getPosition())
  }
}

onMounted(initMap)

onBeforeUnmount(() => {
  if (map) {
    map.destroy()
    map = null
  }
})

// 坐标变化时重新初始化
watch(
  () => [props.latitude, props.longitude],
  () => {
    if (map) {
      map.destroy()
      map = null
    }
    initMap()
  }
)
</script>

<style scoped>
.map-view {
  border: 1px solid var(--color-hairline);
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-canvas);
}

.map-container {
  width: 100%;
  height: 350px;
}

.address-bar {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 12px;
  font-size: 13px;
  color: var(--color-ink);
  background: var(--color-wash);
  border-top: 1px solid var(--color-hairline);
}
</style>
