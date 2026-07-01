<template>
  <div>
    <el-input v-model="searchName" placeholder="搜索商品..." clearable @clear="loadData" @keyup.enter="loadData" style="margin-bottom:12px">
      <template #append><el-button @click="loadData">搜索</el-button></template>
    </el-input>

    <div class="category-tabs">
      <el-tag v-for="c in categories" :key="c.id"
        :type="selectedCategory === c.id ? '' : 'info'"
        :effect="selectedCategory === c.id ? 'dark' : 'plain'"
        @click="selectedCategory = selectedCategory === c.id ? null : c.id; loadData()"
        style="cursor:pointer;margin-right:8px;margin-bottom:8px">
        {{ c.name }}
      </el-tag>
    </div>

    <div v-if="products.length === 0" style="text-align:center;padding:60px;color:#999">暂无商品</div>

    <div v-for="p in products" :key="p.id" class="product-card">
      <img :src="p.image || '/src/assets/index.png'" class="product-img" />
      <div class="product-info">
        <div class="product-name">{{ p.name }}</div>
        <div class="product-desc">{{ p.description }}</div>
        <div class="product-price">¥{{ p.price }}</div>
      </div>
      <el-button circle type="primary" @click="addToCart(p)">+</el-button>
    </div>

    <el-pagination v-if="total > 0" :total="total" v-model:current-page="page" :page-size="20"
      layout="prev, pager, next" @current-change="loadData" style="margin-top:16px;justify-content:center" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { queryProductsApi } from '@/api/student'
import { queryAllApi as queryCategories } from '@/api/category'
import { useCartStore } from '@/stores/cart'
import { ElMessage } from 'element-plus'

const cart = useCartStore()
const products = ref([])
const categories = ref([])
const searchName = ref('')
const selectedCategory = ref(null)
const page = ref(1)
const total = ref(0)

const loadData = async () => {
  const res = await queryProductsApi(searchName.value || null, selectedCategory.value, page.value, 20)
  products.value = res.data?.rows || []
  total.value = res.data?.total || 0
}

const addToCart = (product) => {
  cart.addItem(product)
  ElMessage.success(`已加入购物车`)
}

onMounted(async () => {
  const catRes = await queryCategories()
  categories.value = catRes.data || catRes || []
  loadData()
})
</script>

<style scoped>
.category-tabs { margin-bottom: 16px; }
.product-card { display: flex; align-items: center; gap: 12px; padding: 12px; border: 1px solid #ebeef5; border-radius: 8px; margin-bottom: 8px; }
.product-img { width: 100px; height: 80px; object-fit: cover; border-radius: 6px; background: #f5f5f5; }
.product-info { flex: 1; }
.product-name { font-size: 16px; font-weight: 600; color: #303133; }
.product-desc { font-size: 12px; color: #909399; margin: 4px 0; }
.product-price { color: #F56C6C; font-size: 18px; font-weight: 700; }
</style>
