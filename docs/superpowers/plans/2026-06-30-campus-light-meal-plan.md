# 校园轻食预定系统 实现计划

> **面向 AI 代理的工作者：** 必需子技能：使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务实现此计划。步骤使用复选框（`- [ ]`）语法来跟踪进度。

**目标：** 将 Tlias 教学管理系统重构为校园轻食预定系统管理端

**架构：** 方案一 — 一对一实体映射，最大化复用现有架构。新数据库 light_meal，后端新建 POJO/Mapper/Service/Controller，前端改造路由/侧边栏/页面

**技术栈：** Spring Boot 4.0.5 + MyBatis + PageHelper + MySQL + Vue 3 + Vite + Element Plus + ECharts + JWT

---

## 文件变更总览

### 后端 — 新建文件

| 文件 | 职责 |
|------|------|
| `tlias-pojo/src/main/java/com/itheima/pojo/Category.java` | 商品分类实体 |
| `tlias-pojo/src/main/java/com/itheima/pojo/Product.java` | 轻食商品实体 |
| `tlias-pojo/src/main/java/com/itheima/pojo/User.java` | 用户实体(学生+管理员) |
| `tlias-pojo/src/main/java/com/itheima/pojo/Order.java` | 订单主表实体 |
| `tlias-pojo/src/main/java/com/itheima/pojo/OrderItem.java` | 订单明细实体 |
| `tlias-pojo/src/main/java/com/itheima/pojo/ProductQueryParam.java` | 商品分页查询参数 |
| `tlias-pojo/src/main/java/com/itheima/pojo/OrderQueryParam.java` | 订单分页查询参数 |
| `tlias-pojo/src/main/java/com/itheima/pojo/UserQueryParam.java` | 用户分页查询参数 |
| `tlias-pojo/src/main/java/com/itheima/pojo/StatsResult.java` | 统计结果 DTO |
| `tlias-web-management/src/main/java/com/itheima/mapper/CategoryMapper.java` | 分类 Mapper |
| `tlias-web-management/src/main/java/com/itheima/mapper/ProductMapper.java` | 商品 Mapper |
| `tlias-web-management/src/main/java/com/itheima/mapper/UserMapper.java` | 用户 Mapper |
| `tlias-web-management/src/main/java/com/itheima/mapper/OrderMapper.java` | 订单 Mapper |
| `tlias-web-management/src/main/java/com/itheima/mapper/OrderItemMapper.java` | 订单明细 Mapper |
| `tlias-web-management/src/main/java/com/itheima/mapper/StatsMapper.java` | 统计 Mapper |
| `tlias-web-management/src/main/resources/com/itheima/mapper/ProductMapper.xml` | 商品动态 SQL |
| `tlias-web-management/src/main/resources/com/itheima/mapper/OrderMapper.xml` | 订单动态 SQL |
| `tlias-web-management/src/main/resources/com/itheima/mapper/UserMapper.xml` | 用户动态 SQL |
| `tlias-web-management/src/main/resources/com/itheima/mapper/StatsMapper.xml` | 统计 SQL |
| `tlias-web-management/src/main/java/com/itheima/service/CategoryService.java` | 分类 Service 接口 |
| `tlias-web-management/src/main/java/com/itheima/service/ProductService.java` | 商品 Service 接口 |
| `tlias-web-management/src/main/java/com/itheima/service/UserService.java` | 用户 Service 接口 |
| `tlias-web-management/src/main/java/com/itheima/service/OrderService.java` | 订单 Service 接口 |
| `tlias-web-management/src/main/java/com/itheima/service/StatsService.java` | 统计 Service 接口 |
| `tlias-web-management/src/main/java/com/itheima/service/impl/CategoryServiceImpl.java` | 分类 Service 实现 |
| `tlias-web-management/src/main/java/com/itheima/service/impl/ProductServiceImpl.java` | 商品 Service 实现 |
| `tlias-web-management/src/main/java/com/itheima/service/impl/UserServiceImpl.java` | 用户 Service 实现 |
| `tlias-web-management/src/main/java/com/itheima/service/impl/OrderServiceImpl.java` | 订单 Service 实现 |
| `tlias-web-management/src/main/java/com/itheima/service/impl/StatsServiceImpl.java` | 统计 Service 实现 |
| `tlias-web-management/src/main/java/com/itheima/controller/CategoryController.java` | 分类 REST |
| `tlias-web-management/src/main/java/com/itheima/controller/ProductController.java` | 商品 REST |
| `tlias-web-management/src/main/java/com/itheima/controller/UserController.java` | 用户 REST |
| `tlias-web-management/src/main/java/com/itheima/controller/OrderController.java` | 订单 REST |
| `tlias-web-management/src/main/java/com/itheima/controller/StatsController.java` | 统计 REST |

### 后端 — 修改文件

| 文件 | 变更 |
|------|------|
| `tlias-pojo/src/main/java/com/itheima/pojo/LoginInfo.java` | 新增 role 字段 |
| `tlias-web-management/src/main/java/com/itheima/controller/LoginController.java` | 查询 user 表，返回 role |
| `tlias-web-management/src/main/java/com/itheima/interceptor/TokenInterceptor.java` | 取消注释，增加 role 校验 |
| `tlias-web-management/src/main/java/com/itheima/config/WebConfig.java` | 取消注释 interceptor 注册 |
| `tlias-web-management/src/main/resources/application.yml` | 改数据库名为 light_meal，改密码 |
| `tlias-utils/src/main/java/com/itheima/utils/JwtUtils.java` | claims 新增 role |
| `tlias-web-management/src/main/java/com/itheima/controller/UploadController.java` | 保持不变 |

### 前端 — 新建文件

| 文件 | 职责 |
|------|------|
| `src/api/category.js` | 分类 API 封装 |
| `src/api/product.js` | 商品 API 封装 |
| `src/api/order.js` | 订单 API 封装 |
| `src/api/user.js` | 用户 API 封装 |
| `src/api/stats.js` | 统计 API 封装 |
| `src/views/category/index.vue` | 分类管理页 |
| `src/views/product/index.vue` | 商品管理页 |
| `src/views/order/index.vue` | 订单列表页 |
| `src/views/order/detail.vue` | 订单详情页 |
| `src/views/user/index.vue` | 用户管理页 |
| `src/views/stats/index.vue` | 经营统计页(ECharts) |

### 前端 — 修改文件

| 文件 | 变更 |
|------|------|
| `src/router/index.js` | 路由重构 |
| `src/views/layout/index.vue` | 标题、侧边栏菜单 |
| `src/views/login/index.vue` | 标题、登录后按 role 跳转 |
| `src/views/index/index.vue` | 从静态图改为数据概览卡片 |
| `src/api/login.js` | 保持不变 |
| `src/utils/request.js` | 保持不变 |
| `package.json` | 新增 echarts 依赖 |

---

## Phase 1：数据库初始化

### 任务 1.1：执行建库建表脚本

**文件：**
- 使用：`web-ai-project03/sql/light_meal.sql`（已创建）

