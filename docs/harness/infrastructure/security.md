# 安全规范

## 当前认证事实

- 登录态保存在服务端 `HttpSession`；Spring Security Crypto BCrypt 用于密码处理，扫描未发现 Spring Security Web 过滤链。
- 服务层按登录用户、角色、账号状态、商品所有权及订单参与方执行业务权限检查。接口细节见 API 知识文件与领域模型。
- 数据库连接配置通过 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 环境变量覆盖；管理员引导凭据由 `SCHOOLSWAP_ADMIN_USERNAME`、`SCHOOLSWAP_ADMIN_PASSWORD` 提供。

## 需求评审

新增入口应明确未登录、越权、跨资源访问与非法输入的处理，并验证拒绝路径。日志脱敏、会话 cookie 属性、密钥轮换、生产凭据管理和依赖漏洞检查流程尚未由扫描确认，标记为待确认；不得假设已配置。
