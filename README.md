# 🎓 校园兼职管理系统

> 基于 Spring Boot 3 + MyBatis-Plus + Vue 3 + Element Plus 的全栈校园兼职管理平台

## 功能概览

| 角色 | 功能 |
|------|------|
| **学生** | 浏览岗位、在线报名、查看报名状态、AI企业安全核查、违约记录查询 |
| **商家** | 发布岗位、管理报名（录用/拒绝/完成）、标记违约 |
| **管理员** | 审核商家资质、审核岗位、用户管理（禁用/启用） |

### 核心特性
- **JWT 认证**：基于 Token 的无状态身份验证
- **违约拉黑机制**：违约3次自动拉黑1个月
- **AI 企业安全核查**：模拟风险评分，支持扩展真实 API（天眼查/企查查）
- **商家审核**：商家注册后需管理员审核通过才能发布岗位

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2、MyBatis-Plus 3.5、JWT (jjwt 0.12)、BCrypt |
| 前端 | Vue 3、Vite 5、Element Plus、Pinia、Vue Router 4、Axios |
| 数据库 | MySQL 8.0 (Docker 端口 3307) |

---

## 快速启动

### 1. 启动 MySQL（Docker）

```bash
docker run -d --name mysql-campus \
  -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=root123 \
  mysql:8.0
```

### 2. 初始化数据库

```bash
mysql -h 127.0.0.1 -P 3307 -u root -proot123 < sql/campus_parttime.sql
```

### 3. 启动后端

```bash
cd backend
# 确保 JDK 17+ 和 Maven 已安装
mvn spring-boot:run
```

后端启动后运行在 `http://localhost:8080`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端启动后运行在 `http://localhost:5173`

---

## 测试流程

### 初始账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | 123456 | 预置账号，可直接登录 |
| 学生 | 注册 | - | 注册后直接可用 |
| 商家 | 注册 | - | 注册后需管理员审核 |

### 完整业务流程

```
1. 管理员登录 → admin / 123456
2. 注册一个商家账号（role=business）
3. 管理员 → 商家审核 → 通过
4. 商家登录 → 发布岗位
5. 管理员 → 岗位审核 → 通过
6. 注册学生账号 → 登录 → 浏览岗位 → 报名
7. 商家 → 查看报名 → 录用/标记完成
8. 学生 → AI安全核查（输入公司名+岗位描述）
```

---

## 项目结构

```
jia/
├── sql/
│   └── campus_parttime.sql         # 完整数据库导出（结构+数据）
├── backend/                        # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/campus/parttime/
│       │   ├── ParttimeApplication.java
│       │   ├── config/             # CORS、JWT拦截器、MyBatis-Plus
│       │   ├── controller/         # REST 接口
│       │   ├── service/            # 业务逻辑
│       │   ├── mapper/             # MyBatis-Plus Mapper
│       │   ├── entity/             # 数据库实体
│       │   ├── dto/                # 数据传输对象
│       │   ├── util/               # JWT、密码工具
│       │   └── common/             # 统一响应、异常处理
│       └── resources/
│           └── application.yml
├── frontend/                       # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/                    # Axios 接口封装
│       ├── router/                 # 路由 + 鉴权守卫
│       ├── store/                  # Pinia 状态管理
│       └── views/
│           ├── Login.vue
│           ├── Register.vue
│           ├── student/            # 学生端页面
│           ├── business/           # 商家端页面
│           └── admin/              # 管理后台页面
└── README.md
```

---

## API 接口一览

### 认证
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/auth/register | 注册 | ❌ |
| POST | /api/auth/login | 登录 | ❌ |

### 岗位
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | /api/job/list | 岗位列表 | ❌ |
| GET | /api/job/detail/{id} | 岗位详情 | ❌ |
| POST | /api/job/publish | 发布岗位 | ✅ 商家 |
| GET | /api/job/my | 我的岗位 | ✅ 商家 |
| PUT | /api/job/offline/{id} | 下架岗位 | ✅ 商家 |

### 报名
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/application/apply?jobId= | 报名 | ✅ 学生 |
| GET | /api/application/my | 我的报名 | ✅ 学生 |
| GET | /api/application/job/{jobId} | 岗位报名列表 | ✅ 商家 |
| PUT | /api/application/hire/{id} | 录用 | ✅ 商家 |
| PUT | /api/application/reject/{id} | 拒绝 | ✅ 商家 |
| PUT | /api/application/complete/{id} | 标记完成 | ✅ 商家 |
| PUT | /api/application/break/{id} | 标记违约 | ✅ |
| GET | /api/application/break-info | 违约信息 | ✅ 学生 |

### 管理员
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | /api/admin/business/pending | 待审核商家 | ✅ 管理员 |
| PUT | /api/admin/business/approve | 审核商家 | ✅ 管理员 |
| GET | /api/admin/job/pending | 待审核岗位 | ✅ 管理员 |
| PUT | /api/admin/job/audit | 审核岗位 | ✅ 管理员 |
| GET | /api/admin/user/list | 用户列表 | ✅ 管理员 |
| PUT | /api/admin/user/toggle-status/{id} | 禁用/启用 | ✅ 管理员 |

### AI 核查
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/ai/check | 企业安全核查 | ✅ |

### 评价
| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | /api/evaluation/add | 添加评价 | ✅ 学生 |
| GET | /api/evaluation/job/{jobId} | 岗位评价 | ❌ |
| GET | /api/evaluation/job/{jobId}/avg | 平均评分 | ❌ |

---

## 扩展建议

1. **接入真实 AI API**：在 `AiSecurityService.java` 中替换 `checkCompany` 方法，使用 OkHttp/RestTemplate 调用天眼查或企查查 API
2. **接入大模型**：使用通义千问等 LLM 分析岗位文案的诈骗风险
3. **文件上传**：添加头像上传、营业执照上传功能
4. **消息通知**：报名状态变更时发送站内信或短信通知
5. **数据统计**：管理员数据大盘（岗位数、用户数、活跃度等）
