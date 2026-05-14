# 开发说明

这份文档写给想阅读源码、二次开发或参与贡献的同学。

## 1. 项目类型

本项目是 **Spring Boot + Thymeleaf 前后端不分离项目**。

没有独立 Vue / React 前端工程，也没有 `package.json`。

## 2. 启动流程

1. 启动 MySQL。
2. 导入 `sql/optical_shop.sql`。
3. 启动 Redis。
4. 设置数据库和 Redis 环境变量。
5. 启动 Spring Boot。

```bash
mvn spring-boot:run
```

或：

```bash
java -jar target/optical-shop-system-1.0.0.jar
```

## 3. 后端入口

启动类：

```text
src/main/java/com/example/optical/OpticalShopApplication.java
```

包名：

```text
com.example.optical
```

## 4. 代码结构

```text
config      配置类，包括 Redis、Web 拦截器
controller  页面和接口控制器
dto         表单请求对象
entity      数据库实体
mapper      MyBatis-Plus Mapper
service     业务接口
service.impl 业务实现
utils       工具类
vo          页面展示对象
```

## 5. 页面位置

Thymeleaf 页面：

```text
src/main/resources/templates
```

静态资源：

```text
src/main/resources/static
```

当前页面使用 Bootstrap 5 和少量原生 JavaScript。

## 6. Controller 位置

```text
src/main/java/com/example/optical/controller
```

主要控制器：

- LoginController
- IndexController
- EmployeeController
- ProductController
- InventoryController
- CustomerController
- PrescriptionController
- SaleOrderController
- PurchaseController
- SupplierController
- AfterSaleController
- StatisticsController

## 7. 数据库配置位置

默认配置：

```text
src/main/resources/application.yml
```

示例配置：

```text
src/main/resources/application-example.yml
```

敏感信息请使用环境变量或本地配置文件，不要提交到 GitHub。

## 8. Redis 配置位置

```text
src/main/java/com/example/optical/config/RedisConfig.java
src/main/java/com/example/optical/utils/RedisUtil.java
```

当前 Redis 用途：

- 登录 Session
- 登录验证码
- 商品详情缓存
- 库存预警缓存
- 首页统计缓存
- 销售订单防重复提交

## 9. 前端请求后端方式

本项目主要通过 Thymeleaf 表单提交和后端页面跳转完成请求。

少量统计数据接口返回 JSON，例如：

```text
GET /statistics/chart-data
```

销售创建页面使用 JavaScript 做金额计算。

## 10. 常见问题

### 验证码错误或已过期

确认 Redis 已启动：

```bash
redis-cli ping
```

返回 `PONG` 才正常。

### 数据库连接失败

确认 `MYSQL_PASSWORD` 等环境变量是否正确，数据库是否已经导入 SQL。

### 端口被占用

修改 `application.yml`：

```yaml
server:
  port: 8081
```

或关闭占用 8080 的进程。

### 中文路径导致 Maven 或命令异常

如果某些命令在中文路径下异常，可以尝试把项目复制到英文路径，例如：

```text
D:\develop\optical-shop-system
```

## 11. 二次开发建议

可以优先从这些方向改进：

- 密码加密存储
- Spring Security 权限控制
- 操作日志 AOP
- 退货与库存回滚
- 商品图片上传
- Excel 导入导出
- 接口文档
- 单元测试
- 更完整的 Docker 部署说明
