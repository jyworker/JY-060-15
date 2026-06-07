# JWT安全改进对话记录

**日期：** 2026-06-07

---

## 用户需求

当前 `JwtUtil` 将 `JWT_KEY` 以明文常量硬编码、且缺少 refresh token 机制，14 天 TTL 内 token 失效或泄露后无法吊销。请排查所有使用点（`JwtAuthenticationTokenFilter`、WebSocket 鉴权 `JwtAuthentication` 等），将密钥外移到配置/环境变量、引入 access + refresh 双 token、增加黑名单（Redis）失效机制，并保证旧客户端在迁移期内可平滑过渡。

---

## 解决方案

### 1. 密钥外移到配置/环境变量

**修改文件：**
- `application.properties`
- `JwtProperties.java` (新增)

**配置项说明：**
| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `jwt.secret` | JWT签名密钥，支持环境变量`JWT_SECRET`覆盖 | 原有硬编码密钥（兼容） |
| `jwt.access-token-ttl` | Access Token有效期（毫秒） | 1800000 (30分钟) |
| `jwt.refresh-token-ttl` | Refresh Token有效期（毫秒） | 1209600000 (14天) |
| `jwt.token-type-access` | Access Token类型标识 | `access` |
| `jwt.token-type-refresh` | Refresh Token类型标识 | `refresh` |
| `jwt.claim-token-type` | Token类型的Claim键名 | `token_type` |
| `jwt.blacklist-prefix` | Redis黑名单key前缀 | `jwt:blacklist:` |

---

### 2. Access + Refresh 双Token机制

**修改文件：** `JwtUtil.java`

**新增方法：**
- `createAccessToken(String subject)` - 创建Access Token（30分钟）
- `createRefreshToken(String subject)` - 创建Refresh Token（14天）
- `isAccessToken(Claims)` - 检查是否为Access Token
- `isRefreshToken(Claims)` - 检查是否为Refresh Token
- `getTokenId(Claims)` - 获取Token ID（用于吊销）
- `getExpirationTime(Claims)` - 获取Token过期时间

**Token结构：** 在JWT的Payload中增加`token_type`字段区分类型

---

### 3. Redis黑名单失效机制

**新增文件：**
- `TokenBlacklistService.java` (接口)
- `TokenBlacklistServiceImpl.java` (实现)

**功能：**
- `addToBlacklist(tokenId, expireTimeMillis)` - 将Token加入黑名单，自动设置TTL
- `isBlacklisted(tokenId)` - 检查Token是否已被吊销

**注意：** 利用Redis自带的TTL特性，过期Token自动清理，无需手动维护

---

### 4. 鉴权组件更新

#### 4.1 HTTP请求过滤器
**修改文件：** `JwtAuthenticationTokenFilter.java`

- 增加Token类型校验：仅允许Access Token访问API
- 增加黑名单检查：已吊销的Token返回401
- 兼容旧Token：无`token_type`字段的旧Token默认为Access Token

#### 4.2 WebSocket鉴权
**修改文件：** `JwtAuthentication.java`

- 改造为Spring组件，支持注入TokenBlacklistService
- 增加Token类型校验和黑名单检查
- 黑名单Token返回-1，连接会被关闭

---

### 5. 新增接口

**修改/新增文件：**
- `TokenService.java` (新增)
- `TokenServiceImpl.java` (新增)
- `LoginController.java`

#### 5.1 刷新Token接口
```
POST /api/user/account/token/refresh/
Body: {"refresh_token": "xxx"}
```
返回：新的`access_token`和`refresh_token`（旧refresh token自动吊销）

#### 5.2 登出接口
```
POST /api/user/account/logout/
Header: Authorization: Bearer <token>
```
将当前Token加入黑名单

---

### 6. 登录接口更新

**修改文件：** `LoginServiceImpl.java`

登录接口现在返回三个字段：
- `token` - Access Token（**向后兼容旧客户端**）
- `access_token` - Access Token（新字段）
- `refresh_token` - Refresh Token（新字段）

---

### 7. 旧客户端平滑过渡方案

**兼容措施：**

1. **配置兼容**：默认密钥与原硬编码一致，旧Token可正常解析
2. **方法兼容**：`createJWT()`方法保留（标记`@Deprecated`），内部转发到`createAccessToken()`
3. **Token解析兼容**：`isAccessToken()`对没有`token_type`字段的旧Token返回`true`
4. **登录响应兼容**：同时返回`token`（旧字段）和新字段，旧客户端无需修改
5. **安全配置更新**：`SecurityConfig.java` 中放行refresh接口

---

### 8. API使用说明

**新客户端流程：**
1. 登录 → 获取`access_token`(30min) + `refresh_token`(14天)
2. 调用API → 使用`access_token`
3. `access_token`过期 → 调用`/refresh/`用`refresh_token`换新token
4. 登出 → 调用`/logout/`吊销token

**旧客户端流程：**
- 无需任何修改，继续使用`token`字段即可正常工作
- 后续可逐步升级使用双token机制

---

## 验证结果

项目编译成功（BUILD SUCCESS），所有修改已通过编译验证。

---

## 变更文件清单

### 新增文件
1. `backendcloud/backend/src/main/java/com/myweb/backend/config/JwtProperties.java`
2. `backendcloud/backend/src/main/java/com/myweb/backend/service/TokenBlacklistService.java`
3. `backendcloud/backend/src/main/java/com/myweb/backend/service/impl/TokenBlacklistServiceImpl.java`
4. `backendcloud/backend/src/main/java/com/myweb/backend/service/user/account/TokenService.java`
5. `backendcloud/backend/src/main/java/com/myweb/backend/service/impl/user/account/TokenServiceImpl.java`

### 修改文件
1. `backendcloud/backend/src/main/resources/application.properties`
2. `backendcloud/backend/src/main/java/com/myweb/backend/utils/JwtUtil.java`
3. `backendcloud/backend/src/main/java/com/myweb/backend/config/filter/JwtAuthenticationTokenFilter.java`
4. `backendcloud/backend/src/main/java/com/myweb/backend/consumer/utils/JwtAuthentication.java`
5. `backendcloud/backend/src/main/java/com/myweb/backend/service/impl/user/account/LoginServiceImpl.java`
6. `backendcloud/backend/src/main/java/com/myweb/backend/controller/user/account/LoginController.java`
7. `backendcloud/backend/src/main/java/com/myweb/backend/config/security/SecurityConfig.java`
