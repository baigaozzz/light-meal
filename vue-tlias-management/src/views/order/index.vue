<template>
  <h1>订单列表</h1>

  <!-- 搜索栏 -->
  <div class="container">
    <el-form :inline="true" :model="searchParams" class="demo-form-inline">
      <el-form-item label="订单编号">
        <el-input v-model="searchParams.orderNo" placeholder="请输入订单编号" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchParams.status" placeholder="请选择状态" clearable>
          <el-option label="全部" value="" />
          <el-option label="待接单" :value="1" />
          <el-option label="已接单" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="取餐方式">
        <el-select v-model="searchParams.pickupMethod" placeholder="请选择" clearable>
          <el-option label="全部" value="" />
          <el-option label="到店自取" :value="1" />
          <el-option label="配送" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button type="info" @click="clear">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 数据表格 -->
  <div class="container">
    <el-table :data="tableData" border style="width: 100%">
      <el-table-column prop="orderNo" label="订单编号" width="200" align="center" />
      <el-table-column prop="userName" label="用户" width="120" align="center" />
      <el-table-column label="取餐方式" width="120" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.pickupMethod === 1">到店自取</el-tag>
          <el-tag v-else type="success">配送</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="总价" width="100" align="center">
        <template #default="scope">¥{{ scope.row.totalPrice }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="scope">
          <el-tag :type="statusMap[scope.row.status]?.type">
            {{ statusMap[scope.row.status]?.text }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="180" align="center" />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 1"
            type="warning"
            size="small"
            @click="handleTake(scope.row.id)"
          >接单</el-button>
          <el-button
            v-if="scope.row.status === 2"
            type="success"
            size="small"
            @click="handleComplete(scope.row.id)"
          >完成</el-button>
          <el-button type="primary" size="small" @click="$router.push('/order/detail/' + scope.row.id)">详情</el-button>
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
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { queryPageApi, updateStatusApi } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const statusMap = {
  1: { text: '待接单', type: 'warning' },
  2: { text: '已接单', type: 'primary' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' }
}

// 搜索参数
const searchParams = ref({ orderNo: '', status: '', pickupMethod: '' })

// 表格数据
const tableData = ref([])

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const search = async () => {
  const res = await queryPageApi(
    searchParams.value.orderNo || null,
    searchParams.value.status || null,
    searchParams.value.pickupMethod || null,
    currentPage.value,
    pageSize.value
  )
  if (res.code) {
    tableData.value = res.data.rows
    total.value = res.data.total
  }
}

const clear = () => {
  searchParams.value = { orderNo: '', status: '', pickupMethod: '' }
  currentPage.value = 1
  search()
}

const handleSizeChange = () => {
  search()
}

const handleCurrentChange = () => {
  search()
}

const handleTake = (id) => {
  ElMessageBox.confirm('确认接单吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await updateStatusApi(id, 2)
    if (res.code) {
      ElMessage.success('接单成功')
      search()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(() => {})
}

const handleComplete = (id) => {
  ElMessageBox.confirm('确认完成该订单吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await updateStatusApi(id, 3)
    if (res.code) {
      ElMessage.success('订单已完成')
      search()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(() => {})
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
