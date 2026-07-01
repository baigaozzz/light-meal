# 学生端 实现计划

> **面向 AI 代理的工作者：** 必需子技能：使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务实现此计划。

**目标：** 在管理端基础上新增学生端，实现商品浏览→购物车→下单→订单跟踪的完整链路

**架构：** 独立页面入口（非侧边栏布局），顶部导航栏切换三个核心模块（商品、购物车、订单），Pinia 管理购物车状态，后端新增 StudentController

**技术栈：** Vue 3 + Vite + Element Plus + Pinia + Axios / Spring Boot 4.0.5 + MyBatis + JWT

---

## 文件变更总览

### 后端 — 新建

| 文件 | 职责 |
|------|------|
| `tlias-web-management/src/main/java/com/itheima/controller/StudentController.java` | 8 个学生端 API |
| `tlias-web-management/src/main/java/com/itheima/service/StudentService.java` | 接口 |
| `tlias-web-management/src/main/java/com/itheima/service/impl/StudentServiceImpl.java` | 下单/取消/个人信息/密码逻辑 |

### 后端 — 修改

| 文件 | 变更 |
|------|------|
| `tlias-web-management/src/main/java/com/itheima/mapper/ProductMapper.java` | 新增 `selectStudentPage` 方法 |
| `tlias-web-management/src/main/java/com/itheima/mapper/OrderMapper.java` | 新增 `selectByUserId` 方法 |
| `tlias-web-management/src/main/java/com/itheima/mapper/UserMapper.java` | 新增 `updateProfile`、`updatePassword` 方法 |
| `tlias-web-management/src/main/resources/com/itheima/mapper/ProductMapper.xml` | 新增 selectStudentPage SQL |
| `tlias-web-management/src/main/resources/com/itheima/mapper/OrderMapper.xml` | 新增 selectByUserId SQL |

### 前端 — 新建

| 文件 | 职责 |
|------|------|
| `src/stores/cart.js` | Pinia 购物车 Store |
| `src/api/student.js` | 学生端 API 封装 |
| `src/views/student/StudentLayout.vue` | 顶部导航栏布局 |
| `src/views/student/Home.vue` | 商品浏览页 |
| `src/views/student/Cart.vue` | 购物车页 |
| `src/views/student/Checkout.vue` | 确认订单页 |
| `src/views/student/Orders.vue` | 我的订单页 |
| `src/views/student/Profile.vue` | 个人信息页 |
| `src/views/student/Password.vue` | 修改密码页 |

### 前端 — 修改

| 文件 | 变更 |
|------|------|
| `src/router/index.js` | 新增 `/student/*` 路由 + role 路由守卫 |
| `src/main.js` | 注册 Pinia |
| `package.json` | `npm install pinia` |

---

## Phase S1：后端 API

### 任务 S1.1：新增 Mapper 方法

**文件：**
- 修改：`tlias-web-management/src/main/java/com/itheima/mapper/ProductMapper.java`
- 修改：`tlias-web-management/src/main/java/com/itheima/mapper/OrderMapper.java`
- 修改：`tlias-web-management/src/main/java/com/itheima/mapper/UserMapper.java`
- 修改：`tlias-web-management/src/main/resources/com/itheima/mapper/ProductMapper.xml`
- 修改：`tlias-web-management/src/main/resources/com/itheima/mapper/OrderMapper.xml`

- [ ] **步骤 1：在 ProductMapper.java 新增方法**

```java
@Select("SELECT p.*, c.name AS category_name FROM product p LEFT JOIN category c ON p.category_id = c.id WHERE p.status = 1 AND p.name LIKE CONCAT('%', #{name}, '%') AND (#{categoryId} IS NULL OR p.category_id = #{categoryId}) ORDER BY p.update_time DESC")
List<Product> selectStudentPage(@Param("name") String name, @Param("categoryId") Integer categoryId);
```

- [ ] **步骤 2：在 OrderMapper.java 新增方法**

```java
@Select("SELECT o.*, u.name AS user_name FROM `order` o LEFT JOIN user u ON o.user_id = u.id WHERE o.user_id = #{userId} ORDER BY o.create_time DESC")
List<Order> selectByUserId(@Param("userId") Integer userId);
```

- [ ] **步骤 3：在 UserMapper.java 新增方法**

```java
@Update("UPDATE user SET name=#{name}, gender=#{gender}, phone=#{phone}, address=#{address}, update_time=NOW() WHERE id=#{id}")
void updateProfile(User user);

@Update("UPDATE user SET password=#{newPassword}, update_time=NOW() WHERE id=#{id} AND password=#{oldPassword}")
int updatePassword(@Param("id") Integer id, @Param("oldPassword") String oldPassword, @Param("newPassword") String newPassword);
```