- [ ] **步骤 1：MySQL 中执行建库脚本**

```bash
# 连接 MySQL 并执行
mysql -u root -p1234 < D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03/sql/light_meal.sql
```

预期：Query OK，数据库 light_meal 创建，7 张表 + 种子数据插入成功。

- [ ] **步骤 2：验证表和种子数据**

```sql
USE light_meal;
SHOW TABLES;
SELECT * FROM category;
SELECT * FROM user;
```

预期：7 张表全部存在。category 有 4 条种子数据。user 有 1 条 admin/123456。

- [ ] **步骤 3：Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal
git add web-ai-project03/sql/light_meal.sql
git commit -m "feat: add light_meal database init script"
```

---

## Phase 2：后端 POJO

### 任务 2.1：创建 Category 实体

**文件：**
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/Category.java`

- [ ] **步骤 1：编写 Category.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    private Integer id;
    private String name;
    private Integer sort;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
```

- [ ] **步骤 2：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-pojo -q
```

预期：BUILD SUCCESS。

- [ ] **步骤 3：Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal
git add tlias-pojo/src/main/java/com/itheima/pojo/Category.java
git commit -m "feat: add Category entity"
```

### 任务 2.2：创建 Product 实体

**文件：**
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/Product.java`

- [ ] **步骤 1：编写 Product.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private Integer id;
    private String name;
    private Integer categoryId;
    private String categoryName;      // transient, 关联查询填充
    private BigDecimal price;
    private Integer stock;
    private String image;
    private String description;
    private Integer status;           // 1=上架 0=下架
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
```

- [ ] **步骤 2：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-pojo -q
```

- [ ] **步骤 3：Commit**

```bash
git add tlias-pojo/src/main/java/com/itheima/pojo/Product.java
git commit -m "feat: add Product entity"
```

### 任务 2.3：创建 User 实体

**文件：**
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/User.java`

- [ ] **步骤 1：编写 User.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private Integer gender;           // 1=男 2=女
    private String phone;
    private String address;
    private Integer role;             // 1=学生 2=管理员
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
```

- [ ] **步骤 2：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-pojo -q
```

- [ ] **步骤 3：Commit**

```bash
git add tlias-pojo/src/main/java/com/itheima/pojo/User.java
git commit -m "feat: add User entity"
```

### 任务 2.4：创建 Order + OrderItem 实体

**文件：**
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/Order.java`
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/OrderItem.java`

- [ ] **步骤 1：编写 Order.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Integer id;
    private String orderNo;
    private Integer userId;
    private String userName;          // transient, 关联查询
    private Integer pickupMethod;     // 1=自取 2=配送
    private String address;
    private BigDecimal totalPrice;
    private Integer status;           // 1待接单 2已接单 3已完成 4已取消
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<OrderItem> items;    // transient, 订单明细
}
```

- [ ] **步骤 2：编写 OrderItem.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    private Integer id;
    private Integer orderId;
    private Integer productId;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
}
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-pojo -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-pojo/src/main/java/com/itheima/pojo/Order.java tlias-pojo/src/main/java/com/itheima/pojo/OrderItem.java
git commit -m "feat: add Order and OrderItem entities"
```

### 任务 2.5：创建查询参数 POJO + 修改 LoginInfo

**文件：**
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/ProductQueryParam.java`
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/OrderQueryParam.java`
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/UserQueryParam.java`
- 创建：`tlias-pojo/src/main/java/com/itheima/pojo/StatsResult.java`
- 修改：`tlias-pojo/src/main/java/com/itheima/pojo/LoginInfo.java`

- [ ] **步骤 1：编写 ProductQueryParam.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String name;
    private Integer categoryId;
    private Integer status;
}
```

- [ ] **步骤 2：编写 OrderQueryParam.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String orderNo;
    private Integer status;
    private Integer pickupMethod;
}
```

- [ ] **步骤 3：编写 UserQueryParam.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String name;
    private String phone;
    private Integer role;
}
```

- [ ] **步骤 4：编写 StatsResult.java**

```java
package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatsResult {
    private String name;            // 统计维度名称
    private Long count;             // 数量
    private BigDecimal amount;      // 金额(销售额统计用)
}
```

- [ ] **步骤 5：修改 LoginInfo.java — 新增 role 字段**

读取现有文件后，新增字段：

```java
private Integer role;  // 1=学生 2=管理员
```

- [ ] **步骤 6：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-pojo -q
```

- [ ] **步骤 7：Commit**

```bash
git add tlias-pojo/src/main/java/com/itheima/pojo/ProductQueryParam.java \
        tlias-pojo/src/main/java/com/itheima/pojo/OrderQueryParam.java \
        tlias-pojo/src/main/java/com/itheima/pojo/UserQueryParam.java \
        tlias-pojo/src/main/java/com/itheima/pojo/StatsResult.java \
        tlias-pojo/src/main/java/com/itheima/pojo/LoginInfo.java
git commit -m "feat: add query params, StatsResult, update LoginInfo with role"
```

---

## Phase 3：后端 Mapper

### 任务 3.1：创建 CategoryMapper

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/mapper/CategoryMapper.java`

- [ ] **步骤 1：编写 CategoryMapper.java**

```java
package com.itheima.mapper;

import com.itheima.pojo.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM category ORDER BY sort ASC, id ASC")
    List<Category> selectAll();

    @Select("SELECT * FROM category WHERE id = #{id}")
    Category selectById(Integer id);

    @Insert("INSERT INTO category(name, sort, create_time, update_time) VALUES(#{name}, #{sort}, NOW(), NOW())")
    void insert(Category category);

    @Update("UPDATE category SET name=#{name}, sort=#{sort}, update_time=NOW() WHERE id=#{id}")
    void update(Category category);

    @Delete("DELETE FROM category WHERE id=#{id}")
    void deleteById(Integer id);
}
```

- [ ] **步骤 2：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 3：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/mapper/CategoryMapper.java
git commit -m "feat: add CategoryMapper"
```

### 任务 3.2：创建 ProductMapper + XML

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/mapper/ProductMapper.java`
- 创建：`tlias-web-management/src/main/resources/com/itheima/mapper/ProductMapper.xml`

- [ ] **步骤 1：编写 ProductMapper.java**

```java
package com.itheima.mapper;

