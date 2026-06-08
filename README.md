# 商品管理系统 (Shop Management System)

## 一、项目概述

本项目是一个基于 **Spring Boot + MyBatis + MySQL** 的商品管理系统，支持**管理员**和**普通用户**双角色。

### 核心功能模块
1. **用户管理**：登录、注册、角色区分（管理员/普通用户）、Session权限控制
2. **商品浏览**：商品列表、分类筛选、关键词搜索、商品详情
3. **订单管理**：用户下单（含库存扣减事务）、订单取消、管理员订单处理
4. **管理后台**：商品CRUD、分类管理、商品上下架
5. **数据统计**：商品统计、订单统计、销售总额、活跃用户数

---

## 二、技术栈

| 层次 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.2.0 |
| ORM框架 | MyBatis 3.0.3（纯注解模式） |
| 数据库 | MySQL 8.0+ |
| 简化开发 | Lombok |
| 前端 | 纯HTML5 + CSS3 + 原生JavaScript（SPA单页应用） |
| Java版本 | JDK 17 |

---

## 三、项目结构

```
shopp/
├── pom.xml                          # Maven项目配置
├── init_db.sql                      # 数据库初始化脚本（含测试数据）
├── README.md                        # 项目说明
├── src/main/java/com/example/shopp/
│   ├── DemoApplication.java         # Spring Boot启动类
│   ├── entity/                      # 实体类层
│   │   ├── User.java                # 用户实体
│   │   ├── Category.java            # 分类实体
│   │   ├── Product.java             # 商品实体
│   │   └── Order.java               # 订单实体
│   ├── mapper/                      # 数据访问层（MyBatis注解）
│   │   ├── UserMapper.java
│   │   ├── CategoryMapper.java
│   │   ├── ProductMapper.java
│   │   └── OrderMapper.java
│   ├── service/                     # 业务逻辑层
│   │   ├── UserService.java
│   │   ├── CategoryService.java
│   │   ├── ProductService.java
│   │   └── OrderService.java
│   └── controller/                  # 控制层（RESTful API）
│       ├── LoginController.java
│       ├── CategoryController.java
│       ├── ProductController.java
│       └── OrderController.java
├── src/main/resources/
│   ├── application.yml              # 应用配置文件
│   └── static/
│       ├── login.html               # 登录注册页面
│       └── index.html               # 主页面（SPA单页应用）
└── src/test/java/com/example/shopp/
    └── DemoApplicationTests.java    # 单元测试类
```

---

## 四、运行步骤

### 1. 数据库准备
- 确保MySQL服务已启动
- 执行 `init_db.sql` 脚本创建数据库和初始数据
- 或在MySQL客户端中运行：`source C:/Users/Administrator/Desktop/shopp/init_db.sql`

### 2. 修改配置
打开 `src/main/resources/application.yml`，确认数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shopp_db?...
    username: root       # 改成你的MySQL用户名
    password: 123456     # 改成你的MySQL密码
```

### 3. 启动项目
```bash
cd C:/Users/Administrator/Desktop/shopp
mvnw spring-boot:run
```
或使用IDE（IntelliJ IDEA / Eclipse）直接运行 `DemoApplication.java`

### 4. 访问系统
打开浏览器访问：**http://localhost:8080**

---

## 五、测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | zhangsan | 123456 |
| 普通用户 | lisi | 123456 |
| 普通用户 | wangwu | 123456 |

---

## 六、API接口列表

### 登录注册
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/login | 用户登录 | 所有 |
| POST | /api/register | 用户注册 | 所有 |
| GET | /api/currentUser | 获取当前用户 | 登录 |
| POST | /api/logout | 用户注销 | 登录 |

### 商品相关
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/products/list | 在售商品列表 | 所有 |
| GET | /api/products/all | 全部商品（含下架） | 管理员 |
| GET | /api/products/detail | 商品详情 | 所有 |
| GET | /api/products/byCategory | 按分类筛选 | 所有 |
| GET | /api/products/search | 关键词搜索 | 所有 |
| POST | /api/products/add | 新增商品 | 管理员 |
| PUT | /api/products/update | 更新商品 | 管理员 |
| PUT | /api/products/status | 上下架 | 管理员 |
| GET | /api/products/statistics | 商品统计 | 管理员 |

### 分类相关
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/categories/list | 分类列表 | 所有 |
| POST | /api/categories/add | 新增分类 | 管理员 |
| PUT | /api/categories/update | 更新分类 | 管理员 |
| DELETE | /api/categories/delete | 删除分类 | 管理员 |

### 订单相关
| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/orders/create | 创建订单 | 登录 |
| GET | /api/orders/my | 我的订单 | 登录 |
| GET | /api/orders/all | 全部订单 | 管理员 |
| POST | /api/orders/cancel | 取消订单 | 登录 |
| PUT | /api/orders/status | 更新订单状态 | 管理员 |
| GET | /api/orders/statistics | 订单统计 | 管理员 |

---

## 七、数据库设计（E-R关系）

```
user (用户表)         category (分类表)
  ├── id (PK)           ├── id (PK)
  ├── username           ├── name
  ├── password           ├── description
  ├── role               └── create_time
  ├── real_name                │
  ├── phone                    │ 1:N
  └── create_time              │
        │              product (商品表)
        │ 1:N            ├── id (PK)
        │                ├── name
        ▼                ├── price
order_info (订单表)      ├── stock
  ├── id (PK)           ├── category_id (FK → category.id)
  ├── user_id (FK)      ├── status
  ├── product_id (FK)   └── create_time
  ├── quantity                │
  ├── total_price             │ 1:N
  ├── status                  │
  └── create_time             ▼
                       order_info
```