- [ ] **步骤 4：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03/tlias-parent && mvn clean install -DskipTests -q 2>&1 | tail -5
```

预期：BUILD SUCCESS。

- [ ] **步骤 5：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/mapper/ProductMapper.java \
        tlias-web-management/src/main/java/com/itheima/mapper/OrderMapper.java \
        tlias-web-management/src/main/java/com/itheima/mapper/UserMapper.java
git commit -m "feat: add student-side mapper methods"
```

### 任务 S1.2：创建 StudentService

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/service/StudentService.java`
- 创建：`tlias-web-management/src/main/java/com/itheima/service/impl/StudentServiceImpl.java`

- [ ] **步骤 1：编写 StudentService.java**

```java
package com.itheima.service;

import com.itheima.pojo.*;
import java.util.Map;

public interface StudentService {
    PageResult<Product> pageProducts(String name, Integer categoryId, Integer page, Integer pageSize);
    Product getProductById(Integer id);
    Order createOrder(Order order, Integer userId);
    PageResult<Order> myOrders(Integer userId, Integer status, Integer page, Integer pageSize);
    Order getOrderDetail(Integer id, Integer userId);
    void cancelOrder(Integer id, Integer userId);
    void updateProfile(User user, Integer userId);
    void updatePassword(Integer userId, String oldPassword, String newPassword);
}
```

- [ ] **步骤 2：编写 StudentServiceImpl.java**

```java
package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.*;
import com.itheima.pojo.*;
import com.itheima.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderItemMapper orderItemMapper;
    @Autowired private UserMapper userMapper;

    @Override
    public PageResult<Product> pageProducts(String name, Integer categoryId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Product> rows = productMapper.selectStudentPage(
            name == null ? "" : name, categoryId);
        Page<Product> p = (Page<Product>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public Product getProductById(Integer id) {
        return productMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Order order, Integer userId) {
        order.setUserId(userId);
        order.setOrderNo("LM" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase());
        order.setStatus(1);

        // 后端重算总价
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            Product p = productMapper.selectById(item.getProductId());
            if (p == null || p.getStatus() != 1) throw new RuntimeException("商品不存在或已下架");
            item.setProductName(p.getName());
            item.setPrice(p.getPrice());
            item.setOrderId(order.getId());
            total = total.add(p.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())));
            // 扣库存
            if (p.getStock() != null && p.getStock() > 0) {
                if (p.getStock() < item.getQuantity()) throw new RuntimeException(p.getName() + " 库存不足");
                p.setStock(p.getStock() - item.getQuantity());
                productMapper.update(p);
            }
        }
        order.setTotalPrice(total);
        orderMapper.insert(order);
        order.getItems().forEach(i -> i.setOrderId(order.getId()));
        orderItemMapper.batchInsert(order.getItems());
        return order;
    }

    @Override
    public PageResult<Order> myOrders(Integer userId, Integer status, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Order> rows = orderMapper.selectByUserId(userId);
        if (status != null) rows.removeIf(o -> !o.getStatus().equals(status));
        Page<Order> p = (Page<Order>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public Order getOrderDetail(Integer id, Integer userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId))
            throw new RuntimeException("订单不存在");
        order.setItems(orderItemMapper.selectByOrderId(id));
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Integer id, Integer userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId))
            throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1)
            throw new RuntimeException("仅待接单状态可取消");
        orderMapper.updateStatus(id, 4);
        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectByOrderId(id);
        for (OrderItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null && p.getStock() != null && p.getStock() >= 0) {
                p.setStock(p.getStock() + item.getQuantity());
                productMapper.update(p);
            }
        }
    }

    @Override
    public void updateProfile(User user, Integer userId) {
        user.setId(userId);
        userMapper.updateProfile(user);
    }

    @Override
    public void updatePassword(Integer userId, String oldPassword, String newPassword) {
        int rows = userMapper.updatePassword(userId, oldPassword, newPassword);
        if (rows == 0) throw new RuntimeException("原密码错误");
    }
}
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03/tlias-parent && mvn clean install -DskipTests -q 2>&1 | tail -5
```

预期：BUILD SUCCESS。

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/service/StudentService.java \
        tlias-web-management/src/main/java/com/itheima/service/impl/StudentServiceImpl.java
git commit -m "feat: add StudentService"
```

