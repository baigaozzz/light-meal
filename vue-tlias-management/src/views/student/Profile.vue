<template>
  <div>
    <h3>👤 个人信息</h3>
    <el-form :model="form" label-width="80px" style="max-width:400px;margin-top:16px">
      <el-form-item label="用户名"><el-input :model-value="loginUser?.username" disabled /></el-form-item>
      <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender"><el-option :value="1" label="男" /><el-option :value="2" label="女" /></el-select>
      </el-form-item>
      <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
      <el-form-item label="地址"><el-input v-model="form.address" type="textarea" :rows="2" /></el-form-item>
      <el-form-item><el-button type="primary" @click="save">保存</el-button></el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { updateProfileApi } from '@/api/student'
import { ElMessage } from 'element-plus'

const loginUser = ref(JSON.parse(localStorage.getItem('loginUser') || 'null'))
const form = ref({ name: '', gender: null, phone: '', address: '' })

const save = async () => {
  await updateProfileApi(form.value)
  ElMessage.success('保存成功')
}

onMounted(() => {
  const res = JSON.parse(localStorage.getItem('loginUser') || '{}')
  form.value.name = res.name || ''
})
</script>
