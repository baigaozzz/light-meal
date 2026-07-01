<template>
  <div class="order-detail">
    <el-page-header @back="$router.push('/order')" title="返回订单列表">
      <template #content>订单详情</template>
    </el-page-header>

    <el-descriptions :column="2" border style="margin-top: 20px">
      <el-descriptions-item label="订单编号">{{ order.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="下单用户">{{ order.userName }}</el-descriptions-item>
      <el-descriptions-item label="取餐方式">
        <el-tag v-if="order.pickupMethod === 1">到店自取</el-tag>
        <el-tag v-else type="success">配送到地址</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="订单状态">
        <el-tag :type="statusMap[order.status]?.type">{{ statusMap[order.status]?.text }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="配送地址" v-if="order.pickupMethod === 2">{{ order.address }}</el-descriptions-item>
      <el-descriptions-item label="下单时间">{{ order.createTime }}</el-descriptions-item>
      <el-descriptions-item label="备注">{{ order.remark || '无' }}</el-descriptions-item>
    </el-descriptions>

    <h3 style="margin-top: 24px">商品明细</h3>
    <el-table :data="order.items" border>
      <el-table-column prop="productName" label="商品名称" />
      <el-table-column prop="price" label="单价" width="120">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column label="小计" width="120">
        <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
      </el-table-column>
    </el-table>

    <div class="total-price">订单总价：<span>¥{{ order.totalPrice }}</span></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { queryByIdApi } from '@/api/order'

const route = useRoute()
const order = ref({ items: [] })

const statusMap = {
  1: { type: 'warning', text: '待接单' },
  2: { type: 'primary', text: '已接单' },
  3: { type: 'success', text: '已完成' },
  4: { type: 'info', text: '已取消' }
}

onMounted(async () => {
  const res = await queryByIdApi(route.params.id)
  if (res.code) {
    order.value = res.data
  }
})
</script>

<style scoped>
.order-detail { padding: 10px; }
.total-price { text-align: right; margin-top: 16px; font-size: 18px; }
.total-price span { color: #F56C6C; font-weight: 700; font-size: 24px; }
</style>
