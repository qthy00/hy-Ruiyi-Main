# 青田好游科技开发平台 - 项目文档

## 语言设置
**必须使用中文**与用户对话。

## MCP工具触发

| 触发词 | 工具 | 用途 |
|---------|------|----------|
| 深度分析、仔细思考、全面评估 | `sequential-thinking` | 链式推理，多步骤分析 |
| 最佳实践、官方文档、标准写法 | `context7` | Vue/Element Plus/UniApp等 |

## 项目概述

### 基本信息

| 项目属性 | 说明 |
|---------|------|
| **项目名称** | 青田好游科技开发平台（芋道/RuoYi-Vue-Pro） |
| **版本** | 2.6.3-SNAPSHOT |
| **开发框架** | Spring Boot 3.5.3 |
| **JDK版本** | JDK 21 |
| **Maven版本** | 3.8+ |
| **项目类型** | 多模块Spring Boot企业级开发平台 |

### 核心功能

本项目是一个基于Spring Boot的多模块企业级快速开发平台，主要提供以下核心能力：

1. **系统管理**：用户管理、角色权限、部门岗位、菜单管理、字典管理等基础功能
2. **多租户支持**：SaaS架构，支持多租户数据隔离与权限配置
3. **CMS内容管理**：文章发布、栏目管理、模板管理、静态化发布
4. **工作流引擎**：基于Flowable的流程设计、审批管理
5. **支付系统**：集成支付宝、微信支付，支持支付与退款
6. **商城系统**：商品管理、订单管理、会员中心
7. **基础设施**：代码生成、文件存储、定时任务、日志监控
8. **AI大模型**：集成多种AI服务（文心一言、通义千问、DeepSeek等）
9. **微信公众号**：账号管理、粉丝管理、消息自动回复

### 适用场景

- 企业级管理系统开发
- SaaS平台构建
- 电商商城系统
- 内容管理系统（CMS）
- 工作流审批系统
- 多租户业务平台

### 技术栈

#### 核心框架

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.5.3 | 应用开发框架 |
| Spring Security | 6.3.1 | 安全认证框架 |
| Spring MVC | 6.1.10 | Web MVC框架 |
| MyBatis Plus | 3.5.12 | ORM增强框架 |
| Dynamic Datasource | 4.3.1 | 动态数据源 |

#### 数据库与缓存

| 技术 | 版本 | 说明 |
|------|------|------|
| MySQL | 5.7/8.0+ | 主数据库 |
| Druid | 1.2.25 | 连接池与监控 |
| Redis | 5.0/6.0/7.0 | 缓存数据库 |
| Redisson | 3.49.0 | Redis客户端 |

#### 消息队列与任务调度

| 技术 | 版本 | 说明 |
|------|------|------|
| RabbitMQ | - | 消息队列 |
| Kafka | - | 消息队列 |
| RocketMQ | 2.3.3 | 消息队列 |
| Quartz | 2.3.2 | 定时任务 |

#### 其他组件

| 技术 | 版本 | 说明 |
|------|------|------|
| Flowable | 7.0.1 | 工作流引擎 |
| Swagger/Knife4j | 4.6.0 | API文档 |
| MapStruct | 1.6.3 | 对象转换 |
| Lombok | 1.18.38 | 代码简化 |
| Hutool | 6.0.0 | 工具库 |

---

## 项目结构

### 根目录结构

