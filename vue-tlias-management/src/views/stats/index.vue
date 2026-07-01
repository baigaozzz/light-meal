<template>
  <div class="stats-page">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>订单状态分布</template>
          <div ref="orderChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>各分类销售额</template>
          <div ref="salesChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>热销商品 Top10</template>
      <div ref="topChartRef" style="height: 400px"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getDashboardApi } from '@/api/stats'

const orderChartRef = ref(null)
const salesChartRef = ref(null)
const topChartRef = ref(null)
let orderChart = null, salesChart = null, topChart = null

onMounted(async () => {
  const res = await getDashboardApi()
  const data = res.data || {}
  await nextTick()
  initOrderChart(data.orderCountByStatus || [])
  initSalesChart(data.salesByCategory || [])
  initTopChart(data.topProducts || [])
})

function initOrderChart(data) {
  if (!orderChartRef.value) return
  orderChart = echarts.init(orderChartRef.value)
  orderChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} 单 ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '50%'],
      data: data.map(d => ({ name: d.name, value: d.count })),
      label: { formatter: '{b}\n{c} 单' },
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } }
    }]
  })
}

function initSalesChart(data) {
  if (!salesChartRef.value) return
  salesChart = echarts.init(salesChartRef.value)
  salesChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'category', data: data.map(d => d.name), axisLabel: { rotate: 30 } },
    yAxis: { type: 'value', name: '销售额 (元)' },
    series: [{
      type: 'bar',
      data: data.map(d => d.amount),
      itemStyle: { color: '#67C23A', borderRadius: [4, 4, 0, 0] },
      barMaxWidth: 50
    }]
  })
}

function initTopChart(data) {
  if (!topChartRef.value) return
  topChart = echarts.init(topChartRef.value)
  const sorted = [...data].sort((a, b) => a.count - b.count)
  topChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '10%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: '销量' },
    yAxis: {
      type: 'category',
      data: sorted.map(d => d.name),
      axisLabel: { width: 100, overflow: 'truncate' }
    },
    series: [{
      type: 'bar',
      data: sorted.map(d => d.count),
      itemStyle: { color: '#409EFF', borderRadius: [0, 4, 4, 0] },
      barMaxWidth: 30
    }]
  })
}

onBeforeUnmount(() => {
  orderChart?.dispose()
  salesChart?.dispose()
  topChart?.dispose()
})

// Handle window resize
window.addEventListener('resize', () => {
  orderChart?.resize()
  salesChart?.resize()
  topChart?.resize()
})
</script>

<style scoped>
.stats-page { padding: 10px; }
</style>