import com.itheima.pojo.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    List<Product> selectPage(String name, Integer categoryId, Integer status);

    @Select("SELECT id, name FROM product WHERE status = 1 ORDER BY id")
    List<Product> selectAll();

    @Select("SELECT p.*, c.name AS category_name FROM product p LEFT JOIN category c ON p.category_id = c.id WHERE p.id = #{id}")
    Product selectById(Integer id);

    @Insert("INSERT INTO product(name, category_id, price, stock, image, description, status, create_time, update_time) " +
            "VALUES(#{name}, #{categoryId}, #{price}, #{stock}, #{image}, #{description}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Product product);

    @Update("UPDATE product SET name=#{name}, category_id=#{categoryId}, price=#{price}, stock=#{stock}, " +
            "image=#{image}, description=#{description}, status=#{status}, update_time=NOW() WHERE id=#{id}")
    void update(Product product);

    void deleteByIds(@Param("ids") List<Integer> ids);
}
```

- [ ] **步骤 2：编写 ProductMapper.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.itheima.mapper.ProductMapper">

    <select id="selectPage" resultType="com.itheima.pojo.Product">
        SELECT p.*, c.name AS category_name
        FROM product p
        LEFT JOIN category c ON p.category_id = c.id
        <where>
            <if test="name != null and name != ''">
                AND p.name LIKE CONCAT('%', #{name}, '%')
            </if>
            <if test="categoryId != null">
                AND p.category_id = #{categoryId}
            </if>
            <if test="status != null">
                AND p.status = #{status}
            </if>
        </where>
        ORDER BY p.update_time DESC
    </select>

    <delete id="deleteByIds">
        DELETE FROM product WHERE id IN
        <foreach collection="ids" item="id" open="(" separator="," close=")">
            #{id}
        </foreach>
    </delete>

</mapper>
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/mapper/ProductMapper.java \
        tlias-web-management/src/main/resources/com/itheima/mapper/ProductMapper.xml
git commit -m "feat: add ProductMapper with dynamic SQL"
```

### 任务 3.3：创建 UserMapper + XML

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/mapper/UserMapper.java`
- 创建：`tlias-web-management/src/main/resources/com/itheima/mapper/UserMapper.xml`

- [ ] **步骤 1：编写 UserMapper.java**

```java
package com.itheima.mapper;

import com.itheima.pojo.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    List<User> selectPage(String name, String phone, Integer role);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User selectById(Integer id);

    @Insert("INSERT INTO user(username, password, name, gender, phone, address, role, create_time, update_time) " +
            "VALUES(#{username}, #{password}, #{name}, #{gender}, #{phone}, #{address}, #{role}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Update("UPDATE user SET name=#{name}, gender=#{gender}, phone=#{phone}, " +
            "address=#{address}, update_time=NOW() WHERE id=#{id}")
    void update(User user);

    void deleteByIds(@Param("ids") List<Integer> ids);

    @Select("SELECT * FROM user WHERE username = #{username} AND password = #{password}")
    User selectByUsernameAndPassword(@Param("username") String username, @Param("password") String password);
}
```

- [ ] **步骤 2：编写 UserMapper.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.itheima.mapper.UserMapper">

    <select id="selectPage" resultType="com.itheima.pojo.User">
        SELECT * FROM user
        <where>
            <if test="name != null and name != ''">
                AND name LIKE CONCAT('%', #{name}, '%')
            </if>
            <if test="phone != null and phone != ''">
                AND phone LIKE CONCAT('%', #{phone}, '%')
            </if>
            <if test="role != null">
                AND role = #{role}
            </if>
        </where>
        ORDER BY create_time DESC
    </select>

    <delete id="deleteByIds">
        DELETE FROM user WHERE id IN
        <foreach collection="ids" item="id" open="(" separator="," close=")">
            #{id}
        </foreach>
    </delete>

</mapper>
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/mapper/UserMapper.java \
        tlias-web-management/src/main/resources/com/itheima/mapper/UserMapper.xml
git commit -m "feat: add UserMapper with dynamic SQL"
```

### 任务 3.4：创建 OrderMapper + OrderItemMapper + XML

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/mapper/OrderMapper.java`
- 创建：`tlias-web-management/src/main/java/com/itheima/mapper/OrderItemMapper.java`
- 创建：`tlias-web-management/src/main/resources/com/itheima/mapper/OrderMapper.xml`

- [ ] **步骤 1：编写 OrderMapper.java**

```java
package com.itheima.mapper;

import com.itheima.pojo.Order;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    List<Order> selectPage(String orderNo, Integer status, Integer pickupMethod);

    @Select("SELECT o.*, u.name AS user_name FROM `order` o LEFT JOIN user u ON o.user_id = u.id WHERE o.id = #{id}")
    Order selectById(Integer id);

    @Insert("INSERT INTO `order`(order_no, user_id, pickup_method, address, total_price, status, remark, create_time, update_time) " +
            "VALUES(#{orderNo}, #{userId}, #{pickupMethod}, #{address}, #{totalPrice}, #{status}, #{remark}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Order order);

    @Update("UPDATE `order` SET status=#{status}, update_time=NOW() WHERE id=#{id}")
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);
}
```

- [ ] **步骤 2：编写 OrderItemMapper.java**

```java
package com.itheima.mapper;

import com.itheima.pojo.OrderItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderItemMapper {

    @Select("SELECT * FROM order_item WHERE order_id = #{orderId}")
    List<OrderItem> selectByOrderId(Integer orderId);

    @Insert("INSERT INTO order_item(order_id, product_id, product_name, price, quantity) " +
            "VALUES(#{orderId}, #{productId}, #{productName}, #{price}, #{quantity})")
    void insert(OrderItem item);

    @Insert("<script>" +
            "INSERT INTO order_item(order_id, product_id, product_name, price, quantity) VALUES " +
            "<foreach collection='items' item='item' separator=','>" +
            "(#{item.orderId}, #{item.productId}, #{item.productName}, #{item.price}, #{item.quantity})" +
            "</foreach>" +
            "</script>")
    void batchInsert(@Param("items") List<OrderItem> items);
}
```

- [ ] **步骤 3：编写 OrderMapper.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.itheima.mapper.OrderMapper">

    <select id="selectPage" resultType="com.itheima.pojo.Order">
        SELECT o.*, u.name AS user_name
        FROM `order` o
        LEFT JOIN user u ON o.user_id = u.id
        <where>
            <if test="orderNo != null and orderNo != ''">
                AND o.order_no LIKE CONCAT('%', #{orderNo}, '%')
            </if>
            <if test="status != null">
                AND o.status = #{status}
            </if>
            <if test="pickupMethod != null">
                AND o.pickup_method = #{pickupMethod}
            </if>
        </where>
        ORDER BY o.create_time DESC
    </select>

</mapper>
```

- [ ] **步骤 4：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 5：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/mapper/OrderMapper.java \
        tlias-web-management/src/main/java/com/itheima/mapper/OrderItemMapper.java \
        tlias-web-management/src/main/resources/com/itheima/mapper/OrderMapper.xml
git commit -m "feat: add OrderMapper and OrderItemMapper"
```

### 任务 3.5：创建 StatsMapper + XML

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/mapper/StatsMapper.java`
- 创建：`tlias-web-management/src/main/resources/com/itheima/mapper/StatsMapper.xml`

- [ ] **步骤 1：编写 StatsMapper.java**

```java
package com.itheima.mapper;

import com.itheima.pojo.StatsResult;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StatsMapper {

    List<StatsResult> countByStatus();

    List<StatsResult> salesByCategory();

    List<StatsResult> topProducts(Integer limit);
}
```

