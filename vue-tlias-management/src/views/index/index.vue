<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon"><el-icon size="32"><DishDot /></el-icon></div>
          <div class="stat-body">
            <div class="stat-label">商品总数</div>
            <div class="stat-value">{{ productCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="color: #67C23A"><el-icon size="32"><Tickets /></el-icon></div>
          <div class="stat-body">
            <div class="stat-label">今日订单</div>
            <div class="stat-value">{{ todayOrderCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="color: #E6A23C"><el-icon size="32"><Clock /></el-icon></div>
          <div class="stat-body">
            <div class="stat-label">待处理订单</div>
            <div class="stat-value">{{ pendingCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="color: #F56C6C"><el-icon size="32"><User /></el-icon></div>
          <div class="stat-body">
            <div class="stat-label">用户总数</div>
            <div class="stat-value">{{ userCount }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardApi } from '@/api/stats'
import { queryAllApi as queryProducts } from '@/api/product'
import { queryPageApi as queryUsers } from '@/api/user'

const productCount = ref(0)
const todayOrderCount = ref(0)
const pendingCount = ref(0)
const userCount = ref(0)

onMounted(async () => {
  try {
    const [statsRes, productRes, userRes] = await Promise.all([
      getDashboardApi(),
      queryProducts(),
      queryUsers(null, null, 1, 1, 1)
    ])
    const stats = statsRes.data || {}
    productCount.value = (productRes.data || []).length
    userCount.value = userRes.data?.total || 0
    const statusCounts = stats.orderCountByStatus || []
    pendingCount.value = statusCounts.find(s => s.name === '待接单')?.count || 0
    todayOrderCount.value = statusCounts.reduce((sum, s) => sum + (s.count || 0), 0)
  } catch (e) {
    // stats may be empty initially
  }
})
</script>

<style scoped>
.dashboard { padding: 10px; }
.stat-card { cursor: pointer; }
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 16px; }
.stat-icon { width: 56px; height: 56px; display: flex; align-items: center; justify-content: center; border-radius: 12px; background: rgba(64,158,255,0.1); color: #409EFF; }
.stat-label { font-size: 13px; color: #909399; }
.stat-value { font-size: 28px; font-weight: 700; color: #303133; }
</style>
