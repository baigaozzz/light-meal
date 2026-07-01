<template>
  <div>
    <h3>🛒 购物车</h3>
    <div v-if="cart.items.length === 0" style="text-align:center;padding:60px;color:#999">
      购物车为空，<router-link to="/student/home">去逛逛吧</router-link>
    </div>
    <div v-else>
      <div v-for="item in cart.items" :key="item.productId" class="cart-item">
        <img :src="item.image || '/src/assets/index.png'" class="cart-img" />
        <div class="cart-info">
          <div class="cart-name">{{ item.productName }}</div>
          <div class="cart-price">¥{{ item.price }}</div>
        </div>
        <div class="cart-qty">
          <el-button circle size="small" @click="cart.removeItem(item.productId)">−</el-button>
          <span style="margin:0 8px;min-width:24px;text-align:center">{{ item.quantity }}</span>
          <el-button circle size="small" @click="cart.addItem({ id: item.productId, name: item.productName, image: item.image, price: item.price })">+</el-button>
        </div>
        <div class="cart-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
      </div>
      <div class="cart-footer">
        <span>共 {{ cart.totalCount }} 件</span>
        <span class="cart-total">合计：¥{{ cart.totalPrice.toFixed(2) }}</span>
        <el-button type="primary" size="large" @click="$router.push('/student/checkout')">去结算</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useCartStore } from '@/stores/cart'
const cart = useCartStore()
</script>

<style scoped>
.cart-item { display: flex; align-items: center; gap: 12px; padding: 12px; border-bottom: 1px solid #ebeef5; }
.cart-img { width: 60px; height: 50px; object-fit: cover; border-radius: 4px; background: #f5f5f5; }
.cart-info { flex: 1; }
.cart-name { font-size: 15px; font-weight: 600; }
.cart-price { color: #909399; font-size: 13px; }
.cart-qty { display: flex; align-items: center; }
.cart-subtotal { font-weight: 700; color: #F56C6C; min-width: 80px; text-align: right; }
.cart-footer { display: flex; align-items: center; justify-content: flex-end; gap: 16px; margin-top: 20px; padding-top: 16px; border-top: 2px solid #ebeef5; }
.cart-total { font-size: 20px; font-weight: 700; color: #F56C6C; }
</style>
