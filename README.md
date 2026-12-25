# 大学成绩管理系统（grade-management-system）

江西理工大学软件工程学院《Java Web 应用》课程设计项目。系统采用 **Spring Boot 3 + MyBatis-Plus + Spring Security + JWT + Redis + MySQL 8 + Vue 3 + Element Plus + ECharts** 技术栈，面向管理员、教师、学生三类角色，实现高校成绩管理全流程业务，并使用 Docker Compose 一键部署。

## 1. 功能概览

### 系统管理员
- 基础数据管理：学院、专业、班级、学期（设置当前学期）
- 人员管理：学生管理、教师管理（新增时自动创建登录账号，支持重置密码）
- 课程管理：课程编号、名称、学分、学时、性质
- 教学班管理：开课、分配教师、设置容量、上课时间、成绩占比，并控制教学班状态（未开放 → 选课中 → 已截止 → 已结课 → 已归档）
- 成绩审核：审核教师提交的教学班成绩（通过后锁定 / 退回修改）
- 更正审核：审核教师对已发布成绩提出的更正申请
- 成绩统计：按学期、学院、课程筛选，统计平均分、及格率、优秀率、等级分布、课程对比
- 系统管理：用户启用/禁用、重置密码、操作日志查询

### 教师
- 我的教学班：查看本人任教教学班及选课人数，查看教学班成绩统计与排名
- 成绩录入：对已结课教学班录入平时、期中、期末成绩，系统按比例自动计算总评、等级、绩点；支持保存草稿、提交审核、导出 Excel 成绩单
- 成绩复核：处理学生提出的成绩复核申请并答复

### 学生
- 选课中心：查看当前学期可选教学班（容量、时间、教师），在线选课与退选（自动校验重复选课、时间冲突、容量上限）
- 我的课表：查看已选课程与上课时间
- 我的成绩：查看已发布成绩、加权平均分、平均绩点、已获学分，导出个人成绩单
- 成绩复核：对已发布成绩提交复核申请并查看教师答复

## 2. 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 3.3.5、Spring Security、Spring Validation、Spring AOP |
| 持久层 | MyBatis-Plus 3.5.7、MySQL 8.0、HikariCP |
| 缓存与安全 | Redis 7（验证码、Token 黑名单、防重复提交、统计缓存）、JWT（jjwt 0.12.6）、BCrypt |
| 工具 | Apache POI 5.2.5（Excel 导出）、Lombok |
| 前端 | Vue 3、Vite 5、Vue Router 4、Pinia、Element Plus、Axios、ECharts 5 |
| 部署 | Docker、Docker Compose、Nginx、Maven |

## 3. 项目结构

```
grade-management-system/
├── server/                     # Spring Boot 后端（Maven 工程）
│   ├── src/main/java/com/jxust/grade
│   │   ├── annotation/         # 自定义注解（操作日志 @OperLog、防重复提交 @RepeatSubmit）
│   │   ├── aspect/             # 操作日志切面
│   │   ├── common/             # 统一响应 R、分页结果、全局异常处理、成绩计算器
│   │   ├── config/             # Spring Security、MyBatis-Plus、Jackson、WebMvc 配置
│   │   ├── controller/         # 12 个 REST 控制器
│   │   ├── dto/ vo/            # 请求/响应对象
│   │   ├── entity/             # 15 个数据库实体
│   │   ├── interceptor/        # 防重复提交拦截器
│   │   ├── mapper/             # 15 个 Mapper 接口
│   │   ├── security/           # JWT 过滤器、认证入口、权限拒绝处理
│   │   └── service/            # 12 个业务服务类
│   ├── src/main/resources
│   │   ├── application.yml
│   │   └── mapper/*.xml        # 9 个 MyBatis XML 映射文件
│   ├── Dockerfile
│   └── pom.xml
├── web/                        # Vue 3 前端（Vite 工程）
│   ├── src
│   │   ├── api/                # Axios 封装与接口定义
│   │   ├── layouts/            # 主布局（侧边栏 + 顶栏）
│   │   ├── router/             # 路由与角色权限守卫
│   │   ├── stores/             # Pinia 用户状态
│   │   ├── styles/             # 全局样式
│   │   ├── utils/              # Excel 下载工具
│   │   └── views/              # 18 个页面组件
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── vite.config.js
│   └── package.json
├── sql/
│   └── grade_management.sql    # 建表脚本 + 测试数据
├── docker-compose.yml          # 一键部署 MySQL、Redis、后端、前端
└── README.md
```