### 任务 S1.3：创建 StudentController

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/controller/StudentController.java`

- [ ] **步骤 1：编写 StudentController.java**

```java
package com.itheima.controller;

import com.itheima.pojo.*;
import com.itheima.service.StudentService;
import com.itheima.utils.CurrentHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/products")
    public Result page(String name, Integer categoryId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(studentService.pageProducts(name, categoryId, page, pageSize));
    }

    @GetMapping("/products/{id}")
    public Result getProduct(@PathVariable Integer id) {
        return Result.success(studentService.getProductById(id));
    }

    @PostMapping("/orders")
    public Result create(@RequestBody Order order) {
        return Result.success(studentService.createOrder(order, CurrentHolder.getCurrentId()));
    }

    @GetMapping("/orders")
    public Result myOrders(Integer status,
                           @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(studentService.myOrders(CurrentHolder.getCurrentId(), status, page, pageSize));
    }

    @GetMapping("/orders/{id}")
    public Result detail(@PathVariable Integer id) {
        return Result.success(studentService.getOrderDetail(id, CurrentHolder.getCurrentId()));
    }

    @PutMapping("/orders/{id}/cancel")
    public Result cancel(@PathVariable Integer id) {
        studentService.cancelOrder(id, CurrentHolder.getCurrentId());
        return Result.success();
    }

    @PutMapping("/profile")
    public Result updateProfile(@RequestBody User user) {
        studentService.updateProfile(user, CurrentHolder.getCurrentId());
        return Result.success();
    }

    @PutMapping("/password")
    public Result updatePassword(@RequestBody Map<String, String> body) {
        studentService.updatePassword(CurrentHolder.getCurrentId(),
            body.get("oldPassword"), body.get("newPassword"));
        return Result.success();
    }
}
```

- [ ] **步骤 2：编译验证 + 启动测试**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03/tlias-parent && mvn clean install -DskipTests -q
cd ../tlias-web-management && mvn spring-boot:run &
sleep 15
# 先登录获取 student token（需先创建学生账号）
# curl -X POST http://localhost:8080/login -H "Content-Type: application/json" -d '{"username":"student1","password":"123456"}'
```

- [ ] **步骤 3：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/controller/StudentController.java
git commit -m "feat: add StudentController with 8 endpoints"
```

---

## Phase S2：前端基础设施

### 任务 S2.1：安装 Pinia + 创建 Store + API

**文件：**
- 修改：`package.json`
- 创建：`src/stores/cart.js`
- 创建：`src/api/student.js`
- 修改：`src/main.js`
- 修改：`src/router/index.js`

- [ ] **步骤 1：安装 pinia**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npm install pinia
```

- [ ] **步骤 2：创建购物车 Store (`src/stores/cart.js`)**

```js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCartStore = defineStore('cart', () => {
  const items = ref(JSON.parse(localStorage.getItem('cart') || '[]'))

  const totalCount = computed(() => items.value.reduce((s, i) => s + i.quantity, 0))
  const totalPrice = computed(() => items.value.reduce((s, i) => s + i.price * i.quantity, 0))

  function save() { localStorage.setItem('cart', JSON.stringify(items.value)) }

  function addItem(product) {
    const exist = items.value.find(i => i.productId === product.id)
    if (exist) { exist.quantity++ }
    else {
      items.value.push({
        productId: product.id, productName: product.name,
        image: product.image, price: product.price, quantity: 1
      })
    }
    save()
  }

  function removeItem(productId) {
    const idx = items.value.findIndex(i => i.productId === productId)
    if (idx > -1) {
      items.value[idx].quantity--
      if (items.value[idx].quantity <= 0) items.value.splice(idx, 1)
    }
    save()
  }

  function clearCart() { items.value = []; save() }

  return { items, totalCount, totalPrice, addItem, removeItem, clearCart }
})
```

- [ ] **步骤 3：创建学生端 API (`src/api/student.js`)**

```js
import request from '@/utils/request'

export const queryProductsApi = (name, categoryId, page, pageSize) =>
  request.get('/student/products', { params: { name, categoryId, page, pageSize } })
export const getProductApi = (id) => request.get(`/student/products/${id}`)
export const createOrderApi = (data) => request.post('/student/orders', data)
export const queryOrdersApi = (status, page, pageSize) =>
  request.get('/student/orders', { params: { status, page, pageSize } })
export const getOrderDetailApi = (id) => request.get(`/student/orders/${id}`)
export const cancelOrderApi = (id) => request.put(`/student/orders/${id}/cancel`)
export const updateProfileApi = (data) => request.put('/student/profile', data)
export const updatePasswordApi = (data) => request.put('/student/password', data)
```

