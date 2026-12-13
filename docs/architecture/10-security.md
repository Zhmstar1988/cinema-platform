# 10 - 安全架构

## 1. OAuth2 + JWT RS256

```
用户登录流程:
  [前端] → POST /api/auth/login {username, password, captcha}
  [auth-service]
    → BCrypt 密码比对
    → Redis 风控检查 (LOGIN_FAIL:{username} INCR)
    → 5次失败 → LOGIN_LOCKED 30min
    → 生成 AccessToken (RS256, 2h) + RefreshToken (7d)
    → RefreshToken 写入 DB + Redis
    → 返回 {accessToken, refreshToken, expiresIn}
```

## 2. RBAC 权限模型

```
ROLE_ADMIN          → 全部权限
ROLE_OPERATOR       → 影院/影厅/场次/排片 管理权限
ROLE_FINANCE        → 订单/退款/销售报表
ROLE_USER           → 浏览/购票/收藏/评论

每个 Controller 方法通过 @PreAuthorize("hasRole('ROLE_ADMIN')") 控制
AdminXXXController 仅限 ROLE_ADMIN 访问
```

## 3. 风控 8 规则

| 规则 | 检测 | 处置 |
|------|------|------|
| ① 密码错误 5 次 | Redis INCR LOGIN_FAIL | 锁定 30min |
| ② 验证码防暴力 | 图形验证码 + Redis TTL | 5min 过期 |
| ③ 短信验证码 | 同一手机号 60s 限 3 次 | Redis 计数器 |
| ④ IP 限流 | Sentinel 滑动窗口 | 100 QPS/IP |
| ⑤ 选座频率 | Redis Lua + SETNX | 同一用户 1min 限 5 次 |
| ⑥ 购票黑名单 | Redis SET | 风控命中 → ACL 拒绝 |
| ⑦ SQL 注入 | Gateway WAF + MyBatis 参数化 | 拒绝请求 |
| ⑧ 敏感数据脱敏 | UserProfile.username → A***X | 日志/接口输出 |

## 4. JWT RS256 非对称加密

```
生成密钥对 (JDK keytool)
$ keytool -genkeypair -alias cinema -keyalg RSA -keysize 2048 \
    -keystore cinema.jks -storepass cinema123

提取公钥
$ keytool -exportcert -alias cinema -keystore cinema.jks \
    | openssl x509 -inform DER -pubkey

生产环境公钥/私钥存储于 K8s Secret:
  kubectl create secret generic cinema-jwt \
    --from-file=public.key=... --from-file=private.key=...
```

## 5. 内部服务间调用安全

```
方式 A: Gateway 统一 JWT 验签后透传 X-User-Id 等 header
方式 B: 内部调用通过 @InternalApi 标记 + 内部 HS256 Token (JWT_INTERNAL_SECRET)
方式 C: Istio PeerAuthentication STRICT mTLS (order-service 等核心交易)
```
