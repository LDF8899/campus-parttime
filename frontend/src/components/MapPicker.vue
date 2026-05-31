<template>
  <div class="map-picker">
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索地点名称，如：大学城肯德基"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>
    <div ref="mapContainer" class="map-container"></div>
    <div v-if="selectedAddress" class="selected-info">
      <SvgIcon name="location" :size="14" />
      <span>{{ selectedAddress }}</span>
      <span class="coords">（{{ modelValue.latitude.toFixed(6) }}, {{ modelValue.longitude.toFixed(6) }}）</span>
      <el-button type="primary" link size="small" @click="clearSelection">清除</el-button>
    </div>
    <div v-else class="selected-info placeholder">
      请点击地图选择位置，或搜索地点名称
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { loadAMap } from '../utils/amap'

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({ latitude: null, longitude: null, address: '' }),
  },
})

const emit = defineEmits(['update:modelValue'])

const mapContainer = ref(null)
const searchKeyword = ref('')
const selectedAddress = ref('')

let map = null
let marker = null
let placeSearch = null

// 如果有初始值，显示标记
const initMarker = () => {
  if (props.modelValue.latitude && props.modelValue.longitude) {
    selectedAddress.value = props.modelValue.address || ''
  }
}

const clearSelection = () => {
  selectedAddress.value = ''
  if (marker) {
    marker.setPosition(null)
  }
  emit('update:modelValue', { latitude: null, longitude: null, address: '' })
}

const handleSearch = () => {
  if (!searchKeyword.value.trim() || !placeSearch) return
  placeSearch.search(searchKeyword.value)
}

onMounted(async () => {
  const AMap = await loadAMap()

  // 默认中心：广州大学城
  map = new AMap.Map(mapContainer.value, {
    zoom: 14,
    center: [113.393, 23.048],
    resizeEnable: true,
  })

  // 点击地图选点
  map.on('click', (e) => {
    const { lng, lat } = e.lnglat
    setMarkerPosition(lng, lat)
    // 反向地理编码获取地址
    const geocoder = new AMap.Geocoder()
    geocoder.getAddress([lng, lat], (status, result) => {
      if (status === 'complete' && result.regeocode) {
        const addr = result.regeocode.formattedAddress
        selectedAddress.value = addr
        emit('update:modelValue', { latitude: lat, longitude: lng, address: addr })
      } else {
        selectedAddress.value = `${lat.toFixed(6)}, ${lng.toFixed(6)}`
        emit('update:modelValue', { latitude: lat, longitude: lng, address: '' })
      }
    })
  })

  // POI 搜索
  placeSearch = new AMap.PlaceSearch({
    pageSize: 10,
    pageIndex: 1,
    map: map,
  })

  // 搜索结果点击
  placeSearch.on('selectChanged', (e) => {
    const poi = e.selected.data
    if (poi && poi.location) {
      const lng = poi.location.getLng()
      const lat = poi.location.getLat()
      setMarkerPosition(lng, lat)
      const addr = poi.address ? `${poi.name}（${poi.address}）` : poi.name
      selectedAddress.value = addr
      emit('update:modelValue', { latitude: lat, longitude: lng, address: addr })
    }
  })

  // 自动完成
  const autoComplete = new AMap.AutoComplete({
    input: null, // 不绑定 input，手动触发
  })

  initMarker()
})

onBeforeUnmount(() => {
  if (map) {
    map.destroy()
    map = null
  }
})

function setMarkerPosition(lng, lat) {
  if (!marker) {
    marker = new AMap.Marker({
      position: [lng, lat],
      draggable: true,
      cursor: 'move',
    })
    marker.setMap(map)

    // 拖拽标记后更新
    marker.on('dragend', () => {
      const pos = marker.getPosition()
      const newLng = pos.getLng()
      const newLat = pos.getLat()
      const geocoder = new AMap.Geocoder()
      geocoder.getAddress([newLng, newLat], (status, result) => {
        if (status === 'complete' && result.regeocode) {
          const addr = result.regeocode.formattedAddress
          selectedAddress.value = addr
          emit('update:modelValue', { latitude: newLat, longitude: newLng, address: addr })
        }
      })
    })
  } else {
    marker.setPosition([lng, lat])
  }
  map.setCenter([lng, lat])
}

// 监听外部值变化（如清除表单时）
watch(
  () => props.modelValue,
  (val) => {
    if (!val.latitude || !val.longitude) {
      selectedAddress.value = ''
      if (marker) marker.setPosition(null)
    }
  },
  { deep: true }
)
</script>

<style scoped>
.map-picker {
  border: 1px solid var(--color-hairline);
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-canvas);
}

.search-bar {
  padding: 10px;
  background: var(--color-wash);
  border-bottom: 1px solid var(--color-hairline);
}

.map-container {
  width: 100%;
  height: 300px;
}

.selected-info {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 12px;
  font-size: 13px;
  color: var(--color-ink);
  background: var(--color-wash);
  border-top: 1px solid var(--color-hairline);
}

.selected-info.placeholder {
  color: var(--color-muted);
}

.coords {
  color: var(--color-stone);
  font-size: 12px;
}
</style>