- [ ] **步骤 4：修改 `src/main.js` — 注册 Pinia**

在 `createApp` 之后、`app.mount` 之前插入：
```js
import { createPinia } from 'pinia'
app.use(createPinia())
```

- [ ] **步骤 5：修改 `src/router/index.js` — 新增学生端路由 + role 守卫**

在现有 `routes` 数组中新增：
```js
{
  path: '/student',
  component: () => import('@/views/student/StudentLayout.vue'),
  redirect: '/student/home',
  meta: { role: 1 },
  children: [
    { path: 'home', name: 'studentHome', component: () => import('@/views/student/Home.vue') },
    { path: 'cart', name: 'studentCart', component: () => import('@/views/student/Cart.vue') },
    { path: 'checkout', name: 'studentCheckout', component: () => import('@/views/student/Checkout.vue') },
    { path: 'orders', name: 'studentOrders', component: () => import('@/views/student/Orders.vue') },
    { path: 'profile', name: 'studentProfile', component: () => import('@/views/student/Profile.vue') },
    { path: 'password', name: 'studentPassword', component: () => import('@/views/student/Password.vue') }
  ]
}
```

在 `beforeEach` 守卫中增加 role 检查（替换现有简单守卫）：
```js
router.beforeEach((to, from, next) => {
  const loginUser = JSON.parse(localStorage.getItem('loginUser') || 'null')
  const role = loginUser?.role

  if (to.path === '/login') {
    if (loginUser) {
      next(role === 2 ? '/index' : '/student/home')
    } else { next() }
    return
  }

  if (!loginUser) { next('/login'); return }

  if (to.meta.role && to.meta.role !== role) {
    next(role === 2 ? '/index' : '/student/home')
    return
  }

  next()
})
```

同时修改登录成功跳转逻辑（在 `login/index.vue` 中）：
```js
// 原: router.push('/index')
// 改为: router.push(result.data.role === 2 ? '/index' : '/student/home')
```

- [ ] **步骤 6：创建 StudentLayout.vue**

Path: `src/views/student/StudentLayout.vue`

```vue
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
```

- [ ] **步骤 7：构建验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npx vite build 2>&1 | tail -10
```

预期：build 成功（页面暂时是空白占位，Phase S3-S7 逐个实现）。

- [ ] **步骤 8：Commit**

```bash
git add package.json package-lock.json src/main.js src/router/index.js \
        src/stores/cart.js src/api/student.js src/views/student/StudentLayout.vue \
        src/views/login/index.vue
git commit -m "feat: add student-side infrastructure (pinia, router, layout, api)"
```

---

## Phase S3：商品浏览页

### 任务 S3.1：实现 Home.vue

**文件：**
- 替换：`src/views/student/Home.vue`

- [ ] **步骤 1：编写商品浏览页**

```vue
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
```

- [ ] **步骤 2：构建验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npx vite build 2>&1 | tail -5
git add src/views/student/Home.vue
git commit -m "feat: add student product browsing page"
```

---

## Phase S4：购物车页

### 任务 S4.1：实现 Cart.vue

**文件：**
- 替换：`src/views/student/Cart.vue`

- [ ] **步骤 1：编写购物车页**

```vue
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
```

- [ ] **步骤 2：构建验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npx vite build 2>&1 | tail -5
git add src/views/student/Cart.vue
git commit -m "feat: add student cart page"
```

---

## Phase S5：确认订单页

### 任务 S5.1：实现 Checkout.vue

**文件：**
- 替换：`src/views/student/Checkout.vue`

- [ ] **步骤 1：编写确认订单页**

```vue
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
```

- [ ] **步骤 2：构建验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npx vite build 2>&1 | tail -5
git add src/views/student/Checkout.vue
git commit -m "feat: add student checkout page"
```

---

## Phase S6：我的订单页

### 任务 S6.1：实现 Orders.vue

**文件：**
- 替换：`src/views/student/Orders.vue`

- [ ] **步骤 1：编写我的订单页**

```vue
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
```

