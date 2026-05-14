# 数据库说明

本项目使用 MySQL 8.0 作为业务数据存储，数据库初始化脚本位于：

```text
sql/optical_shop.sql
```

## 数据库名称

```text
optical_shop
```

SQL 脚本中已经包含：

- 建库语句
- 建表语句
- 索引和外键
- 初始化测试数据
- 默认登录账号

## 导入方式

Linux / macOS / Git Bash：

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/optical_shop.sql
```

Windows PowerShell：

```powershell
cmd /c 'mysql -u root -p --default-character-set=utf8mb4 < "sql\optical_shop.sql"'
```

如果 MySQL 客户端不在 PATH 中，请使用 `mysql.exe` 的完整路径。

## 主要数据表

| 表名 | 作用 |
|---|---|
| employee | 员工账号表，保存登录账号、角色、状态等信息 |
| product | 商品档案表，保存镜框、镜片、护理液等商品信息 |
| inventory | 库存表，保存商品库存数量、批号、有效期、库位等信息 |
| customer | 客户 / 会员表，保存客户基础信息、会员等级、积分和基础度数 |
| prescription | 验光记录表，保存客户验光历史 |
| sale_order | 销售订单主表，保存客户、销售员、金额、支付方式和状态 |
| sale_order_detail | 销售订单明细表，保存订单中的商品、数量、单价和小计 |
| supplier | 供应商表，保存供应商档案 |
| purchase_order | 采购订单主表，保存供应商、采购员工、总金额和状态 |
| purchase_order_detail | 采购订单明细表，保存采购商品、数量、采购价和小计 |
| after_sale_service | 售后服务表，保存维修、退货、换货、清洗、调整等记录 |
| system_log | 系统日志表，预留操作日志记录 |

## 默认账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | 123456 |
| 店员 | staff | 123456 |
| 验光师 | opt | 123456 |
| 店长 | manager | 123456 |

> 这些账号仅用于学习和课程演示。正式部署前请修改密码，并考虑改造为 BCrypt 等加密存储。

## 数据库设计说明

本项目的数据库设计偏课程设计和学习用途，主键统一使用 `BIGINT AUTO_INCREMENT`，金额字段使用 `DECIMAL`，时间字段使用 `DATETIME` 或 `DATE`。

销售扣库存和采购入库已经在 Service 层使用事务处理，库存真实数据以 MySQL 为准，Redis 只用于缓存和辅助控制。
