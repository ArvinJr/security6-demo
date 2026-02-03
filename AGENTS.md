# AGENTS.md

本文档提供项目上下文信息，帮助 AI 助手更好地理解和操作此代码库。

## 项目概述

这是一个基于 Spring Boot 3.5.10 + Spring Security 6 的多认证方式演示项目。项目实现了完整的 JWT 认证体系，支持多种登录方式和访问控制策略，用于展示 Spring Security 6 的核心功能和最佳实践。

### 主要特性

- 多种登录方式：用户名密码登录、短信验证码登录、Gitee OAuth2 登录
- JWT 令牌认证：使用 RSA 非对称加密进行令牌签名和验证
- OpenAPI 认证：支持第三方 API 访问认证
- 自定义认证流程：自定义 Authentication、Filter 和 Provider
- 统一异常处理：自定义认证和授权异常处理器
- 非对称密钥管理：使用 RSA 2048 位密钥对
- 令牌过期管理：支持访问令牌和刷新令牌的独立过期时间配置

## 技术栈

- **Java**: 21
- **Spring Boot**: 3.5.10
- **Spring Security**: 6.x
- **JWT**: jjwt 0.13.0
- **构建工具**: Maven
- **其他技术**:
  - MapStruct 1.6.3 (对象映射)
  - Lombok (简化代码)
  - Gson (JSON 处理)

## 项目结构

```
src/main/java/com/arvinxy/
├── ResultCode.java              # 响应状态码枚举
├── Security6DemoApplication.java # 应用主类
├── commons/                     # 通用组件
│   └── BaseException.java       # 基础异常类
├── config/                      # 配置类
│   ├── CoreProperties.java      # 核心配置属性（JWT 密钥、Gitee 配置等）
│   └── SecurityConfig.java      # Spring Security 安全配置
├── controller/                  # 控制器
│   ├── TestDemoController.java  # 测试接口
│   └── GiteeLoginConfigController.java # Gitee 登录配置接口
├── domain/                      # 领域模型
│   ├── Result.java              # 统一响应结果
│   ├── dao/                     # 数据访问对象
│   │   └── User.java            # 用户实体
│   ├── dto/                     # 数据传输对象
│   │   ├── SmsDto.java          # 短信登录 DTO
│   │   └── UsernameDto.java     # 用户名登录 DTO
│   └── resp/                    # 响应对象
│       ├── DataResp.java        # 数据响应包装
│       └── Resp.java            # 响应包装
├── handler/                     # 处理器
│   ├── exception/               # 异常处理器
│   │   ├── CustomAuthenticationExceptionHandler.java
│   │   ├── CustomAuthorizationExceptionHandler.java
│   │   └── CustomSecurityExceptionHandler.java
│   ├── login/                   # 登录处理器
│   │   ├── LoginFailHandler.java
│   │   ├── LoginSuccessHandler.java
│   │   ├── UserLoginInfo.java
│   │   ├── oauth2/              # OAuth2 认证
│   │   │   └── gitee/           # Gitee OAuth2
│   │   │       ├── GiteeApiClient.java
│   │   │       ├── GiteeAuthentication.java
│   │   │       ├── GiteeAuthenticationFilter.java
│   │   │       ├── GiteeAuthenticationProvider.java
│   │   │       └── GiteeLoginConfigController.java
│   │   ├── sms/                 # 短信认证
│   │   │   ├── SmsAuthentication.java
│   │   │   ├── SmsAuthenticationFilter.java
│   │   │   └── SmsAuthenticationProvider.java
│   │   └── username/            # 用户名认证
│   │       ├── UsernameAuthentication.java
│   │       ├── UsernameAuthenticationFilter.java
│   │       └── UsernameAuthenticationProvider.java
│   └── resource/                # 资源访问处理器
│       ├── jwt/                 # JWT 认证
│       │   ├── JwtAuthentication.java
│       │   └── JwtAuthenticationFilter.java
│       └── openapi/             # OpenAPI 认证
│           ├── OpenApiAuthentication.java
│           ├── OpenApiAuthenticationFilter.java
│           └── OpenApiLoginInfo.java
├── mapper/                      # 数据映射器
│   └── UserMapper.java
└── service/                     # 业务服务
    ├── JwtService.java          # JWT 服务
    └── UserService.java         # 用户服务
```

## 构建和运行

