<template>
  <div class="page">
    <h1 class="page-title">发布兼职岗位</h1>
    <div class="card">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px" style="max-width: 620px">
        <el-form-item label="岗位标题" prop="title">
          <el-input v-model="form.title" placeholder="如：校园快递代取" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="岗位描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="5" placeholder="详细描述工作内容、工作时间等" />
        </el-form-item>
        <el-form-item label="薪资">
          <el-input v-model="form.salary" placeholder="如：15元/小时，日结" />
        </el-form-item>
        <el-form-item label="工作地点">
          <el-input v-model="form.location" placeholder="如：XX大学东门菜鸟驿站" />
        </el-form-item>
        <el-form-item label="地图定位">
          <MapPicker v-model="mapPosition" />
        </el-form-item>
        <el-form-item label="任职要求">
          <el-input v-model="form.requirements" type="textarea" :rows="3" placeholder="如：在校大学生，能吃苦耐劳" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">提交发布</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publishJob } from '../../api/job'
import MapPicker from '../../components/MapPicker.vue'

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ title: '', description: '', salary: '', location: '', requirements: '' })
const mapPosition = ref({ latitude: null, longitude: null, address: '' })
const rules = {
  title: [{ required: true, message: '请输入岗位标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入岗位描述', trigger: 'blur' }]
}
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const data = { ...form }
    if (mapPosition.value.latitude && mapPosition.value.longitude) {
      data.latitude = mapPosition.value.latitude
      data.longitude = mapPosition.value.longitude
    }
    await publishJob(data)
    ElMessage.success('发布成功，等待管理员审核')
    resetForm()
  } catch (e) {} finally { loading.value = false }
}
const resetForm = () => {
  formRef.value?.resetFields()
  mapPosition.value = { latitude: null, longitude: null, address: '' }
}
</script>

<style scoped>
.page { max-width: 900px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--color-ink); letter-spacing: -0.5px; margin-bottom: 20px; }
.card { background: var(--color-canvas); border: 1px solid var(--color-hairline); border-radius: var(--radius-lg); padding: 28px; }
</style>
