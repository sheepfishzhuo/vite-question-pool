# 智题库

一个功能完善的在线考试题库练习系统，支持智能组卷、在线练习、学习计划管理等功能。

## 项目简介

智题库是一个面向公务员考试、事业单位考试等公职类考试的在线学习平台。系统提供海量真题资源，支持智能练习、模拟考试、学习计划制定等功能，帮助考生高效备考。

## 功能特性

### 用户端功能

- **题库浏览** - 按分类、题型、难度筛选题目，支持搜索和排序
- **在线练习** - 选择题目数量和类型进行针对性练习
- **模拟考试** - 真实考试环境模拟，计时交卷，自动评分
- **学习计划** - 制定每日学习目标，自动跟踪进度
- **学习报告** - 多维度数据分析，可视化学习趋势
- **错题本** - 自动收集错题，支持复习和导出
- **我的收藏** - 收藏重点题目，方便后续复习
- **排行榜** - 查看学习排名，激励学习动力
- **系统公告** - 接收系统通知和考试资讯

### 管理端功能

- **题库管理** - 题目的增删改查，支持批量导入导出
- **分类管理** - 题目分类的层级管理
- **试卷管理** - 试卷创建、编辑、预览
- **用户管理** - 用户信息查看、学习数据统计
- **考试记录** - 查看用户考试记录和详情
- **公告管理** - 发布和管理系统公告

## 技术栈

### 后端

- **框架**: Spring Boot 3.2.0
- **ORM**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.0
- **认证**: JWT
- **文件存储**: 阿里云 OSS
- **构建工具**: Maven

### 前端

- **框架**: Vue 3.5
- **UI组件**: Element Plus 2.13
- **状态管理**: Pinia 3.0
- **路由**: Vue Router 4.6
- **图表**: ECharts 6.0
- **HTTP客户端**: Axios
- **构建工具**: Vite 7.3

## 项目结构

```
vite-question-pool/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/questionpool/
│   │   │   │   ├── common/     # 通用类
│   │   │   │   ├── config/     # 配置类
│   │   │   │   ├── controller/ # 控制器
│   │   │   │   ├── entity/     # 实体类
│   │   │   │   ├── mapper/     # 数据访问层
│   │   │   │   ├── service/    # 服务层
│   │   │   │   ├── util/       # 工具类
│   │   │   │   └── vo/         # 视图对象
│   │   │   └── resources/
│   │   │       ├── mapper/     # MyBatis映射文件
│   │   │       └── application.yml
│   │   └── pom.xml
│   └── pom.xml
├── exam-frontend/              # 用户端前端
│   ├── src/
│   │   ├── api/               # API接口
│   │   ├── components/        # 公共组件
│   │   ├── layout/            # 布局组件
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # 状态管理
│   │   ├── utils/             # 工具函数
│   │   └── views/             # 页面组件
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── frontend/                   # 管理端前端
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── layout/
│   │   ├── router/
│   │   ├── stores/
│   │   ├── utils/
│   │   └── views/
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── sql/                        # 数据库脚本
    ├── init.sql               # 初始化脚本
    ├── announcement.sql       # 公告表
    └── study_plan.sql         # 学习计划表
```

## 快速开始

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.6+

### 数据库配置

1. 创建数据库

```sql
CREATE DATABASE question_pool DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行初始化脚本

```bash
mysql -u root -p question_pool < sql/init.sql
mysql -u root -p question_pool < sql/announcement.sql
mysql -u root -p question_pool < sql/study_plan.sql
```

### 后端启动

1. 进入后端目录

```bash
cd backend
```

2. 修改配置文件 `src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/question_pool?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: your_username
    password: your_password
```

3. 启动后端服务

```bash
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080/api` 启动

### 前端启动

#### 用户端

```bash
cd exam-frontend
npm install
npm run dev
```

用户端将在 `http://localhost:5174` 启动

#### 管理端

```bash
cd frontend
npm install
npm run dev
```

管理端将在 `http://localhost:5173` 启动

## 配置说明

### 后端配置

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| server.port | 服务端口 | 8080 |
| spring.datasource.url | 数据库连接地址 | jdbc:mysql://localhost:3306/question_pool |
| spring.datasource.username | 数据库用户名 | root |
| spring.datasource.password | 数据库密码 | 123456 |
| jwt.secret | JWT密钥 | - |
| jwt.expiration | JWT过期时间(毫秒) | 86400000 (24小时) |
| aliyun.oss.* | 阿里云OSS配置 | - |

### 阿里云OSS配置

系统使用阿里云OSS存储题目图片等文件，需要在 `application.yml` 中配置：

```yaml
aliyun:
  oss:
    endpoint: https://oss-cn-hangzhou.aliyuncs.com    # OSS地域节点
    access-key-id: your-access-key-id                  # 阿里云AccessKey ID
    access-key-secret: your-access-key-secret          # 阿里云AccessKey Secret
    bucket-name: your-bucket-name                      # OSS Bucket名称
```

#### 获取阿里云OSS配置信息

1. 登录 [阿里云控制台](https://oss.console.aliyun.com/)
2. 创建或选择已有的Bucket
3. 在「访问控制 RAM」中创建AccessKey，获取 AccessKey ID 和 AccessKey Secret
4. 在Bucket设置中配置跨域规则(CORS)，允许前端域名访问

#### Bucket CORS配置示例

```json
[
  {
    "allowedOrigin": ["*"],
    "allowedMethod": ["GET", "POST", "PUT", "DELETE", "HEAD"],
    "allowedHeader": ["*"],
    "exposeHeader": [],
    "maxAgeSeconds": 600
  }
]
```

### 前端配置

修改 `src/utils/request.js` 中的 `baseURL` 配置后端API地址：

```javascript
const request = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000
})
```

## 默认账号

### 管理员账号

- 用户名: `admin`
- 密码: `123456`


## API 接口

### 用户相关

| 接口 | 方法 | 说明 |
|------|------|------|
| /user/login | POST | 用户登录 |
| /user/register | POST | 用户注册 |
| /user/info | GET | 获取用户信息 |
| /user/update | PUT | 更新用户信息 |

### 题目相关

| 接口 | 方法 | 说明 |
|------|------|------|
| /questions | GET | 获取题目列表 |
| /questions/{id} | GET | 获取题目详情 |
| /questions | POST | 创建题目 |
| /questions/{id} | PUT | 更新题目 |
| /questions/{id} | DELETE | 删除题目 |

### 考试相关

| 接口 | 方法 | 说明 |
|------|------|------|
| /papers | GET | 获取试卷列表 |
| /papers/{id} | GET | 获取试卷详情 |
| /exam/start/{paperId} | POST | 开始考试 |
| /exam/submit | POST | 提交试卷 |
| /exam/history | GET | 获取考试记录 |

### 学习计划

| 接口 | 方法 | 说明 |
|------|------|------|
| /study-plans | GET | 获取学习计划列表 |
| /study-plans | POST | 创建学习计划 |
| /study-plans/{id} | PUT | 更新学习计划 |
| /study-plans/{id} | DELETE | 删除学习计划 |
| /study-plans/today | GET | 获取今日计划 |

## 部署说明

### 后端部署

1. 打包

```bash
cd backend
mvn clean package -DskipTests
```

2. 运行

```bash
java -jar target/question-pool-backend-1.0.0.jar
```

### 前端部署

1. 打包

```bash
cd exam-frontend
npm run build
```

2. 将 `dist` 目录部署到 Nginx 或其他静态服务器


## 许可证

MIT License

## 联系方式

如有问题或建议，欢迎提交 Issue 或 Pull Request。