### 构建项目

```bash
mvn clean compile
```

### 运行项目

```bash
mvn spring-boot:run
```

### 运行测试

```bash
mvn test
```

### 打包项目

```bash
mvn clean package
```

## API 端点

### 登录接口

#### 用户名密码登录
- **路径**: `POST /user/login/username`
- **请求体**:
  ```json
  {
    "username": "用户名",
    "password": "密码"
  }
  ```
- **响应**: 登录成功返回 JWT 令牌

#### 短信验证码登录
- **路径**: `POST /user/login/sms`
- **请求体**:
  ```json
  {
    "phone": "手机号",
    "code": "验证码"
  }
  ```
- **响应**: 登录成功返回 JWT 令牌

#### Gitee OAuth2 登录
- **路径**: `POST /user/login/gitee`
- **请求体**:
  ```json
  {
    "code": "Gitee 授权码"
  }
  ```
- **响应**: 登录成功返回 JWT 令牌

**OAuth2 流程说明**:
1. 前端调用 `GET /public/login/gitee/config` 获取 Gitee 配置
2. 使用获取的 `clientId` 和 `redirectUri` 在 Gitee 进行 OAuth2 授权
3. Gitee 回调到 `gitee-callback.html` 页面，携带授权码
4. `gitee-callback.html` 将授权码转发到 `POST /user/login/gitee`
5. 后端使用授权码换取用户信息并返回 JWT 令牌

#### Gitee 配置端点
- **路径**: `GET /public/login/gitee/config`
- **响应**:
  ```json
  {
    "code": "SUCCESS",
    "data": {
      "clientId": "Gitee 应用客户端 ID",
      "redirectUri": "OAuth2 回调地址"
    }
  }
  ```

### 业务接口

#### 业务接口 1（需要 JWT 认证）
- **路径**: `GET /open-api/business-1`
- **认证方式**: JWT Bearer Token
- **响应**: 返回当前登录用户信息

#### 业务接口 2（需要 OpenAPI 认证）
- **路径**: `GET /open-api/business-2`
- **认证方式**: OpenAPI 自定义认证
- **响应**: 返回 OpenAPI 登录信息

#### 业务接口 3（公开访问）
- **路径**: `GET /open-api/business-3`
- **认证方式**: 无需认证
- **响应**: 返回匿名认证信息

## JWT 密钥管理

### 生成 RSA 密钥对

项目使用 RSA 2048 位非对称加密算法进行 JWT 令牌签名。

#### 生成私钥

```bash
openssl genpkey \
  -algorithm RSA \
  -pkeyopt rsa_keygen_bits:2048 \
  -out keys/rsa-private.pem
```

#### 导出公钥

```bash
openssl rsa \
  -pubout \
  -in keys/rsa-private.pem \
  -out keys/rsa-public.pem
```

#### 提取 Base64 密钥内容

**私钥**:
```bash
cat keys/rsa-private.pem \
 | grep -v "PRIVATE KEY" \
 | tr -d '\n'
```

**公钥**:
```bash
cat keys/rsa-public.pem \
 | grep -v "PUBLIC KEY" \
 | tr -d '\n'
```

#### 配置密钥

将提取的 Base64 密钥内容配置到 `application.yaml` 中：

```yaml
login:
  jwt:
    private-key: "你的私钥 Base64 内容"
    public-key: "你的公钥 Base64 内容"
```

## 开发约定

### 认证流程设计

项目采用 Spring Security 6 的标准认证流程，通过以下三个核心组件实现自定义认证：

1. **Authentication**: 表示认证令牌，包含认证主体、凭证等信息
2. **Filter**: 拦截请求，提取认证信息，创建 Authentication 对象
3. **Provider**: 执行实际的认证逻辑，验证 Authentication 对象

### 安全配置策略

项目使用多个 SecurityFilterChain 实现不同的访问控制策略：

- `loginFilterChain`: 处理登录请求，支持多种登录方式
- `business1ApiFilterChain`: 处理需要 JWT 认证的业务接口
- `business2ApiFilterChain`: 处理需要 OpenAPI 认证的业务接口
- `business3ApiFilterChain`: 处理公开访问的业务接口

### 异常处理

所有安全相关的异常都通过自定义处理器返回统一的 JSON 响应格式：