- [ ] **步骤 2：构建验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npx vite build 2>&1 | tail -5
git add src/views/student/Orders.vue
git commit -m "feat: add student orders page"
```

---

## Phase S7：个人信息 + 修改密码

### 任务 S7.1：实现 Profile.vue + Password.vue

**文件：**
- 替换：`src/views/student/Profile.vue`
- 替换：`src/views/student/Password.vue`

- [ ] **步骤 1：编写个人信息页**

```vue
<template>
  <div>
    <h3>👤 个人信息</h3>
    <el-form :model="form" label-width="80px" style="max-width:400px;margin-top:16px">
      <el-form-item label="用户名"><el-input :model-value="loginUser?.username" disabled /></el-form-item>
      <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender"><el-option :value="1" label="男" /><el-option :value="2" label="女" /></el-select>
      </el-form-item>
      <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
      <el-form-item label="地址"><el-input v-model="form.address" type="textarea" :rows="2" /></el-form-item>
      <el-form-item><el-button type="primary" @click="save">保存</el-button></el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { updateProfileApi } from '@/api/student'
import { ElMessage } from 'element-plus'

const loginUser = ref(JSON.parse(localStorage.getItem('loginUser') || 'null'))
const form = ref({ name: '', gender: null, phone: '', address: '' })

const save = async () => {
  await updateProfileApi(form.value)
  ElMessage.success('保存成功')
}

onMounted(() => {
  const res = JSON.parse(localStorage.getItem('loginUser') || '{}')
  form.value.name = res.name || ''
})
</script>
```

- [ ] **步骤 2：编写修改密码页**

```vue
<template>
  <div>
    <h3>🔒 修改密码</h3>
    <el-form :model="form" label-width="80px" style="max-width:400px;margin-top:16px">
      <el-form-item label="原密码"><el-input v-model="form.oldPassword" type="password" /></el-form-item>
      <el-form-item label="新密码"><el-input v-model="form.newPassword" type="password" /></el-form-item>
      <el-form-item label="确认密码"><el-input v-model="form.confirmPassword" type="password" /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="save">保存</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { updatePasswordApi } from '@/api/student'
import { ElMessage } from 'element-plus'

const form = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const save = async () => {
  if (!form.value.oldPassword || !form.value.newPassword) {
    ElMessage.warning('请填写密码'); return
  }
  if (form.value.newPassword.length < 6) {
    ElMessage.warning('新密码至少6位'); return
  }
  if (form.value.newPassword !== form.value.confirmPassword) {
    ElMessage.warning('两次密码不一致'); return
  }
  await updatePasswordApi({ oldPassword: form.value.oldPassword, newPassword: form.value.newPassword })
  ElMessage.success('修改成功')
}
</script>
```

- [ ] **步骤 3：构建验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npx vite build 2>&1 | tail -5
git add src/views/student/Profile.vue src/views/student/Password.vue
git commit -m "feat: add student profile and password pages"
```

---

## Phase S8：联调验证

### 任务 S8.1：全链路测试

- [ ] **步骤 1：启动后端**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03/tlias-parent && mvn clean install -DskipTests -q
cd ../tlias-web-management && mvn spring-boot:run &
```

- [ ] **步骤 2：创建测试学生账号**

```sql
INSERT INTO user (username, password, name, role) VALUES ('student1', '123456', '张三', 1);
```

或通过管理端用户管理页面添加。

- [ ] **步骤 3：启动前端**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management && npm run dev
```

- [ ] **步骤 4：逐流程验证**

| 验证项 | 操作 | 预期 |
|--------|------|------|
| 登录分流 | student1/123456 登录 | 进入学生端 /student/home |
| 商品浏览 | 查看商品列表 | 上架商品卡片显示，分类可筛选 |
| 加购 | 点击 [+] | toast 提示，购物车 badge 数字增加 |
| 购物车 | 进入购物车 | 商品列表正确，± 调整数量 |
| 下单 | 去结算 → 选配送 → 提交 | 订单创建成功，跳转订单列表 |
| 订单列表 | 查看我的订单 | 新订单显示"待接单"，可取消 |
| 取消订单 | 点击取消 | 状态变"已取消" |
| 个人信息 | 修改姓名/手机/地址 → 保存 | 保存成功 |
| 修改密码 | 原密码/新密码 → 保存 | 密码修改成功，可用新密码登录 |
| 权限隔离 | student1 访问 /index | 重定向到 /student/home |
| 权限隔离 | admin 访问 /student/home | 重定向到 /index |

- [ ] **步骤 5：修复问题并 commit**

---

## 自检清单

- [x] 规格覆盖度：8 个 API 全部实现，6 个页面全部实现，路由守卫覆盖 role 隔离
- [x] 占位符扫描：无 TODO，所有步骤含完整代码
- [x] 类型一致性：前端 API 参数名与后端 @RequestParam 一致，POJO 字段贯穿
- [x] 范围边界：无支付、无评价、无推送
