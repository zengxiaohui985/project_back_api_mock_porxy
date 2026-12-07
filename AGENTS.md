# Mock 代理工具 - 项目上下文

## 项目定位

API Mock 代理工具，用于上海"一网通办"政务系统开发/测试环境。核心能力：拦截前端发往外部的 API 请求，命中配置则返回 Mock 响应，未命中则透明转发到真实网关。支持 JSON 文本和文件流两种 Mock 响应类型。

## 工程组成

- **后端**：`project_back_api_mock_porxy`（当前工程，Java Spring Boot 多模块，端口 9683）
- **前端**：`../project_front_mock_porxy`（Vue3 + TS + Vite + Ant Design Vue，开发端口 3000）
- **外部依赖**：`project_back_sh_tos`（TOS 文件存储服务，通过 `tos.url` 配置）

## 后端模块结构

| 模块 | 职责 |
|---|---|
| `mock-porxy-boot` | 启动模块。Controller 层 + 配置（Application 入口，端口 9683） |
| `mock-porxy-core` | 核心业务。Service / Handler / Mapper |
| `mock-porxy-api` | DTO 定义（SaveDTO / QueryDTO / VO） |
| `mock-porxy-model` | 实体类（MyBatis-Plus `@TableName`） |
| `mock-porxy-common` | 公共配置（全局异常 GlobalExceptionHandler、MyBatisPlusConfig、工具类） |
| `report-aggregate` | JaCoCo 覆盖率聚合 |

技术栈：Spring Boot + MyBatis-Plus 3.5.3 + RestTemplate + Knife4j 4.1(Swagger2) + MySQL + FastJSON + Redisson。Java 8。

## 后端核心业务逻辑

### 代理转发主流程

统一入口 `MockProxyController`（`/api/mock-proxy/**`） -> `MockProxyService.handle()`：

1. `MockRouteResolver` 按 URI 前缀判定路由类型
2. 分发到对应 Handler
3. Handler 查配置表：`mockEnabled=1` 返回 Mock 响应，否则 `ProxyForwardService` 转发真实网关

路由判定（`MockRouteResolver`）：
- `/api/mock-proxy/clientgateway` -> WANDA（万达中台）
- `/api/mock-proxy/direct` -> DIRECT（直连接口）
- `/api/mock-proxy/zzk` -> ZZK（证照库）

### 三类 Mock 处理器（mock-porxy-core/.../service/handler/）

**DirectMockHandler** - 直连接口
- 按 `HTTP方法 + 匹配路径` 查 `mock_direct_api` 表（`findByMethodAndPath`）
- mockEnabled=1 -> 返回 Mock 响应（JSON 或文件）；否则转发 `targetUrl + matchPath`

**WandaMockHandler** - 万达中台
- 通过请求头 `apiname` 识别接口，查 `mock_wanda_api` 表（`findByApiName`）
- mockEnabled=1 -> 返回 Mock 响应；否则转发到配置 `targetUrl`，未配置则用全局 `mock.wanda.gateway-url`

**ZzkMockHandler** - 证照库（逻辑最复杂）
- 按 URI 后缀区分多个接口，参数支持从 query param 或 JSON body 提取：
  - `login.do` -> 固定转发真实网关
  - `queryCertBaseData.do` / `secQueryCertBaseData.do` -> 按 `catMainCode` 匹配，返回 `baseDataJson`
  - `getCertThumbnail.do` -> 按 `certUuid` 返回缩略图文件
  - `getCertOriginalData.do` -> 按 `certUuid` 返回原件数据 `baseDataJson`
  - `deriveCert.do` -> 按 `certUuid` 返回派生信息（deriveUuid/certUuid/catMainCode）
  - `getDeriveCertFile.do` -> 按 `deriveUuid` 返回派生 PDF 文件
- 未命中 -> 转发 `mock.zzk.gateway-url`

### 关键组件

| 组件 | 路径 | 作用 |
|---|---|---|
| `MockProxyService` | core/service | 代理编排：路由 -> 分发 Handler |
| `MockRouteResolver` | core/service | URI 前缀路由判定 |
| `ProxyForwardService` | core/service | 通用 HTTP 转发（RestTemplate），支持 multipart、header 透传、querystring 拼接 |
| `MockResponseBuilder` | core/service | 构造 JSON / text / file / bytes 响应 |
| `IFileStorageService` / `TosFileStorageServiceImpl` | core/service | 对接 TOS 文件服务，上传/下载/删除/exists |
| 三类 AdminService | core/service | Mock 配置 CRUD + 文件上传 |

### 数据模型（3 张表，建表脚本 `mock-porxy-boot/src/main/resources/db/init.sql`）

