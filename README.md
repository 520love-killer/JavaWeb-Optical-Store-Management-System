# JavaWeb Optical Store Management System

> 基于 Java Web 的眼镜店经营管理系统 1.0

这是一个面向眼镜店日常经营场景的 Java Web 管理系统，可以用于课程设计、Java Web 学习、前后端页面练习、数据库设计学习和项目讨论。

你可以把它理解为一个“小型眼镜店的数字化后台”：它尝试把商品、库存、客户、验光、销售、采购、售后和统计这些日常经营流程放到一个系统里管理。当前版本还是 v1.0 学习交流版，但已经具备完整项目的基本骨架，适合继续迭代、拆解学习和二次开发。

## 项目定位

- 课程设计项目
- Java Web 学习项目
- 眼镜店销售经营管理系统
- 适合初学者阅读和改造
- 适合作为云部署、Redis 缓存、权限管理、数据统计等方向的基础项目

## 关于 1.0 版本

本项目当前为 **v1.0 学习交流版本**，重点是完成眼镜店经营管理系统的基础业务流程和项目结构整理。它不是一个完美的商业系统，而是一个可以继续讨论、优化和二次开发的学习项目。

欢迎同学、老师和开发者提出建议，也欢迎通过 Issue 和 Pull Request 一起改进。

## 功能模块

当前代码中已经包含的功能：

- 用户登录、退出
- 用户注册，注册后默认店员角色
- 登录验证码
- Redis 登录 Session
- Redis 验证码缓存
- 员工 / 用户管理
- 商品档案管理
- 眼镜商品分类管理
- 商品详情缓存
- 库存管理
- 商品入库、出库、库存盘点
- 低库存和临期商品提醒
- 客户 / 会员档案管理
- 验光记录管理
- 销售订单管理
- 销售订单明细
- 销售扣减库存
- Redis 防重复提交
- 采购入库管理
- 供应商管理
- 售后服务管理
- 首页经营数据统计
- ECharts 数据统计页面
- MySQL 数据库持久化
- Docker Compose 部署文件
- Nginx 反向代理配置示例

## 技术栈

| 模块 | 技术 |
|---|---|
| 前端页面 | Thymeleaf / HTML / CSS / JavaScript / Bootstrap 5 / ECharts |
| 后端 | Java 17 / Spring Boot / Spring MVC |
| ORM | MyBatis-Plus |
| 数据库 | MySQL 8 |
| 缓存 | Redis |
| 项目管理 | Maven |
| 部署方向 | 本地部署 / Jar 部署 / Docker Compose / Nginx |
| 版本管理 | Git + GitHub |

> 说明：本项目是前后端不分离的传统 Java Web 项目，没有 Vue、React、Node 前端工程和 `package.json`。

## 项目亮点

- 业务场景清晰，贴近真实眼镜店经营流程。
- 适合 Java Web 初学者学习一个完整项目的目录结构。
- 包含页面、Controller、Service、Mapper、数据库脚本和部署文件，链路比较完整。
- 使用 Redis 做登录状态、验证码、缓存和防重复提交，不只是“引入依赖摆设”。
- 销售订单使用数据库事务扣减库存，采购入库会真实增加库存。
- 可以作为课程设计、毕业设计雏形或二次开发基础。
- 文档面向学习交流整理，欢迎 Issue 和 Pull Request。

## 项目目录结构

```bash
JavaWeb-Optical-Store-Management-System
├── .github/                     # Issue 与 Pull Request 模板
├── docs/                        # 项目文档
│   ├── images/                  # 页面截图目录
│   ├── database.md              # 数据库说明
│   ├── deployment.md            # 部署说明
│   ├── development.md           # 开发说明
│   └── user-guide.md            # 使用说明
├── sql/
│   └── optical_shop.sql         # MySQL 建库建表与初始化数据
├── src/
│   └── main/
│       ├── java/com/example/optical/
│       │   ├── config/          # Web、Redis、登录拦截器配置
│       │   ├── controller/      # 页面和接口控制器
│       │   ├── dto/             # 表单与请求 DTO
│       │   ├── entity/          # 数据库实体类
│       │   ├── mapper/          # MyBatis-Plus Mapper
│       │   ├── service/         # 业务接口
│       │   ├── service/impl/    # 业务实现
│       │   ├── utils/           # 工具类
│       │   └── vo/              # 页面展示对象
│       └── resources/
│           ├── static/          # CSS、JavaScript 静态资源
│           ├── templates/       # Thymeleaf 页面模板
│           ├── application.yml  # 默认配置，使用环境变量读取敏感项
│           └── application-example.yml
├── Dockerfile
├── docker-compose.yml
├── nginx.conf
├── pom.xml
├── README.md
└── .gitignore
```

## 本地运行教程

### 1. 克隆项目

```bash
git clone https://github.com/520love-killer/JavaWeb-Optical-Store-Management-System.git
cd JavaWeb-Optical-Store-Management-System
```

### 2. 准备环境

建议环境：

| 环境 | 版本建议 |
|---|---|
| JDK | 17 或更高 |
| Maven | 3.8+ |
| MySQL | 8.0 |
| Redis | 6 / 7 |

### 3. 初始化数据库

项目默认数据库名：

```text
optical_shop
```