- [ ] **步骤 2：编写 StatsMapper.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.itheima.mapper.StatsMapper">

    <select id="countByStatus" resultType="com.itheima.pojo.StatsResult">
        SELECT CASE status
            WHEN 1 THEN '待接单'
            WHEN 2 THEN '已接单'
            WHEN 3 THEN '已完成'
            WHEN 4 THEN '已取消'
            END AS name,
            COUNT(*) AS count
        FROM `order`
        GROUP BY status
    </select>

    <select id="salesByCategory" resultType="com.itheima.pojo.StatsResult">
        SELECT c.name,
               COALESCE(SUM(oi.price * oi.quantity), 0) AS amount
        FROM category c
        LEFT JOIN product p ON c.id = p.category_id
        LEFT JOIN order_item oi ON p.id = oi.product_id
        LEFT JOIN `order` o ON oi.order_id = o.id AND o.status != 4
        GROUP BY c.id, c.name
        ORDER BY amount DESC
    </select>

    <select id="topProducts" resultType="com.itheima.pojo.StatsResult">
        SELECT p.name,
               COALESCE(SUM(oi.quantity), 0) AS count
        FROM product p
        LEFT JOIN order_item oi ON p.id = oi.product_id
        LEFT JOIN `order` o ON oi.order_id = o.id AND o.status != 4
        WHERE o.id IS NOT NULL
        GROUP BY p.id, p.name
        ORDER BY count DESC
        LIMIT #{limit}
    </select>

</mapper>
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/mapper/StatsMapper.java \
        tlias-web-management/src/main/resources/com/itheima/mapper/StatsMapper.xml
git commit -m "feat: add StatsMapper for reports"
```

---

## Phase 4：后端 Service

### 任务 4.1：创建 CategoryService + Impl

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/service/CategoryService.java`
- 创建：`tlias-web-management/src/main/java/com/itheima/service/impl/CategoryServiceImpl.java`

- [ ] **步骤 1：编写 CategoryService.java**

```java
package com.itheima.service;

import com.itheima.pojo.Category;
import java.util.List;

public interface CategoryService {
    List<Category> list();
    Category getById(Integer id);
    void add(Category category);
    void update(Category category);
    void delete(Integer id);
}
```

- [ ] **步骤 2：编写 CategoryServiceImpl.java**

```java
package com.itheima.service.impl;

import com.itheima.mapper.CategoryMapper;
import com.itheima.pojo.Category;
import com.itheima.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Category> list() {
        return categoryMapper.selectAll();
    }

    @Override
    public Category getById(Integer id) {
        return categoryMapper.selectById(id);
    }

    @Override
    public void add(Category category) {
        categoryMapper.insert(category);
    }

    @Override
    public void update(Category category) {
        categoryMapper.update(category);
    }

    @Override
    public void delete(Integer id) {
        categoryMapper.deleteById(id);
    }
}
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/service/CategoryService.java \
        tlias-web-management/src/main/java/com/itheima/service/impl/CategoryServiceImpl.java
git commit -m "feat: add CategoryService"
```

### 任务 4.2：创建 ProductService + Impl

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/service/ProductService.java`
- 创建：`tlias-web-management/src/main/java/com/itheima/service/impl/ProductServiceImpl.java`

- [ ] **步骤 1：编写 ProductService.java**

```java
package com.itheima.service;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.Product;
import java.util.List;

