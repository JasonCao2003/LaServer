# LaServer

《光·遇》（Sky: Children of the Light）前身 **Sky: Light Awaits** 的私服服务端。

## 简介

LaServer 负责处理游戏客户端的账号认证、好友关系、货币与装扮库存、任务成就、邮件公告、神龛留言及房间分配等 HTTPS 业务接口（共 190 个接口方法，接口清单与实机验证记录见 [API_ENDPOINTS.md](docs/API_ENDPOINTS.md)）。实时联机同步由配套的 Java 房间服务 [LaRoom](https://github.com/JasonCao2003/LaRoom) 承接。

### 版本与地图适配情况

- **适配版本**：当前主要适配 **Sky: Light Awaits `0.1.8`** 与 **`0.3.11`** 两个移植版本。这两个早期版本原本仅有 iOS（苹果）版，现通过将地图迁移至 **`0.13.4`**（如 `0.13.4.170388`）底包，使其能够在 Android 端运行并接入本私服。
- **地图与资源完善**：已结合网络搜集的资源与拆包数据进行整理、迁移和补全，覆盖对应版本的地图流程、关卡配置及静态响应库（包括 `kaiquantu.json`、`map.json`、`checkpoint_defs.json`、`emitters.json`、`outfit_version_map.json`、`icon_version_map.json` 及 `data/static_responses/` 等），并持续完善中。

## 环境介绍

| 组件 | 说明 |
| --- | --- |
| 后端服务 | Java 21、Maven 3.9+、Spring Boot 3.5.8、MyBatis-Plus 3.5.14 |
| 数据库 | MySQL 8.0+（建表脚本见 [schema.sql](src/main/resources/schema.sql)） |
| HTTPS 入口 | Nginx 1.25（监听 `443` / `8443` SSL，反向代理至本机 `8080`） |
| 实时联机服务 | [LaRoom](https://github.com/JasonCao2003/LaRoom)（UDP `25565`，处理 SkyENet 实时同步） |
| 脚本依赖 | Bash、`docker`、`jq`（用于启动与交互式管理脚本） |

## 使用指南

### 1. 数据与目录准备

运行时配置文件与静态响应位于仓库内的 `data/` 目录（已被 `.gitignore` 忽略，需自行准备）：

- `data/config/`：服务端与游戏配置，包括房间下发地址 `room_config.json`、启动标题 `motd_config.json`、系统邮件 `mailbox.json`、解锁与地图配置等。
- `data/static_responses/`：静态接口响应 JSON。
- `data/ssl/`：Nginx 配置 `nginx.conf` 与 SSL 证书（`server.crt`、`server.key`）。

> 提示：修改 `data/config/room_config.json` 中的 `ip_host` 和 `realtime_port`（默认 `25565`），使其指向客户端网络可达的 `LaRoom` UDP 地址。

### 2. 本机环境配置与启动

1. **初始化数据库**：在 MySQL 8.0+ 中创建数据库 `laserver`，并导入表结构：

   ```bash
   mysql -u laserver -p laserver < src/main/resources/schema.sql
   ```

2. **编译打包**：

   ```bash
   mvn -B -ntp package -DskipTests
   ```

   构建产物默认输出至 `target/laserver-api-0.1.0-SNAPSHOT.jar`。

3. **直接启动**：

   ```bash
   export DB_URL="jdbc:mysql://127.0.0.1:3306/laserver?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   export DB_USER="laserver"
   export DB_PASSWORD="laserver"
   export LASERVER_CONFIG_DIR="$PWD/data/config"
   export LASERVER_AUTO_AUTH_ENABLED=true

   java -jar target/laserver-api-0.1.0-SNAPSHOT.jar
   ```

   服务默认监听 HTTP `8080` 端口。若使用统一工作区本地启动脚本（自动复用 `laserver-mysql` 与 `laserver-nginx` 容器，并在本机拉起 `LaServer` 与 `LaRoom`）：

   ```bash
   ../scripts/start-local.sh start    # 启动（支持 start | stop | restart | status | logs）
   ```

### 3. Docker 环境配置与启动

使用工作区统一的 Docker 启动脚本，可一键拉起 `laserver-mysql`、`laserver-app`（`8080`）、`laserver-nginx`（`443`/`8443`）与 `laroom`（`25565/udp`）四个容器，并自动等待 MySQL 就绪与 `LaRoom` 健康检查通过：

```bash
../scripts/start-docker.sh start          # 启动全部容器
../scripts/start-docker.sh status         # 查看容器状态
../scripts/start-docker.sh logs laserver-app  # 查看指定容器日志（默认 laroom）
../scripts/start-docker.sh restart        # 重启全部容器
../scripts/start-docker.sh stop           # 停止全部容器
```

启动脚本会自动将 `data/config`、`data/static_responses` 和 `data/ssl` 挂载至对应容器；若之前运行过 `start-local.sh`，启动时会自动停止本机进程以避免端口冲突。

### 4. 管理脚本使用

项目提供纯 Bash 交互式运维脚本 [scripts/laserver-admin.sh](scripts/laserver-admin.sh)（依赖 `docker` 与 `jq`，直接操作 `laserver-mysql` 与 `laserver-nginx` 容器）：

```bash
./scripts/laserver-admin.sh
```

主要功能：

1. **账户管理**（支持按序号或用户 ID 前缀选择账户）：
   - **封禁 / 解封账号**：支持永久封禁或指定封禁天数，同步更新 `user` 与 `infraction` 表；解封时自动重置封禁状态。
   - **修改账户货币**：支持修改白蜡烛（`candles`）、爱心（`heart`）、红蜡烛/升华蜡烛（`prestige`）、季节蜡烛（`season_candle`）、季节爱心（`season_heart`）、季票代币（`season_pass_token`）及各类烛火。
   - **全物品解锁**：读取 `data/config/full_unlocks_template.json` 批量幂等写入 `unlock_item`。
   - **游戏流程解锁**：读取 `data/config/kaiquantu.json` 批量写入 `status_unlock` 并清理删除标记。
2. **请求管理**：
   - 实时解析 `laserver-nginx` 访问日志，每 2 秒清屏刷新展示最近 10 条请求记录（时间、来源 IP、方法、状态码、字节数、路径），按 `Ctrl+C` 返回主菜单。

常用非交互参数与环境变量：

```bash
./scripts/laserver-admin.sh --check          # 检查容器、用户数与日志可达性
./scripts/laserver-admin.sh --requests-once  # 单次输出最近 10 条请求记录
```

可通过 `LASERVER_MYSQL_CONTAINER`、`LASERVER_NGINX_CONTAINER`、`LASERVER_MYSQL_DB`、`LASERVER_CONFIG_DIR` 覆盖默认容器与配置路径。

## 鸣谢

- 感谢 **土豆好吃** 提供的 Python 版本（`LaServer_PY`），为本项目的接口协议、数据结构与游戏逻辑迁移提供了基础参考。
- 感谢 **Canvas** 工具，为客户端适配与地图迁移工作提供了重要支持。
- 实时联机房间服务仓库：[LaRoom](https://github.com/JasonCao2003/LaRoom)
