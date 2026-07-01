<template>
  <div>
    <h3>🔒 修改密码</h3>
    <el-form :model="form" label-width="80px" style="max-width:400px;margin-top:16px">
      <el-form-item label="原密码"><el-input v-model="form.oldPassword" type="password" /></el-form-item>
      <el-form-item label="新密码"><el-input v-model="form.newPassword" type="password" /></el-form-item>
      <el-form-item label="确认密码"><el-input v-model="form.confirmPassword" type="password" /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="save">保存</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { updatePasswordApi } from '@/api/student'
import { ElMessage } from 'element-plus'

const form = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const save = async () => {
  if (!form.value.oldPassword || !form.value.newPassword) {
    ElMessage.warning('请填写密码'); return
  }
  if (form.value.newPassword.length < 6) {
    ElMessage.warning('新密码至少6位'); return
  }
  if (form.value.newPassword !== form.value.confirmPassword) {
    ElMessage.warning('两次密码不一致'); return
  }
  await updatePasswordApi({ oldPassword: form.value.oldPassword, newPassword: form.value.newPassword })
  ElMessage.success('修改成功')
}
</script>