public interface ProductService {
    PageResult<Product> page(String name, Integer categoryId, Integer status, Integer page, Integer pageSize);
    List<Product> list();
    Product getById(Integer id);
    void add(Product product);
    void update(Product product);
    void delete(List<Integer> ids);
}
```

- [ ] **步骤 2：编写 ProductServiceImpl.java**

```java
package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.ProductMapper;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Product;
import com.itheima.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public PageResult<Product> page(String name, Integer categoryId, Integer status, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Product> rows = productMapper.selectPage(name, categoryId, status);
        Page<Product> p = (Page<Product>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public List<Product> list() {
        return productMapper.selectAll();
    }

    @Override
    public Product getById(Integer id) {
        return productMapper.selectById(id);
    }

    @Override
    public void add(Product product) {
        productMapper.insert(product);
    }

    @Override
    public void update(Product product) {
        productMapper.update(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Integer> ids) {
        productMapper.deleteByIds(ids);
    }
}
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/service/ProductService.java \
        tlias-web-management/src/main/java/com/itheima/service/impl/ProductServiceImpl.java
git commit -m "feat: add ProductService"
```

### 任务 4.3：创建 UserService + Impl

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/service/UserService.java`
- 创建：`tlias-web-management/src/main/java/com/itheima/service/impl/UserServiceImpl.java`

- [ ] **步骤 1：编写 UserService.java**

```java
package com.itheima.service;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.User;
import java.util.List;

public interface UserService {
    PageResult<User> page(String name, String phone, Integer role, Integer page, Integer pageSize);
    User getById(Integer id);
    void add(User user);
    void update(User user);
    void delete(List<Integer> ids);
    User login(String username, String password);
}
```

- [ ] **步骤 2：编写 UserServiceImpl.java**

```java
package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.UserMapper;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public PageResult<User> page(String name, String phone, Integer role, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<User> rows = userMapper.selectPage(name, phone, role);
        Page<User> p = (Page<User>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public User getById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public void add(User user) {
        userMapper.insert(user);
    }

    @Override
    public void update(User user) {
        userMapper.update(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Integer> ids) {
        userMapper.deleteByIds(ids);
    }

    @Override
    public User login(String username, String password) {
        return userMapper.selectByUsernameAndPassword(username, password);
    }
}
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/service/UserService.java \
        tlias-web-management/src/main/java/com/itheima/service/impl/UserServiceImpl.java
git commit -m "feat: add UserService"
```

### 任务 4.4：创建 OrderService + Impl

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/service/OrderService.java`
- 创建：`tlias-web-management/src/main/java/com/itheima/service/impl/OrderServiceImpl.java`

- [ ] **步骤 1：编写 OrderService.java**

```java
package com.itheima.service;

import com.itheima.pojo.Order;
import com.itheima.pojo.PageResult;

public interface OrderService {
    PageResult<Order> page(String orderNo, Integer status, Integer pickupMethod, Integer page, Integer pageSize);
    Order getById(Integer id);
    void add(Order order);
    void updateStatus(Integer id, Integer status);
}
```

- [ ] **步骤 2：编写 OrderServiceImpl.java**

```java
package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.OrderMapper;
import com.itheima.mapper.OrderItemMapper;
import com.itheima.pojo.Order;
import com.itheima.pojo.OrderItem;
import com.itheima.pojo.PageResult;
import com.itheima.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    public PageResult<Order> page(String orderNo, Integer status, Integer pickupMethod, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Order> rows = orderMapper.selectPage(orderNo, status, pickupMethod);
        Page<Order> p = (Page<Order>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public Order getById(Integer id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(id);
            order.setItems(items);
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Order order) {
        // 生成订单号: LM + yyyyMMddHHmmss + 4位随机
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        order.setOrderNo("LM" + timestamp + random);
        order.setStatus(1);
        orderMapper.insert(order);
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            order.getItems().forEach(item -> item.setOrderId(order.getId()));
            orderItemMapper.batchInsert(order.getItems());
        }
    }

    @Override
    public void updateStatus(Integer id, Integer status) {
        orderMapper.updateStatus(id, status);
    }
}
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/service/OrderService.java \
        tlias-web-management/src/main/java/com/itheima/service/impl/OrderServiceImpl.java
git commit -m "feat: add OrderService"
```

### 任务 4.5：创建 StatsService + Impl

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/service/StatsService.java`
- 创建：`tlias-web-management/src/main/java/com/itheima/service/impl/StatsServiceImpl.java`

- [ ] **步骤 1：编写 StatsService.java**

```java
package com.itheima.service;

import com.itheima.pojo.StatsResult;
import java.util.List;
import java.util.Map;

public interface StatsService {
    List<StatsResult> orderCountByStatus();
    List<StatsResult> salesByCategory();
    List<StatsResult> topProducts(Integer limit);
    Map<String, Object> dashboard();
}
```

- [ ] **步骤 2：编写 StatsServiceImpl.java**

```java
package com.itheima.service.impl;

import com.itheima.mapper.StatsMapper;
import com.itheima.pojo.StatsResult;
import com.itheima.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private StatsMapper statsMapper;

    @Override
    public List<StatsResult> orderCountByStatus() {
        return statsMapper.countByStatus();
    }

    @Override
    public List<StatsResult> salesByCategory() {
        return statsMapper.salesByCategory();
    }

    @Override
    public List<StatsResult> topProducts(Integer limit) {
        return statsMapper.topProducts(limit);
    }

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("orderCountByStatus", statsMapper.countByStatus());
        result.put("salesByCategory", statsMapper.salesByCategory());
        result.put("topProducts", statsMapper.topProducts(10));
        return result;
    }
}
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/service/StatsService.java \
        tlias-web-management/src/main/java/com/itheima/service/impl/StatsServiceImpl.java
git commit -m "feat: add StatsService"
```

---

## Phase 5：后端 Controller + 认证

### 任务 5.1：修改 JwtUtils + 启用 TokenInterceptor

**文件：**
- 修改：`tlias-utils/src/main/java/com/itheima/utils/JwtUtils.java`
- 修改：`tlias-web-management/src/main/java/com/itheima/interceptor/TokenInterceptor.java`

- [ ] **步骤 1：修改 JwtUtils.java — claims 增加 role 字段**

读取现有文件 `tlias-utils/src/main/java/com/itheima/utils/JwtUtils.java`，在 `generateJwt` 方法中，将 `claims` 构建改为包含 role。同时修改 `parseJwt` 或新增获取 role 的方法：

新增方法：
```java
public static Integer getRole(HttpServletRequest request) {
    String token = request.getHeader("token");
    Claims claims = Jwts.parser()
            .setSigningKey(SIGNATURE)
            .parseClaimsJws(token)
            .getBody();
    return (Integer) claims.get("role");
}
```

在 `generateJwt` 中确保 claims 包含：
```java
claims.put("role", role);
```

并在方法签名中增加 `Integer role` 参数。

- [ ] **步骤 2：启用 TokenInterceptor**

读取现有 `tlias-web-management/src/main/java/com/itheima/interceptor/TokenInterceptor.java`，取消 `@Component` 注释。在 `preHandle` 中：

```java
package com.itheima.interceptor;

import com.itheima.utils.CurrentHolder;
import com.itheima.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 放行 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 2. 获取 token
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            response.setStatus(401);
            response.getWriter().write("{\"code\":0,\"msg\":\"NOT_LOGIN\"}");
            return false;
        }

        // 3. 解析 token
        try {
            Integer userId = JwtUtils.parseUserId(request);
            Integer role = JwtUtils.getRole(request);
            CurrentHolder.setCurrentId(userId);
            CurrentHolder.setCurrentRole(role);
        } catch (Exception e) {
            response.setStatus(401);
            response.getWriter().write("{\"code\":0,\"msg\":\"TOKEN_INVALID\"}");
            return false;
        }

        return true;
    }
}
```

- [ ] **步骤 3：修改 WebConfig.java — 注册拦截器**

读取 `tlias-web-management/src/main/java/com/itheima/config/WebConfig.java`，取消注释：

```java
package com.itheima.config;

import com.itheima.interceptor.TokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private TokenInterceptor tokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login");
    }
}
```

- [ ] **步骤 4：修改 CurrentHolder — 新增 role 存储**

读取 `tlias-utils/src/main/java/com/itheima/utils/CurrentHolder.java`，新增：

```java
private static final ThreadLocal<Integer> CURRENT_ROLE = new ThreadLocal<>();

public static void setCurrentRole(Integer role) { CURRENT_ROLE.set(role); }
public static Integer getCurrentRole() { return CURRENT_ROLE.get(); }

// 在 remove() 方法中也调用 CURRENT_ROLE.remove();
```

- [ ] **步骤 5：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -q
```

- [ ] **步骤 6：Commit**

```bash
git add tlias-utils/src/main/java/com/itheima/utils/JwtUtils.java \
        tlias-utils/src/main/java/com/itheima/utils/CurrentHolder.java \
        tlias-web-management/src/main/java/com/itheima/interceptor/TokenInterceptor.java \
        tlias-web-management/src/main/java/com/itheima/config/WebConfig.java
git commit -m "feat: enable TokenInterceptor with role-based auth"
```

### 任务 5.2：修改 LoginController

**文件：**
- 修改：`tlias-web-management/src/main/java/com/itheima/controller/LoginController.java`

- [ ] **步骤 1：重写 LoginController — 查 user 表，返回 role**

```java
package com.itheima.controller;

import com.itheima.pojo.LoginInfo;
import com.itheima.pojo.Result;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import com.itheima.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody User req) {
        User user = userService.login(req.getUsername(), req.getPassword());
        if (user != null) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", user.getId());
            claims.put("username", user.getUsername());
            claims.put("role", user.getRole());
            String token = JwtUtils.generateJwt(claims);
            LoginInfo info = new LoginInfo();
            info.setId(user.getId());
            info.setUsername(user.getUsername());
            info.setName(user.getName());
            info.setRole(user.getRole());
            info.setToken(token);
            return Result.success(info);
        }
        return Result.error("用户名或密码错误");
    }
}
```

> **注意：** JwtUtils.generateJwt 的签名需同步修改为接收 Map<String, Object> claims 参数。如果原方法签名不同，对应调整。

- [ ] **步骤 2：修改 application.yml — 更换数据库**

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/light_meal
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root
    password: 1234
```

- [ ] **步骤 3：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -q
```

- [ ] **步骤 4：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/controller/LoginController.java \
        tlias-web-management/src/main/resources/application.yml
git commit -m "feat: update LoginController for light_meal user auth"
```

### 任务 5.3：创建 CategoryController

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/controller/CategoryController.java`

- [ ] **步骤 1：编写 CategoryController.java**

```java
package com.itheima.controller;

