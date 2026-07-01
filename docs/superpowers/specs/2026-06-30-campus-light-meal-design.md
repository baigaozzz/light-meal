# 校园轻食预定系统 重构设计文档

**日期**：2026-06-30  
**原系统**：Tlias 智能学习辅助系统  
**目标系统**：校园轻食预定系统  
**重构策略**：方案一 — 一对一映射重构，最大化复用

---

## 1. 系统概述

将 Tlias 教学管理系统重构为面向校园的轻食预定平台。两角色：学生端浏览商品下单，管理端维护商品/订单/用户。

### 技术栈

| 层 | 技术 | 说明 |
|----|------|------|
| 前端 | Vue 3 + Vite + Element Plus + ECharts | 复用原项目框架 |
| 后端 | Spring Boot 4.0.5 + MyBatis + PageHelper | 复用原项目架构 |
| 数据库 | MySQL 8.0 (新库 light_meal) | 全新建库 |
| 存储 | Aliyun OSS | 商品图片 |
| 认证 | JWT | 保留机制，新增角色 |

---

## 2. 实体映射

| 旧实体 (tlias) | 新实体 (light_meal) | 映射关系 |
|----------------|---------------------|---------|
| Dept | Category | 商品分类 |
| Emp | Product | 轻食商品 |
| Clazz | Order | 订单主表 |
| Student | User | 用户（学生+管理员） |
| EmpExpr | OrderItem | 订单明细 |
| EmpLog | OperationLog | 操作日志 |
| OperateLog | SystemLog | 系统日志(AOP) |

---

## 3. 数据库设计

数据库名: `light_meal`，字符集 utf8mb4。

### 3.1 category（商品分类）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK AUTO_INCREMENT | 主键 |
| name | VARCHAR(32) | NOT NULL | 分类名 |
| sort | INT | DEFAULT 0 | 排序 |
| create_time | DATETIME | | 创建时间 |
| update_time | DATETIME | | 更新时间 |

### 3.2 product（轻食商品）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK AUTO_INCREMENT | 主键 |
| name | VARCHAR(64) | NOT NULL | 商品名 |
| category_id | INT | NOT NULL, INDEX | 分类FK |
| price | DECIMAL(10,2) | NOT NULL | 单价 |
| stock | INT | DEFAULT 0 | 库存(-1=无限) |
| image | VARCHAR(255) | | OSS图片URL |
| description | VARCHAR(512) | | 描述 |
| status | TINYINT | DEFAULT 1 | 1=上架 0=下架 |
| create_time | DATETIME | | |
| update_time | DATETIME | | |

### 3.3 user（用户）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK AUTO_INCREMENT | 主键 |
| username | VARCHAR(32) | NOT NULL UNIQUE | 账号 |
| password | VARCHAR(64) | NOT NULL | 密码 |
| name | VARCHAR(32) | NOT NULL | 姓名 |
| gender | TINYINT | | 1=男 2=女 |
| phone | VARCHAR(20) | | 手机号 |
| address | VARCHAR(255) | | 默认地址 |
| role | TINYINT | DEFAULT 1 | 1=学生 2=管理员 |
| create_time | DATETIME | | |
| update_time | DATETIME | | |

### 3.4 order（订单主表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK AUTO_INCREMENT | 主键 |
| order_no | VARCHAR(32) | NOT NULL UNIQUE | 订单编号 |
| user_id | INT | NOT NULL, INDEX | 用户FK |
| pickup_method | TINYINT | NOT NULL | 1=自取 2=配送 |
| address | VARCHAR(255) | | 配送地址 |
| total_price | DECIMAL(10,2) | NOT NULL | 总价 |
| status | TINYINT | DEFAULT 1 | 1待接单 2已接单 3已完成 4已取消 |
| remark | VARCHAR(255) | | 备注 |
| create_time | DATETIME | | |
| update_time | DATETIME | | |

### 3.5 order_item（订单明细）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK AUTO_INCREMENT | 主键 |
| order_id | INT | NOT NULL, INDEX | 订单FK |
| product_id | INT | NOT NULL | 商品FK |
| product_name | VARCHAR(64) | NOT NULL | 商品名冗余 |
| price | DECIMAL(10,2) | NOT NULL | 下单价 |
| quantity | INT | NOT NULL | 数量 |

### 3.6 operation_log / system_log

保留原结构，见表名映射。

### 建库脚本

位于 `web-ai-project03/sql/light_meal.sql`。

---

## 4. 后端 API 设计

### 4.1 管理端 API

**认证**  
`POST /login` — 登录，返回 `{token, name, role}`，role=2 进入管理端

**商品分类 `/categories`**

| Method | Path | 说明 |
|--------|------|------|
| GET | /categories | 全量列表 |
| GET | /categories/{id} | 详情 |
| POST | /categories | 新增 |
| PUT | /categories | 修改 |
| DELETE | /categories?id= | 删除 |

