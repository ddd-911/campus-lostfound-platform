# 校园失物智能招领平台

> 基于 Spring Boot + Vue 3 + Android 的全栈校园失物招领系统，支持 Web 端和移动端。

## 📋 项目概述

本系统为校园失物招领场景提供一站式解决方案，包含失物发布、拾物招领、智能匹配推荐、留言沟通、认领申请与审核等完整业务闭环。系统采用前后端分离架构，PC 端和 Android 移动端共享同一套后端 API 和数据库。

## 🏗 系统架构

```
PC 端 (Vue 3 + Element Plus)          Android 端 (Java + OkHttp)
         │ Axios                               │ HTTP
         └──────────────┬───────────────────────┘
                        ▼
           后端 (Spring Boot + MyBatis-Plus)
                        │
                        ▼
            MySQL (campus_lost_found)
```

| 层次 | 技术栈 |
|------|--------|
| 网页端 | Vue 3 + Vue Router + Pinia + Element Plus + ECharts + Axios |
| 移动端 | Android (Java) + OkHttp + Gson + Material Design |
| 后端 | Spring Boot + MyBatis-Plus + MySQL + Lombok |
| 数据库 | MySQL 8.0 |

## 📁 项目结构

```
校园失物智能招领平台/
├── campus-lostfound-backend/       # 后端 Spring Boot 项目
│   ├── src/main/java/com/lostfound/
│   │   ├── controller/             # 控制器层（API 接口）
│   │   ├── service/                # 业务逻辑层
│   │   ├── mapper/                 # 数据访问层（MyBatis-Plus）
│   │   ├── entity/                 # 数据实体
│   │   ├── config/                 # 配置类（CORS、MyBatis-Plus）
│   │   ├── util/                   # 工具类（Result 统一响应）
│   │   └── vo/                     # 视图对象
│   └── src/main/resources/
│       └── application.yml         # 应用配置
│
├── campus-lostfound-vue/           # Vue 3 网页端
│   └── src/
│       ├── views/front/            # 前台页面（学生端）
│       ├── views/admin/            # 后台页面（管理员端）
│       ├── api/                    # API 接口封装
│       ├── router/                 # 路由配置
│       ├── store/                  # 状态管理（Pinia）
│       └── components/             # 公共组件
│
├── campus-lostfound-android/       # Android 移动端
│   └── app/src/main/java/com/lostfound/android/
│       ├── activity/               # 页面 Activity
│       ├── adapter/                # RecyclerView 适配器
│       ├── bean/                   # 数据模型
│       ├── network/                # 网络层（OkHttp + Result 解析）
│       └── util/                   # 工具类
│
├── database/                       # 数据库脚本
│   ├── campus_lost_found.sql       # 数据库建表脚本
│   └── mock_data.sql               # 模拟数据
│
└── README.md                       # 项目说明
```

## ✨ 核心功能

### 👨‍🎓 学生端
| 功能 | 说明 |
|------|------|
| 用户注册/登录 | 学号 + 密码登录，自动保存登录态 |
| 失物发布 | 填写物品名称、分类、丢失地点/时间、描述 |
| 拾物发布 | 填写物品名称、分类、捡到地点/时间、描述 |
| 物品浏览 | 分类筛选、关键词搜索、分页加载 |
| **智能匹配推荐** | 按类型自动配对失物和拾物，显示匹配度 |
| 物品详情 | 查看物品信息、发布人联系方式 |
| 留言沟通 | 对物品发布者留言咨询 |
| **认领申请** | 填写物品特征说明，提交认领申请 |
| 个人中心 | 我的发布、我的认领、收到的申请、认领审核 |

### 👨‍💼 管理员端
| 功能 | 说明 |
|------|------|
| 数据统计看板 | 失物/拾物总数、认领率、类型占比、月度趋势（ECharts） |
| 失物审核 | 审核学生发布的失物信息（通过/驳回） |
| 拾物审核 | 审核学生发布的拾物信息（通过/驳回） |
| 用户管理 | 查看、删除学生用户 |
| 分类管理 | 物品分类的增删改 |

## 🚀 快速启动