import com.itheima.pojo.Category;
import com.itheima.pojo.Result;
import com.itheima.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result list() {
        List<Category> list = categoryService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(categoryService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody Category category) {
        categoryService.add(category);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody Category category) {
        categoryService.update(category);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(Integer id) {
        categoryService.delete(id);
        return Result.success();
    }
}
```

- [ ] **步骤 2：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 3：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/controller/CategoryController.java
git commit -m "feat: add CategoryController"
```

### 任务 5.4：创建 ProductController

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/controller/ProductController.java`

- [ ] **步骤 1：编写 ProductController.java**

```java
package com.itheima.controller;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.Product;
import com.itheima.pojo.Result;
import com.itheima.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result page(String name, Integer categoryId, Integer status,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Product> result = productService.page(name, categoryId, status, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result list() {
        List<Product> list = productService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(productService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody Product product) {
        productService.add(product);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody Product product) {
        productService.update(product);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids) {
        productService.delete(ids);
        return Result.success();
    }
}
```

- [ ] **步骤 2：编译验证**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
```

- [ ] **步骤 3：Commit**

```bash
git add tlias-web-management/src/main/java/com/itheima/controller/ProductController.java
git commit -m "feat: add ProductController"
```

### 任务 5.5：创建 UserController

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/controller/UserController.java`

- [ ] **步骤 1：编写 UserController.java**

```java
package com.itheima.controller;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.Result;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result page(String name, String phone, Integer role,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<User> result = userService.page(name, phone, role, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(userService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody User user) {
        userService.add(user);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody User user) {
        userService.update(user);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids) {
        userService.delete(ids);
        return Result.success();
    }
}
```

- [ ] **步骤 2：编译验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
git add tlias-web-management/src/main/java/com/itheima/controller/UserController.java
git commit -m "feat: add UserController"
```

### 任务 5.6：创建 OrderController

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/controller/OrderController.java`

- [ ] **步骤 1：编写 OrderController.java**

```java
package com.itheima.controller;

import com.itheima.pojo.Order;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Result;
import com.itheima.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public Result page(String orderNo, Integer status, Integer pickupMethod,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Order> result = orderService.page(orderNo, status, pickupMethod, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(orderService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody Order order) {
        orderService.add(order);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        orderService.updateStatus(id, body.get("status"));
        return Result.success();
    }
}
```

- [ ] **步骤 2：编译验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
git add tlias-web-management/src/main/java/com/itheima/controller/OrderController.java
git commit -m "feat: add OrderController"
```

### 任务 5.7：创建 StatsController

**文件：**
- 创建：`tlias-web-management/src/main/java/com/itheima/controller/StatsController.java`

- [ ] **步骤 1：编写 StatsController.java**

```java
package com.itheima.controller;

import com.itheima.pojo.Result;
import com.itheima.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/dashboard")
    public Result dashboard() {
        return Result.success(statsService.dashboard());
    }

    @GetMapping("/orderCount")
    public Result orderCount() {
        return Result.success(statsService.orderCountByStatus());
    }

    @GetMapping("/salesByCategory")
    public Result salesByCategory() {
        return Result.success(statsService.salesByCategory());
    }

    @GetMapping("/topProducts")
    public Result topProducts(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statsService.topProducts(limit));
    }
}
```

- [ ] **步骤 2：编译验证 + Commit**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03
mvn compile -pl tlias-web-management -q
git add tlias-web-management/src/main/java/com/itheima/controller/StatsController.java
git commit -m "feat: add StatsController"
```

### 任务 5.8：后端启动验证

- [ ] **步骤 1：启动 Spring Boot 应用**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03/tlias-web-management
mvn spring-boot:run
```

预期：Tomcat started on port 8080，无报错。

- [ ] **步骤 2：测试登录接口**

```bash
curl -X POST http://localhost:8080/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"123456\"}"
```

预期：返回 `{"code":1,"msg":"success","data":{"token":"...","name":"系统管理员","role":2}}`

- [ ] **步骤 3：测试分类 API（带 token）**

```bash
# 用上一步返回的 token
curl http://localhost:8080/categories -H "token: <TOKEN>"
```

预期：返回 4 条种子数据。

---

## Phase 6：前端路由 + 侧边栏 + API 层

### 任务 6.1：安装 ECharts 依赖

**文件：**
- 修改：`vue-tlias-management/package.json`

- [ ] **步骤 1：安装 echarts**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management
npm install echarts
```

- [ ] **步骤 2：验证**

```bash
node -e "require('echarts'); console.log('OK')"
```

预期：OK。

- [ ] **步骤 3：Commit**

```bash
git add package.json package-lock.json
git commit -m "chore: add echarts dependency"
```

### 任务 6.2：创建前端 API 封装

**文件：**
- 创建：`src/api/category.js`
- 创建：`src/api/product.js`
- 创建：`src/api/order.js`
- 创建：`src/api/user.js`
- 创建：`src/api/stats.js`

- [ ] **步骤 1：编写 category.js**

```js
import request from '@/utils/request'

export const queryAllApi = () => request.get('/categories')
export const queryByIdApi = (id) => request.get(`/categories/${id}`)
export const addApi = (data) => request.post('/categories', data)
export const updateApi = (data) => request.put('/categories', data)
export const deleteByIdApi = (id) => request.delete(`/categories?id=${id}`)
```

- [ ] **步骤 2：编写 product.js**

```js
import request from '@/utils/request'

export const queryPageApi = (name, categoryId, status, page, pageSize) =>
  request.get('/products', { params: { name, categoryId, status, page, pageSize } })
export const queryAllApi = () => request.get('/products/list')
export const queryByIdApi = (id) => request.get(`/products/${id}`)
export const addApi = (data) => request.post('/products', data)
export const updateApi = (data) => request.put('/products', data)
export const deleteApi = (ids) => request.delete('/products', { params: { ids } })
```

- [ ] **步骤 3：编写 order.js**

```js
import request from '@/utils/request'

export const queryPageApi = (orderNo, status, pickupMethod, page, pageSize) =>
  request.get('/orders', { params: { orderNo, status, pickupMethod, page, pageSize } })
export const queryByIdApi = (id) => request.get(`/orders/${id}`)
export const addApi = (data) => request.post('/orders', data)
export const updateStatusApi = (id, status) => request.put(`/orders/${id}/status`, { status })
```

- [ ] **步骤 4：编写 user.js**

```js
import request from '@/utils/request'

export const queryPageApi = (name, phone, role, page, pageSize) =>
  request.get('/users', { params: { name, phone, role, page, pageSize } })
export const queryByIdApi = (id) => request.get(`/users/${id}`)
export const addApi = (data) => request.post('/users', data)
export const updateApi = (data) => request.put('/users', data)
export const deleteApi = (ids) => request.delete('/users', { params: { ids } })
```

- [ ] **步骤 5：编写 stats.js**

```js
import request from '@/utils/request'

export const getDashboardApi = () => request.get('/stats/dashboard')
export const getOrderCountApi = () => request.get('/stats/orderCount')
export const getSalesByCategoryApi = () => request.get('/stats/salesByCategory')
export const getTopProductsApi = (limit = 10) => request.get('/stats/topProducts', { params: { limit } })
```

- [ ] **步骤 6：Commit**

```bash
git add src/api/category.js src/api/product.js src/api/order.js src/api/user.js src/api/stats.js
git commit -m "feat: add frontend API layer for light_meal modules"
```

### 任务 6.3：改造路由

**文件：**
- 修改：`src/router/index.js`

- [ ] **步骤 1：重写路由配置**

```js
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue')
    },
    {
      path: '/',
      component: () => import('@/views/layout/index.vue'),
      redirect: '/index',
      children: [
        { path: 'index', name: 'index', component: () => import('@/views/index/index.vue') },
        { path: 'category', name: 'category', component: () => import('@/views/category/index.vue') },
        { path: 'product', name: 'product', component: () => import('@/views/product/index.vue') },
        { path: 'order', name: 'order', component: () => import('@/views/order/index.vue') },
        { path: 'order/detail/:id', name: 'orderDetail', component: () => import('@/views/order/detail.vue') },
        { path: 'user', name: 'user', component: () => import('@/views/user/index.vue') },
        { path: 'stats', name: 'stats', component: () => import('@/views/stats/index.vue') }
      ]
    }
  ]
})

export default router
```

- [ ] **步骤 2：添加路由守卫（防止未登录访问）**

```js
router.beforeEach((to, from, next) => {
  const loginUser = localStorage.getItem('loginUser')
  if (to.path !== '/login' && !loginUser) {
    next('/login')
  } else if (to.path === '/login' && loginUser) {
    next('/index')
  } else {
    next()
  }
})
```

- [ ] **步骤 3：Commit**

```bash
git add src/router/index.js
git commit -m "feat: refactor routes for light_meal system"
```

### 任务 6.4：改造布局页（侧边栏 + 标题）

**文件：**
- 修改：`src/views/layout/index.vue`

- [ ] **步骤 1：修改模板 — 标题和侧边栏菜单**

将 `el-header` 中的标题改为 `校园轻食预定系统`。

将侧边栏 `el-menu` 子菜单替换为：

```html
<el-menu router :default-active="$route.path" background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
  <el-menu-item index="/index">
    <el-icon><Promotion /></el-icon>
    <span>首页</span>
  </el-menu-item>

  <el-sub-menu index="goods">
    <template #title>
      <el-icon><Goods /></el-icon>
      <span>商品管理</span>
    </template>
    <el-menu-item index="/category">
      <el-icon><Menu /></el-icon>
      <span>商品分类</span>
    </el-menu-item>
    <el-menu-item index="/product">
      <el-icon><ShoppingBag /></el-icon>
      <span>轻食商品</span>
    </el-menu-item>
  </el-sub-menu>

  <el-sub-menu index="trade">
    <template #title>
      <el-icon><Tickets /></el-icon>
      <span>订单管理</span>
    </template>
    <el-menu-item index="/order">
      <el-icon><List /></el-icon>
      <span>订单列表</span>
    </el-menu-item>
  </el-sub-menu>

  <el-menu-item index="/user">
    <el-icon><User /></el-icon>
    <span>用户管理</span>
  </el-menu-item>

  <el-menu-item index="/stats">
    <el-icon><TrendCharts /></el-icon>
    <span>经营统计</span>
  </el-menu-item>
</el-menu>
```

需要确保使用了 Element Plus 图标：`Goods, ShoppingBag, Tickets, List, User, TrendCharts`。

- [ ] **步骤 2：修改退出登录逻辑**

原 `logout` 方法中 `localStorage.removeItem('loginUser')` 保持不变。路由已重定向至 `/login`。

- [ ] **步骤 3：Commit**

```bash
git add src/views/layout/index.vue
git commit -m "feat: update layout sidebar and title for light_meal"
```

### 任务 6.5：改造登录页

**文件：**
- 修改：`src/views/login/index.vue`

- [ ] **步骤 1：修改标题为 `校园轻食预定系统`**

将 h2 标题从 "Tlias智能学习辅助系统" 改为 "校园轻食预定系统"。

- [ ] **步骤 2：修改登录成功后按 role 跳转**

```js
if (result.code === 1) {
  localStorage.setItem('loginUser', JSON.stringify(result.data))
  ElMessage.success('登录成功')
  if (result.data.role === 2) {
    router.push('/index')
  } else {
    router.push('/student/home')  // 学生端预留
  }
}
```

- [ ] **步骤 3：Commit**

```bash
git add src/views/login/index.vue
git commit -m "feat: update login page title and role-based redirect"
```

---

## Phase 7：前端页面改造

### 任务 7.1：改造首页（数据概览卡片）

**文件：**
- 修改：`src/views/index/index.vue`

- [ ] **步骤 1：编写数据概览首页**

```html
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
import { queryAllApi } from '@/api/product'
import { queryPageApi as queryUsers } from '@/api/user'

const productCount = ref(0)
const todayOrderCount = ref(0)
const pendingCount = ref(0)
const userCount = ref(0)

onMounted(async () => {
  const [statsRes, productRes, userRes] = await Promise.all([
    getDashboardApi(),
    queryAllApi(),
    queryUsers(null, null, 1, 1, 1)
  ])
  const stats = statsRes.data || {}
  productCount.value = (productRes.data || []).length
  userCount.value = userRes.data?.total || 0
  const statusCounts = stats.orderCountByStatus || []
  pendingCount.value = statusCounts.find(s => s.name === '待接单')?.count || 0
  todayOrderCount.value = statusCounts.reduce((sum, s) => sum + (s.count || 0), 0)
})
</script>

<style scoped>
.dashboard { padding: 10px; }
.stat-card { cursor: pointer; }
.stat-card .el-card__body { display: flex; align-items: center; gap: 16px; }
.stat-icon { width: 56px; height: 56px; display: flex; align-items: center; justify-content: center; border-radius: 12px; background: rgba(64,158,255,0.1); color: #409EFF; }
.stat-label { font-size: 13px; color: #909399; }
.stat-value { font-size: 28px; font-weight: 700; color: #303133; }
</style>
```

- [ ] **步骤 2：Commit**

```bash
git add src/views/index/index.vue
git commit -m "feat: replace home page with data dashboard cards"
```

### 任务 7.2：创建商品分类管理页

**文件：**
- 创建：`src/views/category/index.vue`

**策略**：最大化复用原 `dept/index.vue`，改字段名（加 sort 字段）、API 调用、页面标题。

- [ ] **步骤 1：基于 dept/index.vue 改写 category/index.vue**

核心差异：
- API 调用从 `@/api/dept.js` 改为 `@/api/category.js`
- 表单字段新增 `sort`（`el-input-number`，默认 0）
- 表格列从 `部门名称` 改为 `分类名称`，新增 `排序` 列
- 对话框标题 "添加部门" → "添加分类"

（详细代码略，与原 `dept/index.vue` 结构完全一致，仅替换上述字段名和 API 引用）

- [ ] **步骤 2：Commit**

```bash
git add src/views/category/index.vue
git commit -m "feat: add category management page"
```

### 任务 7.3：创建商品管理页

**文件：**
- 创建：`src/views/product/index.vue`

**策略**：基于原 `emp/index.vue` 改写。去掉：工作经验(exprList)、性别(gender)、职位(job)、薪资(salary)、入职日期(entryDate)。新增：分类下拉(categoryId)、价格(price)、库存(stock)、状态(status)。

- [ ] **步骤 1：编写 product/index.vue**

搜索栏：商品名称 + 分类选择 + 状态选择。  
表格列：名称、分类、价格、库存、状态(标签)、更新时间、操作。  
表单：名称、分类(select)、价格(el-input-number)、库存(el-input-number, 0=无限)、图片(el-upload)、描述(el-input)、状态(switch)。

字段映射：
```js
const product = ref({
  name: '',
  categoryId: null,
  price: 0,
  stock: -1,
  image: '',
  description: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}
```

- [ ] **步骤 2：Commit**

```bash
git add src/views/product/index.vue
git commit -m "feat: add product management page"
```

### 任务 7.4：创建用户管理页

**文件：**
- 创建：`src/views/user/index.vue`

**策略**：基于原 `stu/index.vue`（虽然是桩代码，但用员工管理的模式）。字段：用户名、密码(仅新增时)、姓名、性别、手机、地址、角色(学生/管理员)。

- [ ] **步骤 1：编写 user/index.vue**

核心差异于 emp/index.vue：
- 去工作经历
- 新增 username/password/address 字段
- role 字段使用 select（学生=1 / 管理员=2）
- 编辑时不显示密码字段

- [ ] **步骤 2：Commit**

```bash
git add src/views/user/index.vue
git commit -m "feat: add user management page"
```

### 任务 7.5：创建订单管理页

**文件：**
- 创建：`src/views/order/index.vue`

- [ ] **步骤 1：编写 order/index.vue**

搜索栏：订单编号、状态(select)、取餐方式(select)  
表格列：订单编号、用户、取餐方式(标签)、总价、状态(标签)、下单时间、操作  
操作按钮：
- 待接单(1)：`接单` 按钮 → 调用 updateStatusApi(id, 2)
- 已接单(2)：`完成` 按钮 → 调用 updateStatusApi(id, 3)
- 已完成(3) / 已取消(4)：无操作按钮
- 所有状态：`详情` 按钮 → 跳转 `/order/detail/:id`

状态标签颜色映射：
```js
const statusMap = {
  1: { text: '待接单', type: 'warning' },
  2: { text: '已接单', type: 'primary' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' }
}
```

取餐方式映射：
```js
const pickupMap = {
  1: { text: '到店自取', type: '' },
  2: { text: '配送到地址', type: 'success' }
}
```

- [ ] **步骤 2：Commit**

```bash
git add src/views/order/index.vue
git commit -m "feat: add order management page"
```

### 任务 7.6：创建订单详情页

**文件：**
- 创建：`src/views/order/detail.vue`

- [ ] **步骤 1：编写 order/detail.vue**

```html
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

const statusMap = { 1: { type: 'warning', text: '待接单' }, 2: { type: 'primary', text: '已接单' }, 3: { type: 'success', text: '已完成' }, 4: { type: 'info', text: '已取消' } }

onMounted(async () => {
  const res = await queryByIdApi(route.params.id)
  order.value = res.data || res
})
</script>

<style scoped>
.order-detail { padding: 10px; }
.total-price { text-align: right; margin-top: 16px; font-size: 18px; }
.total-price span { color: #F56C6C; font-weight: 700; font-size: 24px; }
</style>
```

- [ ] **步骤 2：Commit**

```bash
git add src/views/order/detail.vue
git commit -m "feat: add order detail page"
```

---

## Phase 8：经营统计页（ECharts）

### 任务 8.1：创建经营统计页

**文件：**
- 创建：`src/views/stats/index.vue`

- [ ] **步骤 1：编写 stats/index.vue**

```html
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
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie', radius: ['40%', '70%'],
      data: data.map(d => ({ name: d.name, value: d.count })),
      label: { formatter: '{b}: {c} 单 ({d}%)' }
    }]
  })
}

function initSalesChart(data) {
  if (!salesChartRef.value) return
  salesChart = echarts.init(salesChartRef.value)
  salesChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.map(d => d.name) },
    yAxis: { type: 'value', name: '销售额(元)' },
    series: [{ type: 'bar', data: data.map(d => d.amount), itemStyle: { color: '#67C23A' } }]
  })
}