- **`mock_wanda_api`**：万达接口配置（`api_name` 唯一，对应请求头 apiname）
- **`mock_direct_api`**：直连接口配置（`method + match_path` 联合唯一）
- **`mock_zzk_cert_template`**：证照模板（`cat_main_code`/`cert_uuid`/`derive_uuid` 三重唯一），含基础数据JSON、照面信息JSON、缩略图文件、派生PDF文件

通用字段约定：
- `status`：软删除（0=删除，1=有效）
- `mock_enabled`：Mock 开关（0=关，1=开）
- `response_type`：JSON 或 FILE
- `create_time` / `update_time`：自动维护

### 管理 API（`/admin/mock/*`）

三类配置各有完整 CRUD：
- `POST /admin/mock/{wanda-api|direct-api|zzk-cert}` - 新增
- `PUT /admin/mock/{type}/{id}` - 修改
- `DELETE /admin/mock/{type}/{id}` - 删除（软删除）
- `GET /admin/mock/{type}/list` - 分页查询
- `GET /admin/mock/{type}/{id}` - 详情
- `PUT /admin/mock/{type}/{id}/mock-status?mockEnabled=` - 切换 Mock 开关
- `POST /admin/mock/{type}/upload/file` - 上传 Mock 文件（zzk 区分 `/upload/image` 和 `/upload/pdf`）

统一响应结构：`com.tongbaninfo.commons.model.context.Response`（code/message/data）。

## 前端工程（../project_front_mock_porxy）

Vue3 + TypeScript + Vite + Ant Design Vue 4 + TailwindCSS + Pinia。

### 模块化架构（src/modules/）

| 模块 | 路由 | 说明 |
|---|---|---|
| `mock-wanda` | `/mock-wanda` | 万达中台配置管理（List + FormDrawer） |
| `mock-direct` | `/mock-direct` | 直连接口配置管理 |
| `mock-zzk` | `/mock-zzk` | 证照库模板管理 |
| `case-compare` | `/case-compare` | 办件对比（纯前端工具，无后端接口） |

每个 mock 模块结构一致：`services/api.ts` + `views/List.vue` + `components/FormDrawer.vue` + `routes.ts`。

### 关键技术点

- **动态 baseURL**（`utils/request.ts`）：从 URL 路径提取 context，拼接 `-api` 后缀
- **响应拦截**：统一处理 Response 包装结构（code=0 或 0000 为成功）
- **开发代理**：vite.config.ts 中 `/admin` 和 `/api` 转发到 `localhost:8088`（注意：后端实际端口 9683，本地联调需调整）
- **Token**：sessionStorage 取，Bearer 认证
- **base 路径**：`/mock-porxy/`

### case-compare 模块

纯前端工具，对比"出生一件事"联办办件数据。`utils/fieldMappings.ts` 内置 10+ 政务事项字段映射（出生医学证明、生育保险、户口登记、社保卡、居民医保、门急诊记录册、少儿住院互助基金、科学育儿登记等），按事项编码组织字段中英文对照。

## 构建/运行命令

### 后端
```bash
# 编译打包（根目录）
mvn clean install

# 运行（mock-porxy-boot 模块）
mvn spring-boot:run -pl mock-porxy-boot

# 运行测试
mvn test

# 生成覆盖率报告
mvn verify
```

### 前端
```bash
cd ../project_front_mock_porxy
npm install
npm run dev      # 开发，端口 3000
npm run build    # 打包到 dist/
```

## 配置说明

### 后端配置（application.properties）
- 数据库：MySQL `mock_proxy` 库，连接信息走环境变量 `ENV_MYSQL_LY_*`
- 万达网关：`mock.wanda.gateway-url`（生产 ywopen.sh.gov.cn，dev 10.81.69.207）
- 证照库网关：`mock.zzk.gateway-url`（生产 zwdtcert.sh.gov.cn，dev 10.81.16.12:8022）
- TOS 文件服务：`tos.url`（环境变量 `ENV_TOS_URL`）
- 代理超时：连接 5s，读取 10s
- 文件大小限制：单文件 50MB，请求 60MB，Mock 文件 10MB
- profile：默认 dev

### 环境变量
- `ENV_MYSQL_LY_IP` / `ENV_MYSQL_LY_PORT` / `ENV_MYSQL_LY_USER` / `ENV_MYSQL_LY_PSWD`
- `ENV_TOS_URL`

## 编码约定

- 包名：`com.tongbaninfo.mockporxy.{模块}`
- 实体用 Lombok `@Data` + MyBatis-Plus `@TableName`/`@TableId`
- Mapper 继承 `BaseMapper`，自定义查询用 `@Select` 注解（无 XML）
- Controller 用 Swagger `@Api`/`@ApiOperation` 注解
- 统一返回 `Response<T>` 包装
- 软删除模式（status=0），不做物理删除
- 作者标识：`@author zengxiaohui`
