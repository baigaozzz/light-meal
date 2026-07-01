<template>
  <h1>用户管理</h1>

  <!-- 搜索栏 -->
  <div class="container">
    <el-form :inline="true" :model="searchParams" class="demo-form-inline">
      <el-form-item label="用户名">
        <el-input v-model="searchParams.name" placeholder="请输入用户名" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="searchParams.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button type="info" @click="clear">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 功能按钮 -->
  <div class="container">
    <el-button type="primary" @click="openAddDialog">+ 新增用户</el-button>
    <el-button type="danger" @click="deleteByIds">- 批量删除</el-button>
  </div>

  <!-- 数据表格 -->
  <div class="container">
    <el-table :data="tableData" border style="width: 100%" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column prop="username" label="用户名" align="center" />
      <el-table-column prop="name" label="姓名" width="120" align="center" />
      <el-table-column label="性别" width="80" align="center">
        <template #default="scope">
          {{ scope.row.gender === 1 ? '男' : '女' }}
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="140" align="center" />
      <el-table-column prop="address" label="地址" align="center" />
      <el-table-column label="角色" width="100" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.role === 0 ? 'warning' : 'info'">
            {{ scope.row.role === 0 ? '管理员' : '学生' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openEditDialog(scope.row.id)"><el-icon><EditPen /></el-icon> 编辑</el-button>
          <el-button type="danger" size="small" @click="deleteById(scope.row.id)"><el-icon><Delete /></el-icon> 删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <!-- 分页条 -->
  <div class="container">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[5, 10, 20, 30, 50]"
      :background="true"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>

  <!-- 新增/编辑对话框 -->
  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="550px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="用户名" prop="username" v-if="!isEdit">
            <el-input v-model="form.username" placeholder="2-20个字符" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="密码" prop="password" v-if="!isEdit">
            <el-input v-model="form.password" type="password" placeholder="6-20个字符" show-password />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="2-10个字符" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%">
              <el-option label="男" :value="1" />
              <el-option label="女" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="角色" prop="role">
            <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
              <el-option label="管理员" :value="0" />
              <el-option label="学生" :value="1" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="地址" prop="address">
            <el-input v-model="form.address" placeholder="请输入地址" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { queryPageApi, addApi, updateApi, queryByIdApi, deleteApi } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索参数
const searchParams = ref({ name: '', phone: '' })

// 表格数据
const tableData = ref([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({
  username: '',
  password: '',
  name: '',
  gender: 1,
  phone: '',
  address: '',
  role: 1
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在6-20个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '长度在2-10个字符', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ]
}

const search = async () => {
  const res = await queryPageApi(
    searchParams.value.name || null,
    searchParams.value.phone || null,
    null,
    currentPage.value,
    pageSize.value
  )
  if (res.code) {
    tableData.value = res.data.rows
    total.value = res.data.total
  }
}

const clear = () => {
  searchParams.value = { name: '', phone: '' }
  currentPage.value = 1
  search()
}

const handleSizeChange = () => {
  search()
}

const handleCurrentChange = () => {
  search()
}

const resetForm = () => {
  form.value = {
    username: '',
    password: '',
    name: '',
    gender: 1,
    phone: '',
    address: '',
    role: 1
  }
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const openAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = async (id) => {
  isEdit.value = true
  if (formRef.value) {
    formRef.value.resetFields()
  }
  const res = await queryByIdApi(id)
  if (res.code) {
    form.value = { ...res.data }
    dialogVisible.value = true
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  formRef.value.validate(async (valid) => {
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
        search()
      } else {
        ElMessage.error(result.msg)
      }
    } else {
      ElMessage.error('表单校验不通过')
    }
  })
}

// 单选删除
const deleteById = (id) => {
  ElMessageBox.confirm('确定删除该用户吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteApi([id])
    if (res.code) {
      ElMessage.success('删除成功')
      search()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(() => {
    ElMessage.info('您已取消删除')
  })
}

// 批量删除
const selectedIds = ref([])
const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const deleteByIds = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.info('您没有选择任何要删除的数据')
    return
  }
  ElMessageBox.confirm('确定删除选中的用户吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteApi(selectedIds.value)
    if (res.code) {
      ElMessage.success('删除成功')
      search()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(() => {
    ElMessage.info('您已取消删除')
  })
}

onMounted(() => {
  search()
})
</script>

<style scoped>
.container {
  margin: 10px 0px;
}
</style>