- `CustomAuthenticationExceptionHandler`: 处理认证失败异常（401）
- `CustomAuthorizationExceptionHandler`: 处理授权失败异常（403）
- `CustomSecurityExceptionHandler`: 处理其他安全相关异常

### 代码风格

- 使用 Lombok 简化代码
- 使用 MapStruct 进行对象映射
- 统一使用 `Result` 类作为响应包装
- 所有认证相关信息存储在 `SecurityContextHolder` 中

### 配置管理

- 使用 `@ConfigurationProperties` 绑定配置
- JWT 密钥和 Gitee OAuth2 配置在 `application.yaml` 中
- Spring Security 日志级别设置为 DEBUG 以便于调试

## 关键配置

### application.yaml

```yaml
spring:
  application:
    name: security6-demo

logging:
  level:
    org.springframework.security: DEBUG

login:
  # 令牌过期时间配置
  token-expire-minutes: 10        # 访问令牌过期时间（分钟）
  refresh-token-expire-days: 30   # 刷新令牌过期时间（天）

  # JWT 配置
  jwt:
    private-key: "RSA 私钥（Base64 编码）"
    public-key: "RSA 公钥（Base64 编码）"

  # Gitee OAuth2 配置
  gitee:
    client-id: "Gitee 应用客户端 ID"
    client-secret: "Gitee 应用客户端密钥"
    redirect-uri: "OAuth2 回调地址（如: http://localhost:8080/gitee-callback.html）"
```

## 常见任务

### 添加新的登录方式

1. 在 `handler/login/` 下创建新的认证相关类：
   - `NewAuthentication` - 自定义 Authentication
   - `NewAuthenticationFilter` - 自定义 Filter
   - `NewAuthenticationProvider` - 自定义 Provider

2. 在 `SecurityConfig` 中配置新的认证 Filter 和 Provider

3. 在 `domain/dto/` 下创建请求 DTO

### 添加新的业务接口

1. 在 `TestDemoController` 中添加新的端点

2. 在 `SecurityConfig` 中创建或修改对应的 SecurityFilterChain

3. 选择合适的认证方式（JWT、OpenAPI 或公开访问）

### 添加 OAuth2 登录方式

以 Gitee OAuth2 为例：

1. 创建 `handler/login/oauth2/gitee/` 目录和以下文件：
   - `GiteeApiClient.java` - 调用 Gitee API 获取用户信息
   - `GiteeAuthentication.java` - 自定义 Authentication
   - `GiteeAuthenticationFilter.java` - 自定义 Filter
   - `GiteeAuthenticationProvider.java` - 自定义 Provider

2. 在 `config/CoreProperties.java` 中添加 OAuth2 配置属性

3. 在 `SecurityConfig.loginFilterChain` 中添加新的 Filter

4. 创建回调页面 `src/main/resources/static/gitee-callback.html`

5. 添加配置端点 `GET /public/login/gitee/config`

### 证书轮换

当需要更换 JWT 密钥时：

1. 使用 OpenSSL 生成新的 RSA 密钥对
2. 提取 Base64 编码的公钥和私钥
3. 更新 `application.yaml` 中的密钥配置
4. 重启应用使配置生效

注意：密钥更换后，所有旧的 JWT 令牌将失效，用户需要重新登录。

## 注意事项

- JWT 访问令牌默认有效期为 10 分钟，刷新令牌默认有效期为 30 天
- 生产环境中应将密钥信息存储在安全的密钥管理系统中
- 调试时 Spring Security 日志已开启 DEBUG 级别
- 项目使用了 Spring Security 6 的新特性，与旧版本有所不同
- Gitee OAuth2 需要在 Gitee 平台创建应用并获取 client-id 和 client-secret
- OAuth2 回调地址必须在 Gitee 应用配置中注册

## 项目文件说明

### 核心文件

- `ResultCode.java`: 定义响应状态码枚举
- `domain/resp/DataResp.java` 和 `domain/resp/Resp.java`: 统一响应包装类
- `commons/BaseException.java`: 基础异常类

### 静态资源

- `src/main/resources/static/gitee-callback.html`: Gitee OAuth2 回调处理页面
- `src/main/resources/static/home-page.html`: 首页
- `src/main/resources/static/index.html`: 索引页

### HTTP 请求文件

- `demo-requests.http`: 基础功能测试请求
- `gitee-requests.http`: Gitee OAuth2 相关测试请求