**商品管理 `/products`**

| Method | Path | 说明 |
|--------|------|------|
| GET | /products | 分页列表(name, categoryId, status 筛选) |
| GET | /products/list | 全部(下拉用) |
| GET | /products/{id} | 详情 |
| POST | /products | 新增 |
| PUT | /products | 修改 |
| DELETE | /products?ids= | 批量删除 |

**订单管理 `/orders`**

| Method | Path | 说明 |
|--------|------|------|
| GET | /orders | 分页列表(status, pickupMethod, orderNo 筛选) |
| GET | /orders/{id} | 详情(含orderItem[]) |
| PUT | /orders/{id}/status | 更新状态(body: {status}) |

**用户管理 `/users`**

| Method | Path | 说明 |
|--------|------|------|
| GET | /users | 分页列表(name, phone 筛选, role=1) |
| GET | /users/{id} | 详情 |
| POST | /users | 新增 |
| PUT | /users | 修改 |
| DELETE | /users?ids= | 批量删除 |

**经营统计 `/stats`**

| Method | Path | 说明 |
|--------|------|------|
| GET | /stats/orderCount | 各状态订单量 |
| GET | /stats/salesByCategory | 各分类销售额 |
| GET | /stats/topProducts | 热销商品 Top10 |

**文件上传 `/upload`**
`POST /upload` — 同原逻辑，上传至 Aliyun OSS

### 4.2 学生端 API（后续开发）

| Method | Path | 说明 |
|--------|------|------|
| GET | /student/products | 浏览上架商品 |
| POST | /student/orders | 下单 |
| GET | /student/orders | 我的订单 |
| GET | /student/orders/{id} | 订单详情 |
| PUT | /student/orders/{id}/cancel | 取消订单 |

---

## 5. 前端设计

### 5.1 路由结构

```
/login                    登录页
/ (Layout)                管理端布局
  /index                  首页（数据概览卡片）
  /category               商品分类管理
  /product                商品管理
  /order                  订单列表
  /order/detail/:id       订单详情
  /user                   用户管理
  /stats                  经营统计(ECharts)
```

### 5.2 页面改造程度

| 页面 | 程度 | 说明 |
|------|------|------|
| 登录 | 轻 | 换标题/logo |
| 布局 | 中 | 换标题、侧边栏菜单结构 |
| 首页 | 重 | 从静态图 → 数据概览卡片 |
| 分类管理 | 轻 | 加 sort 排序字段 |
| 商品管理 | 中 | 字段替换: price/stock/categoryId/status |
| 订单管理 | 重 | 新业务: 列表 + 状态流转 |
| 订单详情 | 新 | 订单信息 + 明细列表 |
| 用户管理 | 中 | 加 password/address 字段 |
| 经营统计 | 重 | ECharts 图表 |

### 5.3 侧边栏菜单

```
🏠 首页
🛒 商品管理
   ├── 商品分类
   └── 轻食商品
📋 订单管理
   ├── 订单列表
   └── 订单详情 (:id 动态)
👤 用户管理
   └── 学生用户
📊 经营统计
```

### 5.4 ECharts 统计页

- 订单状态分布（饼图）
- 各分类销售额（柱状图）
- 热销商品 Top10（横向柱状图）

---

## 6. 认证与安全

- JWT Token，密钥 "SVRIRUlNQQ=="（后续改为环境变量）
- 12 小时过期
- 前端 localStorage 存储 `{token, name, role}`
- role=2 进入管理端，role=1 进入学生端（预留）
- TokenInterceptor 需启用（原项目已实现但被注释，本次重构中恢复并改为按 role 鉴权）
- 管理端 API 仅允许 role=2
- 学生端 API 仅允许 role=1

---

## 7. 实现顺序

| 阶段 | 内容 | 依赖 |
|------|------|------|
| **Phase 1 建库** | 执行 light_meal.sql 建库建表 | 无 |
| **Phase 2 后端POJO** | 新建/修改 tlias-pojo 实体类 | Phase 1 |
| **Phase 3 后端Mapper** | Mapper 接口 + XML | Phase 2 |
| **Phase 4 后端Service** | Service 层业务逻辑 | Phase 3 |
| **Phase 5 后端Controller** | REST API + TokenInterceptor 启用 | Phase 4 |
| **Phase 6 前端路由** | 路由改造 + 侧边栏 | Phase 5 |
| **Phase 7 前端页面** | 9 个页面逐个改造 | Phase 6 |
| **Phase 8 统计页** | ECharts 图表 | Phase 7 |
| **Phase 9 联调测试** | 前后端联调 + 验证 | Phase 8 |

---

## 8. 不涉及的内容（YAGNI）

- ❌ 真实支付接入
- ❌ 学生端前端（仅定义 API 接口）
- ❌ 短信/邮件通知
- ❌ 微信小程序
- ❌ 优惠券/满减活动
- ❌ 评价系统