```
yudao-project/
├── pom.xml                          # 父POM，统一管理依赖版本
├── yudao-dependencies/              # BOM依赖管理模块
│   └── pom.xml
├── yudao-framework/                 # 框架扩展模块
│   ├── yudao-spring-boot-starter-web/       # Web启动器
│   ├── yudao-spring-boot-starter-security/  # 安全启动器
│   ├── yudao-spring-boot-starter-mybatis/   # MyBatis启动器
│   ├── yudao-spring-boot-starter-redis/     # Redis启动器
│   ├── yudao-spring-boot-starter-job/       # 定时任务启动器
│   ├── yudao-spring-boot-starter-mq/        # 消息队列启动器
│   ├── yudao-spring-boot-starter-biz-tenant/      # 多租户
│   ├── yudao-spring-boot-starter-biz-data-permission/ # 数据权限
│   └── yudao-common/                # 公共工具类
├── yudao-server/                    # 服务启动入口
│   └── src/main/java/cn/iocoder/yudao/server/
│       └── YudaoServerApplication.java    # 启动类
├── yudao-module-system/             # 系统模块（必选）
├── yudao-module-infra/              # 基础设施模块（必选）
├── yudao-module-member/             # 会员中心模块
├── yudao-module-cms/                # CMS内容管理模块
│   ├── yudao-module-cms-api/        # API接口定义
│   ├── yudao-module-cms-biz/        # 业务实现
│   ├── yudao-module-cms-member/     # 会员端接口
│   └── yudao-module-cms-search-biz/ # 搜索服务
├── yudao-module-bpm/                # 工作流模块
├── yudao-module-pay/                # 支付模块
├── yudao-module-mall/               # 商城模块
├── yudao-module-crm/                # CRM客户管理
├── yudao-module-erp/                # ERP企业资源
├── yudao-module-ai/                 # AI大模型模块
├── yudao-module-mp/                 # 微信公众号模块
├── yudao-module-report/             # 报表模块
├── yudao-module-bbs/                # 论坛模块
├── yudao-module-spider/             # 爬虫模块
├── yudao-module-search/             # 搜索模块
├── yudao-module-stat/               # 统计模块
├── yudao-module-tools/              # 工具模块
├── yudao-module-iot/                # 物联网模块
├── yudao-module-activation/         # 激活码模块
└── sql/                             # 数据库初始化脚本
    ├── mysql/                       # MySQL脚本
    ├── oracle/                      # Oracle脚本
    ├── postgresql/                  # PostgreSQL脚本
    └── ...
```

### 模块代码结构（以system模块为例）

```
yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/
├── controller/                      # 控制器层
│   ├── admin/                       # 管理后台接口
│   │   ├── user/                    # 用户管理
│   │   ├── role/                    # 角色管理
│   │   ├── dept/                    # 部门管理
│   │   ├── menu/                    # 菜单管理
│   │   ├── dict/                    # 字典管理
│   │   ├── tenant/                  # 租户管理
│   │   └── ...
│   └── app/                         # 用户APP接口
├── service/                         # 业务逻辑层
│   ├── user/                        # 用户服务
│   ├── role/                        # 角色服务
│   └── ...
├── dal/                             # 数据访问层
│   ├── dataobject/                  # 实体类（DO）
│   ├── mysql/                       # Mapper接口
│   └── redis/                       # Redis缓存
├── convert/                         # 对象转换器（MapStruct）
├── enums/                           # 枚举类
├── framework/                       # 框架扩展
└── api/                             # API接口定义
```

---

## 核心功能模块

### 1. 系统管理模块（yudao-module-system）

