<template>
  <h1>商品管理</h1>

  <!-- 搜索栏 -->
  <div class="container">
    <el-form :inline="true" :model="searchParams" class="demo-form-inline">
      <el-form-item label="商品名称">
        <el-input v-model="searchParams.name" placeholder="请输入商品名称" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="searchParams.categoryId" placeholder="请选择分类" clearable>
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchParams.status" placeholder="请选择状态" clearable>
          <el-option label="全部" value="" />
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button type="info" @click="clear">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 功能按钮 -->
  <div class="container">
    <el-button type="primary" @click="openAddDialog">+ 新增商品</el-button>
    <el-button type="danger" @click="deleteByIds">- 批量删除</el-button>
  </div>

  <!-- 数据表格 -->
  <div class="container">
    <el-table :data="tableData" border style="width: 100%" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column prop="name" label="商品名称" align="center" />
      <el-table-column prop="categoryName" label="分类" width="120" align="center" />
      <el-table-column label="图片" width="100" align="center">
        <template #default="scope">
          <img v-if="scope.row.image" :src="scope.row.image" height="30px" />
        </template>
      </el-table-column>
      <el-table-column prop="price" label="价格" width="100" align="center">
        <template #default="scope">¥{{ scope.row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="80" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
            {{ scope.row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="180" align="center" />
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
  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="600px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="商品名称" prop="name">
            <el-input v-model="form.name" placeholder="2-20个字符" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="价格" prop="price">
            <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="form.stock" :min="-1" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="图片">
            <el-upload
              class="avatar-uploader"
              action="/api/upload"
              :headers="{ token: token }"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <img v-if="form.image" :src="form.image" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述">
            <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { queryPageApi, addApi, updateApi, queryByIdApi, deleteApi } from '@/api/product'
import { queryAllApi as queryCategories } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'

const token = ref('')
const categories = ref([])

// 搜索参数
const searchParams = ref({ name: '', categoryId: '', status: '' })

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
  name: '',
  categoryId: null,
  price: 0,
  stock: 0,
  status: 1,
  image: '',
  description: ''
})

const rules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在2-20个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ]
}

const getToken = () => {
  const loginUser = JSON.parse(localStorage.getItem('loginUser'))
  if (loginUser && loginUser.token) {
    token.value = loginUser.token
  }
}

const loadCategories = async () => {
  const res = await queryCategories()
  if (res.code) {
    categories.value = res.data
  }
}

const search = async () => {
  const res = await queryPageApi(
    searchParams.value.name || null,
    searchParams.value.categoryId || null,
    searchParams.value.status || null,
    currentPage.value,
    pageSize.value
  )
  if (res.code) {
    tableData.value = res.data.rows
    total.value = res.data.total
  }
}

const clear = () => {
  searchParams.value = { name: '', categoryId: '', status: '' }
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
    name: '',
    categoryId: null,
    price: 0,
    stock: 0,
    status: 1,
    image: '',
    description: ''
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

const handleAvatarSuccess = (response) => {
  form.value.image = response.data
}

const beforeAvatarUpload = (rawFile) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('只支持上传图片')
    return false
  } else if (rawFile.size / 1024 / 1024 > 10) {
    ElMessage.error('只能上传10M以内图片')
    return false
  }
  return true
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
  ElMessageBox.confirm('确定删除该商品吗？', '提示', { type: 'warning' }).then(async () => {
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
  ElMessageBox.confirm('确定删除选中的商品吗？', '提示', { type: 'warning' }).then(async () => {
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
  getToken()
  loadCategories()
  search()
})
</script>

<style scoped>
.container {
  margin: 10px 0px;
}

.avatar {
  height: 40px;
}

.avatar-uploader .avatar {
  width: 78px;
  height: 78px;
  display: block;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 78px;
  height: 78px;
  text-align: center;
  border-radius: 10px;
  border: 1px dashed var(--el-border-color);
}
</style>
