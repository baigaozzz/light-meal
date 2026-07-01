<template>
  <div>
    <h3>📋 确认订单</h3>
    <el-form label-width="80px" style="margin-top:16px">
      <el-form-item label="取餐方式">
        <el-radio-group v-model="pickupMethod">
          <el-radio :value="1">到店自取</el-radio>
          <el-radio :value="2">配送到地址</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="配送地址" v-if="pickupMethod === 2">
        <el-input v-model="address" type="textarea" :rows="2" placeholder="请输入配送地址" />
      </el-form-item>
    </el-form>

    <h4 style="margin-top:20px">商品明细</h4>
    <div v-for="item in cart.items" :key="item.productId" class="checkout-item">
      <span>{{ item.productName }} × {{ item.quantity }}</span>
      <span style="color:#F56C6C">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
    </div>

    <el-form-item label="备注" style="margin-top:12px">
      <el-input v-model="remark" placeholder="如需特殊要求请填写..." />
    </el-form-item>

    <div class="checkout-footer">
      <span>合计：<span style="color:#F56C6C;font-size:24px">¥{{ cart.totalPrice.toFixed(2) }}</span></span>
      <el-button type="primary" size="large" @click="submitOrder">提交订单</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { createOrderApi } from '@/api/student'
import { ElMessage } from 'element-plus'

const cart = useCartStore()
const router = useRouter()
const pickupMethod = ref(1)
const address = ref('')
const remark = ref('')

const submitOrder = async () => {
  if (pickupMethod.value === 2 && !address.value.trim()) {
    ElMessage.warning('请填写配送地址')
    return
  }
  await createOrderApi({
    pickupMethod: pickupMethod.value,
    address: pickupMethod.value === 2 ? address.value : '',
    remark: remark.value,
    items: cart.items.map(i => ({ productId: i.productId, quantity: i.quantity }))
  })
  ElMessage.success('下单成功')
  cart.clearCart()
  router.push('/student/orders')
}
</script>

<style scoped>
.checkout-item { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
.checkout-footer { display: flex; align-items: center; justify-content: space-between; margin-top: 20px; padding-top: 16px; border-top: 2px solid #ebeef5; }
</style>
