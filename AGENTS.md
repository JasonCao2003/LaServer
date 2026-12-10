# LaServer 开发指南

LaServer 是 Sky: Light Awaits 旧版移植客户端的 Spring Boot HTTPS API，主要适配 `0.1.8` 和 `0.3.11`。本仓库负责账号、游戏数据和房间分配，实时联机同步由独立的 LaRoom 服务负责。

## 构建与测试

在仓库根目录使用 JDK 21 和 Maven 3.9+。

| 命令 | 用途 |
| --- | --- |
| `mvn -B -ntp test` | 运行全部测试 |
| `mvn -B -ntp -Dtest=H2SchemaCompatibilityTest test` | 验证 H2 建表脚本可重复执行 |
| `mvn -B -ntp clean package` | 运行测试并生成 `build/laserver-api-0.1.0-SNAPSHOT.jar` |

测试位于 `src/test/java/com/laserver/api/`。控制器测试可参考现有的 JUnit 5、Mockito 和独立 MockMvc 用例。需要匹配实际 JSON 字段时，为独立 MockMvc 的 Jackson 转换器配置 `SNAKE_CASE`。

## 代码与接口

- 入口是 `src/main/java/com/laserver/api/LaServerApplication.java`。HTTP 路由在 `controller/`，请求和响应模型在 `dto/`，业务逻辑在 `service/impl/`。数据库映射使用 `mapper/` 和 `pojo/`，对象转换可参考 `converter/` 下的 MapStruct 配置。
- 修改接口时，核对 [API 清单与实机测试记录](docs/API_ENDPOINTS.md)，保留客户端依赖的路由、JSON 字段名和响应结构。涉及版本分支时，先检查 `util/LegacyClientCompat.java` 和相关控制器、服务。

## 本地运行与部署

- 从仓库根目录执行 `java -jar build/laserver-api-0.1.0-SNAPSHOT.jar`。默认 HTTPS 端口为 `8443`，证书路径依赖当前目录。需要加载仓库内的游戏配置时，将 `LASERVER_CONFIG_DIR` 指向 `data/config/`。
- 使用 `data/db/` 下的 H2 文件数据库，由 `src/main/resources/schema-h2.sql` 初始化。变更数据库结构后运行 `H2SchemaCompatibilityTest`。
- `scripts/start.sh` 管理 Linux 下的 LaServer 和 LaRoom，并在启动时更新受 Git 跟踪的 `data/config/room_config.json`。检查差异时留意该文件的本机配置。整合包由 [发布工作流](.github/workflows/release.yml) 构建，启动与管理说明见 [README](README.md)。
