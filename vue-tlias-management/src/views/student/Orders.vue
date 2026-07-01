<template>
  <div>
    <h3>📋 我的订单</h3>
    <div style="margin:12px 0">
      <el-radio-group v-model="statusFilter" @change="loadData">
        <el-radio-button :value="null">全部</el-radio-button>
        <el-radio-button :value="1">待接单</el-radio-button>
        <el-radio-button :value="2">已接单</el-radio-button>
        <el-radio-button :value="3">已完成</el-radio-button>
        <el-radio-button :value="4">已取消</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="orders.length === 0" style="text-align:center;padding:60px;color:#999">暂无订单</div>

    <div v-for="o in orders" :key="o.id" class="order-card">
      <div class="order-header">
        <span>订单号：{{ o.orderNo }}</span>
        <el-tag :type="statusMap[o.status]?.type">{{ statusMap[o.status]?.text }}</el-tag>
      </div>
      <div class="order-body">
        {{ o.items ? o.items.map(i => i.productName + '×' + i.quantity).join('，') : '' }}
      </div>
      <div class="order-footer">
        <span style="color:#909399">{{ o.createTime }}</span>
        <span>
          <span style="color:#F56C6C;font-weight:700;margin-right:12px">¥{{ o.totalPrice }}</span>
          <el-button v-if="o.status === 1" type="danger" size="small" @click="handleCancel(o.id)">取消订单</el-button>
        </span>
      </div>
    </div>

    <el-pagination v-if="total > 0" :total="total" v-model:current-page="page" :page-size="10"
      layout="prev, pager, next" @current-change="loadData" style="margin-top:16px;justify-content:center" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { queryOrdersApi, cancelOrderApi, getOrderDetailApi } from '@/api/student'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const statusFilter = ref(null)
const page = ref(1)
const total = ref(0)

const statusMap = {
  1: { type: 'warning', text: '待接单' },
  2: { type: 'primary', text: '已接单' },
  3: { type: 'success', text: '已完成' },
  4: { type: 'info', text: '已取消' }
}

const loadData = async () => {
  const res = await queryOrdersApi(statusFilter.value, page.value, 10)
  const rows = res.data?.rows || []
  total.value = res.data?.total || 0
  // 加载每个订单的明细
  for (const o of rows) {
    try {
      const detail = await getOrderDetailApi(o.id)
      o.items = detail.data?.items || []
    } catch(e) { o.items = [] }
  }
  orders.value = rows
}

const handleCancel = (id) => {
  ElMessageBox.confirm('确定取消该订单吗？', '提示', { type: 'warning' }).then(async () => {
    await cancelOrderApi(id)
    ElMessage.success('已取消')
    loadData()
  })
}

onMounted(loadData)
</script>

<style scoped>
.order-card { border: 1px solid #ebeef5; border-radius: 8px; padding: 12px 16px; margin-bottom: 12px; }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.order-body { color: #606266; font-size: 14px; margin-bottom: 8px; }
.order-footer { display: flex; justify-content: space-between; align-items: center; font-size: 13px; }
</style>
