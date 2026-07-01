# 校园轻食预定系统 — 学生端 设计文档

**日期**：2026-06-30  
**依赖**：管理端已实现（`2026-06-30-campus-light-meal-design.md`）  
**范围**：学生端前端页面 + 后端 API

---

## 1. 系统概述

在已完成的**管理端**基础上，新增**学生端**。学生可浏览商品、加入购物车、下单、查看订单状态、管理个人信息。

### 技术栈

| 层 | 技术 | 说明 |
|----|------|------|
| 前端 | Vue 3 + Vite + Element Plus + Pinia | 新增 Pinia 管理购物车状态 |
| 后端 | Spring Boot 4.0.5 + MyBatis + PageHelper | 复用现有架构 |
| 数据库 | MySQL (light_meal) | 复用已有表 |
| 认证 | JWT (role=1) | 复用现有 JWT 机制 |

---

## 2. 学生端架构

### 2.1 入口分流

```
登录 POST /login
  │ 返回 { token, name, role }
  ▼
role === 1 → /student/home (学生端)
role === 2 → /index       (管理端)
```

### 2.2 页面结构（独立入口，无侧边栏）

```
┌────────────────────────────────────┐
│  校园轻食 · 顶部导航                │
│  [商品浏览] [购物车🛒] [我的订单]    │
├────────────────────────────────────┤
│          <router-view>             │
├────────────────────────────────────┤
│  © 校园轻食预定系统                │
└────────────────────────────────────┘

路由：
  /student/home       商品浏览（首页）
  /student/cart       购物车
  /student/checkout   确认订单
  /student/orders     我的订单
  /student/profile    个人信息
  /student/password   修改密码
```

### 2.3 认证与鉴权

- JWT Token，12 小时过期
- 路由守卫 `beforeEach`：未登录 → `/login`，role 不匹配 → 各自首页
- 后端 StudentController 通过 `CurrentHolder.getCurrentId()` 获取当前学生 ID

---

## 3. 页面详细设计

### 3.1 商品浏览 (`/student/home`)

- 搜索框：模糊匹配商品名称
- 分类标签：点击筛选，高亮当前分类
- 卡片列表（上下排列）：左侧 100×80 商品图片，右侧名称/描述/价格，最右 **+** 加购按钮
- 点击 **+** 调用 `cartStore.addItem(product)`，toast 提示已加入
- 仅显示 status=1（上架）商品
- 分页：默认每页 20 条

### 3.2 购物车 (`/student/cart`)

- 商品列表：每行显示图片、名称、单价、数量（± 调整）、小计
- 数量归零自动移除
- 底部：总件数 + 总价 + [去结算] 按钮
- 空购物车提示"购物车为空，去逛逛吧"
- 数据持久化到 localStorage

### 3.3 确认订单 (`/student/checkout`)

- 取餐方式：radio 切换（到店自取 / 配送到地址）
- 配送地址：textarea，配送方式时必填，默认取 user.address
- 订单明细：商品名称 × 数量 + 小计
- 备注：`el-input type=textarea`
- 合计 + [提交订单] 按钮
- 提交成功后清空购物车，跳转订单列表

### 3.4 我的订单 (`/student/orders`)

- 状态筛选 tab：全部 / 待接单 / 已接单 / 已完成 / 已取消
- 订单卡片列表：订单号、商品摘要、总价、状态标签(颜色)、时间
- 状态颜色：待接单(warning黄) / 已接单(primary蓝) / 已完成(success绿) / 已取消(info灰)
- 仅"待接单"显示 [取消订单] 按钮
- 点击卡片跳转订单详情（复用管理端 order/detail.vue 或内联展开）

### 3.5 个人信息 (`/student/profile`)

- 表单：姓名、性别(select)、手机、地址
- [保存] 调用 PUT /student/profile
- 仅修改个人信息，不涉及用户名/密码/角色

### 3.6 修改密码 (`/student/password`)

- 表单：原密码、新密码、确认密码
- 校验：新密码 6-20 位，两次输入一致
- [保存] 调用 PUT /student/password

---

## 4. 购物车状态管理

### 4.1 Pinia Store (`cart.js`)

```js
state: {
  items: [{ productId, productName, image, price, quantity }]
}
getters: { totalCount, totalPrice }
actions: { addItem(product), removeItem(productId), clearCart() }
```

- 每次变更同步写入 `localStorage`
- 初始值从 localStorage 读取

### 4.2 数据流

