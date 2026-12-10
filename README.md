# LaServer

《光·遇》（Sky: Children of the Light）前身 **Sky: Light Awaits** 的私服服务端。

## 简介

LaServer 负责处理游戏客户端的账号认证、好友关系、货币与装扮库存、任务成就、邮件公告、神龛留言及房间分配等 HTTPS 业务接口（共 190 个接口方法，接口清单与实机验证记录见 [API_ENDPOINTS.md](docs/API_ENDPOINTS.md)）。实时联机同步由配套的 Java 房间服务 [LaRoom](https://github.com/JasonCao2003/LaRoom) 承接。

### 版本与地图适配情况

- **适配版本**：当前主要适配 **Sky: Light Awaits `0.1.8`** 与 **`0.3.11`** 两个移植版本。这两个早期版本原本仅有 iOS（苹果）版，现通过将地图迁移至 **`0.13.4`** 底包，使其能够在 Android 端运行并接入本私服。

## 环境介绍

| 组件 | 说明 |
| --- | --- |
| 后端服务 | Java 21、Maven 3.9+、Spring Boot 3.5.8、MyBatis-Plus 3.5.14 |
| 数据库 | MySQL 8.0+（建表脚本见 [schema.sql](src/main/resources/schema.sql)） |
| 实时联机服务 | [LaRoom](https://github.com/JasonCao2003/LaRoom)（UDP `25565`，处理 SkyENet 实时同步） |

## 使用指南（Linux 本机部署）

### 1. 创建运行环境（Ubuntu / Fedora）

#### Ubuntu / Debian

```bash
sudo apt update
sudo apt install -y openjdk-21-jdk maven mysql-server jq
sudo systemctl enable --now mysql
```

#### Fedora

```bash
sudo dnf install -y java-21-openjdk-devel maven community-mysql-server jq
sudo systemctl enable --now mysqld
```

> 若系统需要放行防火墙端口，请按需放行 `8443/tcp`（`LaServer` HTTPS）以及 `25565/udp`（`LaRoom` 实时联机）。

### 2. 初始化数据库与配置

**创建数据库与导入表结构**：

   ```bash
   sudo mysql -e "CREATE DATABASE IF NOT EXISTS laserver DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; CREATE USER IF NOT EXISTS 'laserver'@'localhost' IDENTIFIED BY 'laserver'; GRANT ALL PRIVILEGES ON laserver.* TO 'laserver'@'localhost'; FLUSH PRIVILEGES;"
   mysql -u laserver -p'laserver' laserver < src/main/resources/schema.sql
   ```

   部署前请按实际服务器地址修改 `data/config/room_config.json` 中的 `ip_host` 和 `realtime_port`（默认 `25565`），使其指向客户端网络可达的 `LaRoom` UDP 地址。

### 3. 编译打包

在 `LaServer` 仓库根目录执行：

```bash
mvn -B -ntp clean package -DskipTests
```

打包产物输出至 `build/laserver-api-0.1.0-SNAPSHOT.jar`。

### 4. 启动服务

```bash
export DB_URL="jdbc:mysql://127.0.0.1:3306/laserver?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USER="laserver"
export DB_PASSWORD="laserver"
export LASERVER_CONFIG_DIR="$PWD/data/config"
export LASERVER_AUTO_AUTH_ENABLED=true

java -jar build/laserver-api-0.1.0-SNAPSHOT.jar
```

如需后台运行：

```bash
nohup java -jar build/laserver-api-0.1.0-SNAPSHOT.jar > laserver.log 2>&1 &
```

服务默认直接监听 HTTPS `8443` 端口（可通过 `SERVER_PORT` 或 `LASERVER_SSL_CERT` / `LASERVER_SSL_KEY` 环境变量覆盖）。随后请参考 [LaRoom](https://github.com/JasonCao2003/LaRoom) 仓库启动实时房间服务。

### 5. 管理脚本

仓库提供交互式管理脚本 [scripts/laserver-admin.sh](scripts/laserver-admin.sh)（依赖 `jq`），支持：

- **账户管理**：查看账户列表、封禁/解封账号、修改账户货币（白蜡烛、爱心、红蜡烛/升华蜡烛、季节蜡烛、季节爱心、季票代币及各类烛火）、全物品解锁（`full_unlocks_template.json`）、游戏流程解锁（`kaiquantu.json`）。
- **请求管理**：实时动态展示最近 10 条请求记录。

> 注：该脚本当前默认通过 `docker exec` 访问 MySQL 与 Nginx；纯本机部署使用时，需将脚本内的 `run_sql` 与日志读取命令改为本机 `mysql` 客户端及本地 Nginx 日志路径。

## 鸣谢

- 感谢 **土豆好吃** 提供的 Python 版本（`LaServer_PY`），为本项目的接口协议、数据结构与游戏逻辑迁移提供了基础参考。
- 感谢 **Canvas** 工具，为客户端适配与地图迁移工作提供了重要支持。
- 实时联机房间服务仓库：[LaRoom](https://github.com/JasonCao2003/LaRoom)