#### 1.1 用户管理
- **核心接口**：`/system/user/**
- **功能**：用户增删改查、密码重置、状态管理
- **关键表**：`system_users`
- **实体类**：`AdminUserDO`
  - 字段：id, username, password, nickname, deptId, postIds, email, mobile, sex, avatar, status

#### 1.2 角色权限管理
- **核心接口**：`/system/role/**`, `/system/permission/**`
- **功能**：角色定义、菜单分配、权限校验
- **关键表**：`system_role`, `system_role_menu`, `system_user_role`

#### 1.3 部门管理
- **核心接口**：`/system/dept/**`
- **功能**：部门树形结构、数据权限范围
- **关键表**：`system_dept`

#### 1.4 租户管理（SaaS核心）
- **核心接口**：`/system/tenant/**`
- **功能**：租户套餐、租户配置、数据隔离
- **关键表**：`system_tenant`, `system_tenant_package`
- **实现**：通过`TenantBaseDO`基类自动注入租户ID

#### 1.5 字典管理
- **核心接口**：`/system/dict/**`
- **功能**：系统字典、数据字典缓存
- **关键表**：`system_dict_type`, `system_dict_data`

### 2. CMS内容管理模块（yudao-module-cms）

#### 2.1 内容管理
- **核心接口**：`/cms/content/**`
- **功能**：内容发布、编辑、审核、上下架
- **关键表**：`cms_content`
- **实体类**：`CmsContentDO`
  - 字段：id, siteId, categoryId, title, content, contentType, status, publishDate, viewCount

#### 2.2 栏目管理
- **核心接口**：`/cms/column/**`
- **功能**：栏目树形结构、栏目权限
- **关键表**：`cms_column`

#### 2.3 模板管理
- **核心接口**：`/cms/template/**`
- **功能**：Freemarker模板、静态化发布

#### 2.4 题库考试功能
- **核心接口**：`/cms/paper/**`, `/cms/question/**`
- **功能**：试卷管理、题目管理、考试记录
- **关键表**：`cms_paper`, `cms_question`, `cms_exam`

### 3. 基础设施模块（yudao-module-infra）

#### 3.1 代码生成器
- **核心接口**：`/infra/codegen/**`
- **功能**：根据数据库表生成前后端代码
- **支持**：单表、树表、主子表

#### 3.2 文件管理
- **核心接口**：`/infra/file/**`
- **功能**：多存储源（本地、S3、FTP、数据库）
- **实现**：`FileClient`接口 + 多种实现类

#### 3.3 定时任务
- **核心接口**：`/infra/job/**`
- **功能**：Cron表达式、任务调度、执行日志
- **关键表**：`infra_job`, `infra_job_log`

#### 3.4 API日志
- **功能**：访问日志、错误日志记录
- **关键表**：`infra_api_access_log`, `infra_api_error_log`

### 4. 会员中心模块（yudao-module-member）

#### 4.1 会员管理
- **核心接口**：`/member/user/**`
- **功能**：会员注册、登录、信息管理
- **关键表**：`member_user`

#### 4.2 会员等级
- **核心接口**：`/member/level/**`
- **功能**：等级规则、成长值管理

### 5. 支付模块（yudao-module-pay）

#### 5.1 支付管理
- **核心接口**：`/pay/order/**`, `/pay/refund/**`
- **功能**：支付宝、微信支付对接
- **关键表**：`pay_order`, `pay_refund`, `pay_app`

### 6. 工作流模块（yudao-module-bpm）

#### 6.1 流程管理
- **核心接口**：`/bpm/model/**`, `/bpm/process/**`
- **功能**：流程设计、流程部署、任务审批
- **引擎**：Flowable 7.0.1

---

## 配置说明

### 核心配置文件

#### 1. application.yaml（主配置）

```yaml
spring:
  application:
    name: yudao-server
  profiles:
    active: dev  # 激活的环境配置

  # Jackson配置
  jackson:
    serialization:
      write-dates-as-timestamps: true

  # 缓存配置
  cache:
    type: REDIS
    redis:
      time-to-live: 24h

# 接口文档配置
springdoc:
  api-docs:
    enabled: true
    path: /v3/api-docs
  swagger-ui:
    enabled: true
    path: /swagger-ui

# MyBatis Plus配置
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: NONE  # 智能模式
      logic-delete-value: 1
      logic-not-delete-value: 0
```

#### 2. application-dev.yaml（开发环境）

```yaml
server:
  port: 38080  # 服务端口

spring:
  # 数据源配置
  datasource:
    dynamic:
      primary: master
      datasource:
        master:
          url: jdbc:mysql://host:port/db?useSSL=false&serverTimezone=Asia/Shanghai
          username: username
          password: password

  # Redis配置
  data:
    redis:
      host: host
      port: 46379
      password: password
      database: 0

# 芋道自定义配置
yudao:
  info:
    version: 1.0.0
    base-package: cn.iocoder.yudao
  # 多租户配置
  tenant:
    enable: true
    ignore-urls:
      - /admin-api/system/captcha/**
  # WebSocket配置
  websocket:
    enable: true
    path: /infra/ws
```

### 多环境配置差异

| 配置项 | local | dev | prod |
|--------|-------|-----|------|
| 数据库 | 本地数据库 | 开发数据库 | 生产数据库 |
| Redis | 本地Redis | 开发Redis | 生产Redis |
| 日志级别 | DEBUG | DEBUG | INFO |
| 验证码 | 关闭 | 开启 | 开启 |
| XSS过滤 | 关闭 | 开启 | 开启 |
| 访问日志 | 关闭 | 开启 | 开启 |
| 演示模式 | 关闭 | 关闭 | 关闭 |

---

## 运行方式

### 环境要求

| 依赖 | 版本要求 |
|------|----------|
| JDK | 21+ |
| Maven | 3.8+ |
| MySQL | 5.7+ / 8.0+ |
| Redis | 5.0+ |
| Node.js | 16+（前端） |

### 数据库初始化

1. 创建数据库
```sql
CREATE DATABASE `qthy_main` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行初始化脚本（位于`sql/mysql/`目录）
- `ruoyi-vue-pro.sql` - 核心表结构 + 初始数据
- `quartz.sql` - 定时任务表
- `member_vip.sql` - 会员等级数据

### 本地启动步骤

1. **克隆代码**
```bash
git clone https://gitee.com/qingtian-haoyou/hy-Ruiyi-Main.git
cd hy-Ruiyi-Main
```

2. **修改配置**
编辑 `yudao-server/src/main/resources/application-dev.yaml`
- 修改数据库连接信息
- 修改Redis连接信息

3. **编译打包**
```bash
mvn clean package -DskipTests
```

4. **启动服务**
```bash
cd yudao-server
mvn spring-boot:run
# 或
java -jar target/yudao-server.jar
```

5. **访问服务**
- 接口文档：http://localhost:38080/swagger-ui
- 登录接口：POST http://localhost:38080/admin-api/system/auth/login

### 启动命令说明

| 命令 | 说明 |
|------|------|
| `mvn clean install` | 完整编译安装 |
| `mvn spring-boot:run` | 直接运行 |
| `mvn test` | 运行单元测试 |
| `mvn package -DskipTests` | 打包跳过测试 |

---

## 核心接口

### 认证授权接口

| 方法 | URL | 参数 | 返回值 | 功能描述 |
|------|-----|------|--------|----------|
| POST | `/admin-api/system/auth/login` | username, password | token | 用户登录 |
| POST | `/admin-api/system/auth/logout` | - | boolean | 用户登出 |
| POST | `/admin-api/system/auth/refresh-token` | refreshToken | token | 刷新令牌 |

### 用户管理接口

| 方法 | URL | 参数 | 返回值 | 功能描述 |
|------|-----|------|--------|----------|
| POST | `/system/user/create` | UserSaveReqVO | Long | 新增用户 |
| PUT | `/system/user/update` | UserSaveReqVO | Boolean | 修改用户 |
| DELETE | `/system/user/delete` | id | Boolean | 删除用户 |
| GET | `/system/user/page` | pageNum, pageSize | PageResult | 分页查询用户 |
| GET | `/system/user/get` | id | UserRespVO | 获取用户详情 |
| PUT | `/system/user/update-password` | id, password | Boolean | 重置密码 |

### CMS内容接口

| 方法 | URL | 参数 | 返回值 | 功能描述 |
|------|-----|------|--------|----------|
| POST | `/admin-api/cms/content/create` | CmsContentSaveReqVO | Long | 创建内容 |
| PUT | `/admin-api/cms/content/update` | CmsContentSaveReqVO | Boolean | 更新内容 |
| DELETE | `/admin-api/cms/content/delete` | id | Boolean | 删除内容 |
| GET | `/admin-api/cms/content/page` | pageParam | PageResult | 分页查询内容 |
| GET | `/admin-api/cms/content/get` | id | CmsContentRespVO | 获取内容详情 |
| POST | `/admin-api/cms/content/publish` | id | Boolean | 发布内容 |

### 文件接口

| 方法 | URL | 参数 | 返回值 | 功能描述 |
|------|-----|------|--------|----------|
| POST | `/admin-api/infra/file/upload` | file | String | 文件上传 |
| GET | `/admin-api/infra/file/presigned-url` | id | String | 获取文件URL |
| DELETE | `/admin-api/infra/file/delete` | id | Boolean | 删除文件 |

---

## 注意事项

### 潜在问题

1. **循环依赖**：项目配置中`spring.main.allow-circular-references: true`，三层架构存在一定循环依赖，需注意避免业务层循环依赖

2. **数据库兼容性**：使用`@KeySequence`注解处理Oracle/PostgreSQL等数据库主键自增，MySQL可省略

3. **租户字段**：所有业务表需包含`tenant_id`字段，继承`TenantBaseDO`自动处理

4. **敏感信息**：配置文件中存在API密钥等敏感信息，生产环境需加密处理

### 特殊处理逻辑

1. **多租户实现**：
   - 通过`TenantContextHolder`存储当前租户ID
   - MyBatis拦截器自动添加`tenant_id`过滤条件
   - 注解`@TenantIgnore`可跳过租户过滤

2. **数据权限**：
   - 支持部门数据权限、自定义数据权限
   - 通过`@DataPermission`注解实现

3. **AOP日志**：
   - `@ApiAccessLog`记录API访问日志
   - `@OperateLog`记录业务操作日志

### 扩展建议

1. **模块开发**：参考现有模块结构，新建`yudao-module-xxx`，在父POM中添加模块引用

2. **数据库迁移**：使用Flyway或Liquibase管理数据库版本

3. **缓存优化**：热点数据使用Redis缓存，配置合适的过期时间

4. **接口限流**：使用`@RateLimiter`注解实现接口限流

### 部署注意点

1. **生产环境**：
   - 修改`application-prod.yaml`配置
   - 关闭Swagger文档
   - 开启XSS过滤
   - 配置HTTPS

2. **集群部署**：
   - Redis需配置为集群模式
   - 文件存储使用共享存储或对象存储
   - 定时任务配置为JDBC模式避免重复执行

3. **监控告警**：
   - 集成Spring Boot Admin监控
   - 配置SkyWalking链路追踪
   - 设置日志告警规则

---

## 数据结构

### 核心实体类说明

#### 1. AdminUserDO（系统用户）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 用户ID |
| username | String | 登录账号 |
| password | String | 加密密码（BCrypt） |
| nickname | String | 用户昵称 |
| deptId | Long | 部门ID |
| postIds | Set<Long> | 岗位ID列表 |
| email | String | 邮箱 |
| mobile | String | 手机号 |
| sex | Integer | 性别（0女 1男 2未知） |
| avatar | String | 头像URL |
| status | Integer | 状态（0正常 1停用） |
| tenantId | Long | 租户ID |
| createTime | LocalDateTime | 创建时间 |
| updateTime | LocalDateTime | 更新时间 |

#### 2. CmsContentDO（CMS内容）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 内容ID |
| siteId | Long | 站点ID |
| categoryId | Long | 栏目ID |
| title | String | 标题 |
| subTitle | String | 副标题 |
| contentType | String | 内容类型 |
| content | String | 内容正文 |
| status | Integer | 状态（0草稿 1已发布） |
| publishDate | LocalDateTime | 发布时间 |
| viewCount | Long | 浏览量 |
| favoriteCount | Long | 收藏数 |
| likeCount | Long | 点赞数 |
| tenantId | Long | 租户ID |

#### 3. MemberUserDO（会员用户）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 会员ID |
| nickname | String | 昵称 |
| avatar | String | 头像 |
| mobile | String | 手机号 |
| status | Integer | 状态 |
| point | Integer | 积分 |
| levelId | Long | 等级ID |
| registerIp | String | 注册IP |
| tenantId | Long | 租户ID |

### 数据库表关联关系

```
system_users (用户)
  ├── system_dept (部门) N:1
  ├── system_role (角色) N:M (system_user_role)
  └── system_post (岗位) N:M (system_user_post)

cms_content (内容)
  ├── cms_column (栏目) N:1
  └── cms_site (站点) N:1

member_user (会员)
  └── member_level (等级) N:1

pay_order (支付订单)
  ├── pay_app (应用) N:1
  └── member_user (会员) N:1
```

---

## 项目总结

### 设计合理性评价

**优点**：

1. **模块化设计**：采用Maven多模块架构，各业务模块解耦，便于维护和扩展
2. **分层清晰**：Controller -> Service -> DAO 三层架构，职责明确
3. **代码规范**：统一的VO/DO/Convert命名，使用Lombok简化代码
4. **功能丰富**：内置大量企业级功能，开箱即用
5. **技术先进**：基于Spring Boot 3.x，JDK 21，使用较新的技术栈
6. **多租户支持**：完善的SaaS多租户实现，支持数据隔离
7. **文档完善**：集成Swagger自动生成API文档

**不足**：

1. **循环依赖**：配置中允许循环依赖，三层架构设计存在一定耦合
2. **模块较重**：部分模块功能过于集中，拆分粒度可更细
3. **配置复杂**：多环境配置较为分散，配置文件较大
4. **学习成本**：框架封装较深，新人上手需要一定时间

### 可维护性评价

| 维度 | 评分 | 说明 |
|------|------|------|
| 代码可读性 | ⭐⭐⭐⭐ | 命名规范，结构清晰 |
| 可测试性 | ⭐⭐⭐⭐⭐ | 依赖注入完善，支持单元测试 |
| 可扩展性 | ⭐⭐⭐⭐ | 模块化设计，插件化扩展 |
| 文档完善度 | ⭐⭐⭐⭐ | 有README和接口文档 |

### 优化建议

1. **架构层面**：
   - 考虑引入DDD领域驱动设计，进一步解耦业务逻辑
   - 引入CQRS模式，分离读写操作

2. **性能优化**：
   - 引入缓存预热机制
   - 热点数据使用多级缓存（本地缓存+Redis）
   - 大数据量接口使用分页+游标查询

3. **安全增强**：
   - 敏感配置使用配置中心（Nacos/Apollo）
   - 引入数据脱敏处理
   - 加强接口限流和防刷机制

4. **运维改进**：
   - 引入健康检查端点
   - 完善监控告警体系
   - 支持灰度发布

5. **开发效率**：
   - 完善代码生成器，支持更多模板
   - 引入自动化测试流水线
   - 完善开发文档和示例

---

**文档版本**：v1.0
**最后更新**：2026-03-10
**作者**：青田好游科技开发团队