### 环境要求
- JDK 1.8+
- Node.js 16+
- MySQL 8.0
- Android Studio (移动端)

### 1. 数据库
```sql
-- 在 MySQL 中执行
source database/campus_lost_found.sql;
source database/mock_data.sql;  -- 可选：导入测试数据
```

### 2. 启动后端
```bash
cd campus-lostfound-backend
# 在 IDEA 中打开并运行 LostFoundApplication.java
# 或使用 Maven:
mvn spring-boot:run
# 后端默认运行在 http://localhost:8080
```

### 3. 启动网页端
```bash
cd campus-lostfound-vue
npm install
npm run dev
# 网页端默认运行在 http://localhost:5173
```

### 4. 运行移动端
```bash
# 用 Android Studio 打开 campus-lostfound-android 目录
# 连接模拟器或真机，点击运行
# 确保后端已启动，模拟器中 10.0.2.2 映射宿主机 localhost:8080
```

## 📡 API 接口一览

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户 | POST | `/api/user/login` | 学生登录 |
| 用户 | POST | `/api/user/register` | 学生注册 |
| 用户 | GET | `/api/user/info/{id}` | 用户信息 |
| 失物 | GET | `/api/lost/list?page=&size=&typeId=&keyword=` | 失物列表（分页+搜索） |
| 失物 | GET | `/api/lost/detail/{id}` | 失物详情 |
| 失物 | POST | `/api/lost/publish` | 发布失物 |
| 失物 | DELETE | `/api/lost/delete/{id}` | 删除失物 |
| 失物 | GET | `/api/lost/my/{userId}` | 我的失物 |
| 失物 | PUT | `/api/lost/audit?id=&status=` | 审核失物（管理员） |
| 拾物 | GET | `/api/find/list?...` | 拾物列表 |
| 拾物 | GET | `/api/find/detail/{id}` | 拾物详情 |
| 拾物 | POST | `/api/find/publish` | 发布拾物 |
| 拾物 | GET | `/api/find/my/{userId}` | 我的拾物 |
| 留言 | GET | `/api/message/list?publishType=&publishId=` | 留言列表 |
| 留言 | POST | `/api/message/add` | 发送留言 |
| 认领 | POST | `/api/claim/submit` | 提交认领 |
| 认领 | GET | `/api/claim/my/{userId}` | 我的认领 |
| 认领 | GET | `/api/claim/received/{userId}` | 收到的申请 |
| 认领 | PUT | `/api/claim/audit?id=&status=` | 审核认领 |
| 匹配 | GET | `/api/match/recommend` | 智能匹配推荐 |
| 分类 | GET | `/api/type/list` | 物品分类 |
| 分类 | POST | `/api/type/add` | 添加分类（管理员） |
| 分类 | PUT | `/api/type/update` | 修改分类（管理员） |
| 分类 | DELETE | `/api/type/delete/{id}` | 删除分类（管理员） |
| 管理员 | POST | `/api/admin/login` | 管理员登录 |
| 管理员 | GET | `/api/admin/statistics` | 数据统计 |

## 🧩 数据库设计

```
student_user   ← 学生用户表（学号、密码、姓名、电话）
goods_type     ← 物品分类表（手机数码、证件卡类、书籍文具……）
lost_goods     ← 失物表（关联用户ID、分类ID）
find_goods     ← 拾物表（关联用户ID、分类ID）
message        ← 留言表（关联失物/拾物ID + 用户ID）
claim_record   ← 认领记录表（关联失物/拾物ID + 审核状态）
admin          ← 管理员表（账号、密码）
```

## 🛠 技术要点

- **统一响应格式**：所有 API 返回 `{code: 200, msg: "success", data: ...}`，三端统一解析
- **智能匹配推荐**：按类型自动配对失物和拾物，计算匹配度（85%~45%）
- **认领全闭环**：提交认领 → 发布者审核 → 同步更新物品状态，保证数据一致性
- **关联查询**：Service 层 `enrich()` 方法自动填充用户姓名、分类名称等关联字段
- **路由守卫**：Vue Router 拦截未登录的管理员访问后台页面
- **移动端网络封装**：`TypedCallback<T>` 泛型解析器，一行代码完成 API 调用和数据解析
