# JWT 公私钥的生成和使用

TODO:

- [ ] 证书轮换
- [x] 二次封装 `AbstractAuthenticationProcessingFilter` 以简化 `SecurityConfig`
    - 可以尝试将登陆用Filter注入spring ioc容器管理
- [x] 手工处理 `OncePerRequestFilter` 的response
- [ ] 登录接口防抖/节流

## 1. 生成密钥对

### 1.1生成 JWT 私钥

```shell
openssl genpkey \
  -algorithm RSA \
  -pkeyopt rsa_keygen_bits:2048 \
  -out keys/rsa-private.pem
```

### 1.2从私钥导出公钥

```shell
openssl rsa \
  -pubout \
  -in keys/rsa-private.pem \
  -out keys/rsa-public.pem
```

## 2. 提取纯 base64 密钥内容

### 2.1 提取私钥

```shell
cat keys/rsa-private.pem \
 | grep -v "PRIVATE KEY" \
 | tr -d '\n'
```

### 2.2 提取公钥

```shell
cat keys/rsa-public.pem \
 | grep -v "PUBLIC KEY" \
 | tr -d '\n'
```

---

# redis用户态维护

```text
auth:login:{uid}:{platform}     -> sessionId
auth:session:{sessionId}        -> Hash
auth:user:sessions:{uid}        -> Set (optional)

auth:refresh:{refreshId}        -> Hash
auth:session:refresh:{sessionId} -> refreshId
```

- `auth:login:{uid}:{platform}` String 用于限制一个用户在某一个平台只能登录一个
    - `sessionId`
- `auth:session:{sessionId}` Hash 用于保存用户登录信息
    - `userId`
    - `platform`
- `auth:user:sessions:{uid}` Set 用于保存用户所有登录状态
    - `sessionId`
- `auth:refresh:{refreshId}` Hash 用于保存用户refresh信息
    - `userId`
    - `platform`
- `auth:session:refresh:{sessionId}` String 用于保存用户登录状态对应的refreshId 便于踢人
    - `refreshId` 
