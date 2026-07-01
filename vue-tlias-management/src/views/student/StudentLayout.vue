<template>
  <div class="student-layout">
    <el-header class="student-header">
      <div class="header-left">
        <span class="logo">🥗 校园轻食</span>
      </div>
      <el-menu mode="horizontal" router :default-active="$route.path" class="header-menu" ellipsis>
        <el-menu-item index="/student/home">商品浏览</el-menu-item>
        <el-menu-item index="/student/cart">
          购物车
          <el-badge :value="cart.totalCount" :hidden="cart.totalCount === 0" style="margin-left:4px" />
        </el-menu-item>
        <el-sub-menu index="my">
          <template #title>我的</template>
          <el-menu-item index="/student/orders">我的订单</el-menu-item>
          <el-menu-item index="/student/profile">个人信息</el-menu-item>
          <el-menu-item index="/student/password">修改密码</el-menu-item>
          <el-menu-item @click="logout">退出登录</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-header>
    <el-main class="student-main">
      <router-view />
    </el-main>
    <el-footer class="student-footer">© 2026 校园轻食预定系统</el-footer>
  </div>
</template>

<script setup>
import { useCartStore } from '@/stores/cart'
import { ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const cart = useCartStore()
const router = useRouter()

const logout = () => {
  ElMessageBox.confirm('确定要退出吗？', '提示', { type: 'warning' }).then(() => {
    localStorage.removeItem('loginUser')
    cart.clearCart()
    router.push('/login')
  })
}
</script>

<style scoped>
.student-layout { min-height: 100vh; display: flex; flex-direction: column; }
.student-header { display: flex; align-items: center; background: #fff; border-bottom: 1px solid #e6e6e6; }
.header-left .logo { font-size: 20px; font-weight: 700; color: #409EFF; margin-right: 32px; }
.header-menu { flex: 1; border-bottom: none !important; }
.student-main { flex: 1; max-width: 900px; margin: 0 auto; width: 100%; padding-top: 20px; }
.student-footer { text-align: center; color: #999; font-size: 13px; padding: 16px; }
</style>
