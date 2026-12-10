
## 简介

**LaServer** 是光遇前身 **Sky: Light Awaits** 的私服服务端。负责处理游戏客户端的账号认证、好友关系、货币与装扮库存、任务成就、邮件公告、神龛留言及房间分配等 HTTPS 业务接口。实时联机同步由配套的 Java 房间服务 [LaRoom](https://github.com/JasonCao2003/LaRoom) 承接。

### 适配版本

当前主要适配 **Sky: Light Awaits `0.1.8`** 与 **`0.3.11`** 两个移植版本。这两个早期版本原本仅有苹果版，现通过[Canvas](https://github.com/thatskymod/Sky-CotL-Scripts)将地图移植至 **`0.13.4`** 底包，使其能够在 Android 端运行并接入本私服。

## 环境介绍

| 组件     | 说明                                               |
| ------ | ------------------------------------------------ |
| 后端服务   | Java 21、Maven 3.9+、Spring Boot 3.5.8             |
| 数据库    | 默认内置 H2 文件数据库（免 MySQL，开箱即用）；支持 `--spring.profiles.active=mysql` 切换 MySQL 8.0+ |
| 实时联机服务 | [LaRoom](https://github.com/JasonCao2003/LaRoom) |

## 使用指南

### 方式一：预编译整合包（推荐，免编译、免 MySQL）

1. **安装 Java 21 运行环境**：
   - Ubuntu / Debian：`sudo apt update && sudo apt install -y openjdk-21-jre-headless`
   - Fedora：`sudo dnf install -y java-21-openjdk-headless`

2. **下载并启动**：
   从 [GitHub Releases](https://github.com/JasonCao2003/LaServer/releases) 下载 `LaServer-AllInOne-linux-x64.tar.gz`（已整合 `LaServer`、`LaRoom` 与 `data/`），解压后一键启动：

   ```bash
   tar -xzf LaServer-AllInOne-linux-x64.tar.gz
   cd laserver-all-in-one
   ./start.sh start
   ```

   - 默认使用 **免 MySQL 模式**（内置 H2 数据库保存在 `data/db/`，首次启动自动建表）。
   - 脚本会自动检测本机 IP 写入 `data/config/room_config.json`，并同时启动 `LaServer`（HTTPS `8443`）与 `LaRoom`（UDP `25565`）。若本机存在多网卡或代理，可手动指定 IP：`PUBLIC_HOST=<你的IP> ./start.sh start`。
   - 常用管理命令：`./start.sh {start|stop|restart|status|logs}`。

> 若系统需要放行防火墙端口，请按需放行 `8443/tcp` 以及 `25565/udp`。

### 方式二：从源码编译部署

#### 1. 创建运行环境

##### Ubuntu / Debian

```bash
sudo apt update
sudo apt install -y openjdk-21-jdk maven
```

##### Fedora

```bash
sudo dnf install -y java-21-openjdk-devel maven
```

#### 2. 编译打包

在 `LaServer` 仓库根目录执行：

```bash
mvn -B -ntp clean package -DskipTests
```

打包产物输出至 `build/laserver-api-0.1.0-SNAPSHOT.jar`。

#### 3. 启动服务（免 MySQL 模式）

```bash
export LASERVER_CONFIG_DIR="$PWD/data/config"
export LASERVER_AUTO_AUTH_ENABLED=true

java -jar build/laserver-api-0.1.0-SNAPSHOT.jar
```

如需后台运行：

```bash
nohup java -jar build/laserver-api-0.1.0-SNAPSHOT.jar > laserver.log 2>&1 &
```

> 如需使用外部 MySQL 8.0+，先导入 `src/main/resources/schema.sql`，再附加 `--spring.profiles.active=mysql` 并设置 `DB_URL`、`DB_USER`、`DB_PASSWORD` 启动。

服务默认直接监听 HTTPS `8443` 端口。随后请参考 [LaRoom](https://github.com/JasonCao2003/LaRoom) 仓库启动实时房间服务（或直接使用 `./scripts/start.sh start`）。

### 5. 管理脚本

仓库提供交互式管理脚本 [scripts/laserver-admin.sh](scripts/laserver-admin.sh)，支持：

- **账户管理**：查看账户列表、修改账户货币、全物品解锁等功能
- **请求管理**：实时动态展示最近 10 条请求记录。

## 鸣谢

- 感谢 **土豆好吃** 提供的 Python 服务，为本项目的接口协议、数据结构与游戏逻辑迁移提供了基础参考。
- 感谢 [Canvas](https://github.com/thatskymod/Sky-CotL-Scripts) 工具，为客户端适配与地图迁移工作提供了重要支持。