## 4. 本地开发启动

### 4.1 环境要求
- JDK 17 及以上（推荐 JDK 17 / 21）
- Maven 3.8 及以上
- Node.js 18 及以上（推荐 20 / 22）
- MySQL 8.0 及以上
- Redis 5.0 及以上

### 4.2 初始化数据库
```bash
mysql -uroot -p < sql/grade_management.sql
```
脚本会自动创建 `grade_management` 数据库、15 张数据表，并写入 4 个学院、8 个专业、16 个班级、96 名学生、12 名教师、24 门课程、32 个教学班、813 条选课记录、552 条成绩记录及更正/复核/日志等测试数据。

### 4.3 启动后端
修改 `server/src/main/resources/application.yml` 中的数据库、Redis 连接信息（或通过环境变量 `MYSQL_HOST`、`MYSQL_USER`、`MYSQL_PASSWORD`、`REDIS_HOST` 覆盖），然后执行：
```bash
cd server
mvn spring-boot:run
```
后端默认运行在 `http://localhost:8080`，健康检查接口：`GET http://localhost:8080/api/health`。

### 4.4 启动前端
```bash
cd web
npm install
npm run dev
```
浏览器访问 `http://localhost:5173`，Vite 已将 `/api` 代理到 `http://localhost:8080`。

## 5. Docker 一键部署

在项目根目录执行：
```bash
docker compose up -d --build
```
- 首次启动时 MySQL 容器会自动执行 `sql/grade_management.sql` 完成建表与测试数据导入；
- 前端容器（Nginx）监听 `80` 端口，并将 `/api` 反向代理到后端 `server:8080`；
- 启动完成后浏览器访问 `http://localhost` 即可使用系统；
- 后端接口地址 `http://localhost:8080/api`；如需重置数据，可执行 `docker compose down -v` 后重新启动。

## 6. 默认账号（初始密码均为 123456）

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 系统管理员 | admin | 全部管理功能 |
| 教师 | t2001 ~ t2012 | 对应工号 T2001 ~ T2012 |
| 学生 | 1120240001 ~ 1120240048、1120230001 ~ 1120230048 | 学号即账号 |

## 7. 测试数据说明

- 3 个学期：2025-2026-1、2025-2026-2（历史学期，教学班已归档）、2026-2027-1（当前学期）；
- 当前学期 16 个教学班覆盖 5 种状态：未开放、选课中、已截止、已结课（其中 3 个已结课教学班分别包含“全通过”“待审核”“含退回与草稿”等成绩数据）；
- 成绩记录涵盖草稿、待审核、已通过、已退回四种状态，以及 1 条通过 / 1 条待审核 / 1 条驳回的成绩更正申请，1 条待处理 / 2 条已处理的成绩复核申请；
- 默认账号密码使用 BCrypt 加密存储。

## 8. GitHub 仓库

本项目源码托管地址：`https://github.com/oneday-oss/grade-management-system`。

```bash
cd grade-management-system
git init
git add .
git commit -m "feat: 大学成绩管理系统（Spring Boot + Vue 3）课程设计"
git branch -M main
git remote add origin https://github.com/oneday-oss/grade-management-system.git
git push -u origin main
```

## 9. 核心业务规则

1. **成绩计算**：总评 = 平时 × 占比 + 期中 × 占比 + 期末 × 占比（三者占比之和为 100%），四舍五入保留 1 位小数；
2. **等级划分**：优秀 ≥ 90，良好 ≥ 80，中等 ≥ 70，及格 ≥ 60，不及格 < 60；
3. **绩点计算**：总评 ≥ 60 时绩点 = (总评 − 50) / 10（最高 5.00），不及格绩点为 0；
4. **成绩状态流转**：草稿 → 待审核（教师提交）→ 已通过（管理员审核通过后锁定）/ 已退回（教师修改后重新提交）；
5. **更正申请**：已通过审核的成绩不允许直接修改，教师需提交更正申请，管理员审核通过后自动更新成绩；
6. **选课校验**：教学班必须处于“选课中”，不允许重复选择同一教学班或同一课程，不允许与已选课程时间冲突，采用条件更新防止超卖；
7. **权限控制**：接口按角色（ADMIN / TEACHER / STUDENT）鉴权，教师只能操作本人任教教学班的数据。