```
商品页 [+] → cartStore.addItem() → localStorage 持久化
购物车 [+]/[−] → cartStore.addItem/removeItem
提交订单成功 → cartStore.clearCart()
```

---

## 5. 后端 API 设计

### 5.1 StudentController（新建）

基路径 `/student`，需 JWT 认证（role=1）。

| Method | Path | 说明 | 请求参数 | 返回 |
|--------|------|------|---------|------|
| GET | `/student/products` | 商品列表 | name, categoryId, page, pageSize | PageResult\<Product\> |
| GET | `/student/products/{id}` | 商品详情 | id | Product |
| POST | `/student/orders` | 创建订单 | Order(含items[]) | {orderNo, id} |
| GET | `/student/orders` | 我的订单 | status, page, pageSize | PageResult\<Order\> |
| GET | `/student/orders/{id}` | 订单详情 | id | Order(含items[]) |
| PUT | `/student/orders/{id}/cancel` | 取消订单 | id | — |
| PUT | `/student/profile` | 修改个人信息 | {name,gender,phone,address} | — |
| PUT | `/student/password` | 修改密码 | {oldPassword, newPassword} | — |

### 5.2 业务规则

- **下单**：生成订单号 `LM + yyyyMMddHHmmss + 4位随机`，后端重算 totalPrice，扣除库存（stock>0 时减 1，stock=-1 忽略），`@Transactional`
- **取消**：仅 status=1 可取消，恢复库存
- **订单归属校验**：所有 order 操作必须 userId == currentUserId
- **商品浏览**：仅返回 status=1 商品

### 5.3 Mapper 复用情况

| 接口 | Mapper | 新增 SQL |
|------|--------|---------|
| /student/products (GET) | ProductMapper | 新增 selectStudentPage（仅 status=1） |
| /student/products/{id} | ProductMapper.selectById | 复用 |
| /student/orders (POST) | OrderMapper.insert + OrderItemMapper.batchInsert | 复用 |
| /student/orders (GET) | OrderMapper | 新增 selectByUserId |
| /student/orders/{id} | OrderMapper.selectById + OrderItemMapper.selectByOrderId | 复用 |
| /student/orders/{id}/cancel | OrderMapper.updateStatus | 复用 |
| /student/profile | UserMapper | 新增 updateProfile |
| /student/password | UserMapper | 新增 updatePassword |

---

## 6. 前端文件清单

### 新建（10 个）

| 文件 | 职责 |
|------|------|
| `src/stores/cart.js` | Pinia 购物车 Store |
| `src/api/student.js` | 学生端 API 封装（8 个方法） |
| `src/views/student/StudentLayout.vue` | 顶部导航栏布局 |
| `src/views/student/Home.vue` | 商品浏览页 |
| `src/views/student/Cart.vue` | 购物车页 |
| `src/views/student/Checkout.vue` | 确认订单页 |
| `src/views/student/Orders.vue` | 我的订单页 |
| `src/views/student/Profile.vue` | 个人信息页 |
| `src/views/student/Password.vue` | 修改密码页 |

### 修改（3 个）

| 文件 | 变更 |
|------|------|
| `src/router/index.js` | 新增 `/student/*` 路由 + role 路由守卫 |
| `src/main.js` | 注册 Pinia |
| `package.json` | `npm install pinia` |

---

## 7. 实现顺序

| 阶段 | 内容 | 依赖 |
|------|------|------|
| **S1 后端** | StudentController + StudentService + 新增 Mapper SQL | 无 |
| **S2 前端基础设施** | pinia + cart store + student API + 路由改造 + StudentLayout | S1 |
| **S3 商品浏览** | Home.vue（商品列表+分类筛选+搜索+加购） | S2 |
| **S4 购物车** | Cart.vue（数量调整+去结算） | S3 |
| **S5 下单流程** | Checkout.vue（取餐方式+地址+提交+清空购物车） | S4 |
| **S6 订单管理** | Orders.vue（订单列表+状态筛选+取消订单） | S5 |
| **S7 个人信息** | Profile.vue + Password.vue | S2 |
| **S8 联调** | 学生端完整流程测试 | 全部 |

---

## 8. 不涉及的内容（YAGNI）

- ❌ 微信小程序 / 移动端 APP
- ❌ 真实支付
- ❌ 优惠券 / 满减
- ❌ 评价系统
- ❌ 实时推送（订单状态手动刷新）
- ❌ 手机号验证
