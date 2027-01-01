# 校园拾集（SchoolSwap）

校园二手交易平台毕设 MVP。后端采用 Spring Boot、MyBatis 和 MySQL，前端采用 Vue 3 与 Vite。项目提供用户注册登录、商品发布与搜索、订单流转、个人资料及管理员用户管理。

## 环境要求

- JDK 21
- Maven 3.9+
- Node.js 22.12+（Vite 8 要求）和 npm
- MySQL 8.0+

## 本地运行

1. 创建数据库并导入表结构：

   ```sql
   CREATE DATABASE schoolswap CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   ```

   PowerShell 中执行以下命令导入表结构：

   ```powershell
   mysql -u root -p --execute="CREATE DATABASE IF NOT EXISTS schoolswap CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"
   $schema = (Resolve-Path 'backend/src/main/resources/db/schema.sql').Path.Replace('\', '/')
   mysql -u root -p --database=schoolswap --execute="SOURCE $schema"
   ```

   `-p` 会交互式提示数据库 root 密码。

2. 配置数据库环境变量并启动后端。默认连接值见 `backend/src/main/resources/application.yml`；本地可通过 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 覆盖：

   ```powershell
   .\scripts\start-local-mysql.ps1
   cd backend
   mvn spring-boot:run
   ```

3. 另开终端启动前端：

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

   打开 Vite 显示的本地地址（默认 `http://localhost:5173`）。Vite 会把 `/api` 和 `/uploads` 请求代理到后端 8080 端口。

预置管理员的用户名通过 `SCHOOLSWAP_ADMIN_USERNAME` 配置（默认 `admin`），密码必须通过 `SCHOOLSWAP_ADMIN_PASSWORD` 注入；仓库不包含默认密码。可将个人凭据保存在当前 Windows 用户环境中（把占位文字换成自己的强密码，设置后重新打开终端）：

```powershell
[Environment]::SetEnvironmentVariable('SCHOOLSWAP_ADMIN_USERNAME', 'admin', 'User')
[Environment]::SetEnvironmentVariable('SCHOOLSWAP_ADMIN_PASSWORD', '替换为自己的强密码', 'User')
```

普通用户可以在页面注册。

本地 `local` profile 首次启动会自动补齐演示数据（已有同名账号、商品和订单不会被覆盖或重复插入）。用于走查的账号如下，演示账号密码仅供本地开发：

| 账号 | 密码 | 用途 |
| --- | --- | --- |
| `demo_admin` | `DemoAdmin123!` | 管理员用户管理、商品下架 |
| `demo_buyer` | `DemoUser123!` | 买家下单、查看订单 |
| `demo_seller` | `DemoUser123!` | 发布商品、处理买家订单 |
| `demo_seller2` | `DemoUser123!` | 第二名卖家及订单另一方 |

演示数据包括在售商品，以及待确认、已确认、已完成和已取消订单。`test` profile 不加载这些数据；不要将本地演示凭据用于部署环境。

## 验证

```powershell
cd backend
mvn test
cd ..\frontend
npm run build
```

真实 MySQL 浏览器验收需要 Chrome 或 Edge，并在两个终端分别运行后端和前端，之后在前端目录执行冒烟脚本：

```powershell
# 后端终端
cd backend
mvn spring-boot:run

# 前端终端
cd frontend
npm run dev

# 验收终端
cd frontend
npm run test:browser
```

H2 可用于隔离的浏览器走查：在启动后端前设置 `$env:SPRING_PROFILES_ACTIVE='test'`。真实 MySQL 验收使用默认 `local` profile；当前本机的 DB 账号保存在 Windows 用户环境变量中。安装和验证结果见 [系统测试报告](docs/thesis/系统测试.md)。

## 毕设文档

- [需求分析](docs/thesis/需求分析.md)
- [数据库设计](docs/thesis/数据库设计.md)
- [系统测试](docs/thesis/系统测试.md)

OpenAPI 文档服务启动后可访问 `/swagger-ui.html`。