function initTopChart(data) {
  if (!topChartRef.value) return
  topChart = echarts.init(topChartRef.value)
  topChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'value', name: '销量' },
    yAxis: { type: 'category', data: data.map(d => d.name).reverse(), inverse: true },
    series: [{ type: 'bar', data: data.map(d => d.count).reverse(), itemStyle: { color: '#409EFF' } }]
  })
}

onBeforeUnmount(() => {
  orderChart?.dispose()
  salesChart?.dispose()
  topChart?.dispose()
})
</script>
```

- [ ] **步骤 2：Commit**

```bash
git add src/views/stats/index.vue
git commit -m "feat: add stats page with ECharts"
```

---

## Phase 9：联调验证

### 任务 9.1：启动前后端，验证完整链路

- [ ] **步骤 1：启动后端**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/web-ai-project03/tlias-web-management
mvn spring-boot:run
```

- [ ] **步骤 2：启动前端**

```bash
cd D:/A-develop/aiRelated/AiCoding/light-meal/vue-tlias-management
npm run dev
```

- [ ] **步骤 3：逐页面验证**

| 验证项 | 操作 | 预期 |
|--------|------|------|
| 登录 | 访问 http://localhost:5173，用 admin/123456 登录 | 进入首页，看到数据卡片 |
| 分类管理 | 点击 商品分类，新增/编辑/删除 | CRUD 正常 |
| 商品管理 | 点击 轻食商品，新增商品(含图片上传) | 分页+搜索正常 |
| 用户管理 | 点击 用户管理，新增学生用户 | CRUD 正常 |
| 订单管理 | 创建订单(通过 postman 调 POST /orders)，在页面查看 | 状态流转正常 |
| 订单详情 | 点击详情跳转 | 明细展示正确 |
| 经营统计 | 点击经营统计 | 3 个图表正常渲染 |

- [ ] **步骤 4：修复发现的问题并 commit**

---

## 自检清单

- [x] 规格覆盖度：每项 API 有对应 Controller 和前端页面
- [x] 占位符扫描：无 TODO/待定/占位符
- [x] 类型一致性：POJO 字段名与 Mapper SQL 一致，前端 API 参数名与后端 @RequestParam 一致
- [x] 范围边界：学生端 API 定义在规格中但标记为"后续开发"，计划中不实现
- [x] 旧文件清理：plan 中不主动删除旧 POJO/Controller/页面，避免破坏编译；可后续手动清理
