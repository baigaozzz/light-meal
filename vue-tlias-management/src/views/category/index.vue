<template>
  <h1>分类管理</h1>
  <div class="container">
    <el-button type="primary" @click="openAddDialog">+ 添加分类</el-button>
  </div>

  <div class="container">
    <el-table :data="tableData" border style="width: 100%">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column prop="name" label="分类名称" align="center" />
      <el-table-column prop="sort" label="排序" width="100" align="center" />
      <el-table-column prop="updateTime" label="更新时间" width="180" align="center" />
      <el-table-column label="操作" width="220" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openEditDialog(scope.row.id)"><el-icon><EditPen /></el-icon> 编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row.id)"><el-icon><Delete /></el-icon> 删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '添加分类'" width="500px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="分类名称" prop="name">
        <el-input v-model="form.name" maxlength="10" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" :max="999" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { queryAllApi, addApi, updateApi, queryByIdApi, deleteByIdApi } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({ name: '', sort: 0 })
const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 10, message: '长度在2-10个字符', trigger: 'blur' }
  ]
}

const loadData = async () => {
  const res = await queryAllApi()
  if (res.code) {
    tableData.value = res.data
  }
}

const resetForm = () => {
  form.value = { name: '', sort: 0 }
  nextTick(() => formRef.value?.resetFields())
}

const openAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = async (id) => {
  isEdit.value = true
  formRef.value?.resetFields()
  const res = await queryByIdApi(id)
  if (res.code) {
    form.value = { ...res.data }
    dialogVisible.value = true
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      let result
      if (isEdit.value) {
        result = await updateApi(form.value)
      } else {
        result = await addApi(form.value)
      }
      if (result.code) {
        ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
        dialogVisible.value = false
        loadData()
      } else {
        ElMessage.error(result.msg)
      }
    } else {
      ElMessage.error('表单校验不通过')
    }
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该分类吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteByIdApi(id)
    if (res.code) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(() => {
    ElMessage.info('您已取消删除')
  })
}

onMounted(loadData)
</script>

<style scoped>
.container {
  margin: 15px 0px;
}
</style>