导入 SQL：

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/optical_shop.sql
```

如果你在 Windows PowerShell 里遇到 `<` 重定向问题，可以使用：

```powershell
cmd /c 'mysql -u root -p --default-character-set=utf8mb4 < "sql\optical_shop.sql"'
```

### 4. 配置数据库和 Redis

项目不会在仓库里保存真实密码。你可以通过环境变量配置：

```bash
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_DATABASE=optical_shop
MYSQL_USERNAME=root
MYSQL_PASSWORD=your_mysql_password
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
```

也可以参考：

```text
src/main/resources/application-example.yml
.env.example
```

本地临时开发时，也可以创建：

```text
src/main/resources/application-local.yml
```

这个文件已经加入 `.gitignore`，不会被提交到 GitHub。

### 5. 启动 Redis

默认 Redis 地址：

```text
127.0.0.1:6379
```

本地无密码 Redis 即可运行。云服务器部署时建议设置 Redis 密码。

### 6. 启动后端

本项目是 Maven + Spring Boot 项目：

```bash
mvn clean package
mvn spring-boot:run
```

或者运行 Jar：

```bash
java -jar target/optical-shop-system-1.0.0.jar
```

访问：

```text
http://localhost:8080
```

### 7. 默认账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | 123456 |
| 店员 | staff | 123456 |
| 验光师 | opt | 123456 |
| 店长 | manager | 123456 |

> 默认账号用于课程演示。正式部署前请修改密码，并不要把真实密码提交到仓库。

## 数据库说明

数据库文档见：

```text
docs/database.md
```

SQL 文件：

```text
sql/optical_shop.sql
```

主要数据表包括：

- employee：员工账号表
- product：商品档案表
- inventory：库存表
- customer：客户 / 会员表
- prescription：验光记录表
- sale_order：销售订单主表
- sale_order_detail：销售订单明细表
- supplier：供应商表
- purchase_order：采购订单主表
- purchase_order_detail：采购明细表
- after_sale_service：售后服务表
- system_log：系统日志表

## 前端视图演示

截图目录：

```text
docs/images
```

当前仓库预留了截图位置，你可以运行系统后把页面截图放进去。

### 登录页面

> 请将截图放入：`docs/images/login.png`

![登录页面](docs/images/login.png)

### 首页 / 控制台

> 请将截图放入：`docs/images/dashboard.png`

![首页 / 控制台](docs/images/dashboard.png)

### 商品管理页面

> 请将截图放入：`docs/images/goods-management.png`

![商品管理页面](docs/images/goods-management.png)

### 库存管理页面

> 请将截图放入：`docs/images/inventory-management.png`

![库存管理页面](docs/images/inventory-management.png)

### 会员管理页面

> 请将截图放入：`docs/images/member-management.png`

![会员管理页面](docs/images/member-management.png)

### 销售订单页面

> 请将截图放入：`docs/images/order-management.png`

![销售订单页面](docs/images/order-management.png)

### 数据统计页面

> 请将截图放入：`docs/images/statistics.png`

![数据统计页面](docs/images/statistics.png)

## 部署说明

详细部署文档见：

```text
docs/deployment.md
```

项目支持：

- 本地运行
- Spring Boot Jar 部署
- Docker Compose 部署
- Nginx 反向代理
- 云服务器部署，推荐 Ubuntu 22.04 或 CentOS

## 后续计划

- 完善登录权限与角色管理
- 增加 Redis 缓存优化
- 增强销售数据统计图表
- 增强库存预警
- 完善会员积分系统
- 增加 Docker 部署实践截图
- 增加云服务器部署教程截图
- 优化前端页面交互
- 补充接口文档
- 补充单元测试
- 增加密码加密存储，例如 BCrypt

## GitHub 仓库描述建议

中文描述：

```text
基于 Java Web 的眼镜店经营管理系统，适合课程设计、项目学习和二次开发。
```

英文描述：

```text
A Java Web based optical store management system for course design, learning and further development.
```

## GitHub Topics 建议

```text
java
java-web
spring-boot
spring-mvc
mybatis-plus
mysql
redis
thymeleaf
bootstrap
management-system
course-design
optical-store
learning-project
```

## Git 提交流程

如果你要把项目提交到 GitHub，可以在本机执行下面的命令。

> 隐私提醒：不要把真实邮箱、数据库密码、Redis 密码或服务器密码写进仓库文件。Git 邮箱建议使用 GitHub 提供的 noreply 邮箱，并且只通过本机 `git config` 设置，不写进 README 或配置文件。

```bash
git init
git config user.name "520love-killer"
git config user.email "<your-github-noreply-email>"
git branch -M main
git remote add origin https://github.com/520love-killer/JavaWeb-Optical-Store-Management-System.git
git add .
git commit -m "docs: prepare v1.0 learning version"
git push -u origin main
```

如果本地已经存在 `origin`，使用：

```bash
git remote set-url origin https://github.com/520love-killer/JavaWeb-Optical-Store-Management-System.git
```

如果 push 被拒绝，可能是远程仓库已经有 README 或历史提交，可以先拉取：

```bash
git pull origin main --allow-unrelated-histories
git push -u origin main
```

## 贡献

欢迎提交 Issue 和 Pull Request。你可以：

- 提交 bug
- 优化 README
- 补充部署教程
- 优化前端页面
- 改进后端接口
- 补充数据库设计
- 提出功能建议

贡献说明见：

```text
CONTRIBUTING.md
```

## License

本项目使用 MIT License，详见：

```text
LICENSE
```
