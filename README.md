# LaServer

LaServer 是为光遇前身 **Sky: Light Awaits** 搭建的私服服务端。它让你在自己的电脑或服务器上开服，用适配的安卓客户端体验早期地图，并邀请朋友一起玩。

## 这个项目能做什么？

- **保存游戏进度**。登录后获得的蜡烛、爱心、装扮，以及完成的任务和成就，都由 LaServer 管理。
- **处理游戏里的社交功能**。好友关系、邮件公告、神龛留言和联机房间分配都由 LaServer 处理。
- **让玩家在同一房间相遇**。LaServer 负责分配房间，配套的 LaRoom 负责同步房间里的玩家动作。自行开服时，两项服务都要启动才能完整体验联机。[LaRoom 项目](https://github.com/JasonCao2003/LaRoom)
- **把存档保存在本机**。内置 H2 数据库会在首次启动时自动初始化，存档保存在 `data/db/`，无需另装数据库。

## 我需要什么版本的游戏？

目前主要适配 **`0.1.8` 和 `0.3.11` 的安卓移植版**。这两个早期版本原本只有苹果版。移植版通过 Canvas 把早期地图移到光遇 `0.13.4` 的安卓底包上。开服前请先准备其中一个已适配的客户端。[Canvas 项目](https://github.com/thatskymod/Sky-CotL-Scripts)

## 第一次开服

如果你只是加入朋友的服务器，准备好上面的客户端，再向朋友要服务器地址即可。下面的步骤适合想自己开服的人。

1. **准备开服电脑**。整合包适用于 Linux x64。先安装 Java 21 运行环境，可在系统软件包管理器中查找 `openjdk-21-jre-headless` 或 `java-21-openjdk-headless`。
2. **下载整合包**。如果发布页已提供 `LaServer-AllInOne-linux-x64.tar.gz`，下载后解压，进入 `laserver-all-in-one` 文件夹。整合包已经装好 LaServer、LaRoom 和运行配置。如果发布页还没有整合包，可按下文从源码构建。[发布页](https://github.com/JasonCao2003/LaServer/releases)
3. **启动服务器**。在解压后的文件夹里打开终端，运行 `./start.sh start`。脚本会启动两个服务，并打印客户端连接地址。
4. **用手机连接**。第一次可以让手机和开服电脑连到同一个 Wi-Fi，在适配客户端中使用上一步打印的地址。账号登录后，进同一张地图试试能否看到朋友。

## 登录和联机分别走哪个端口？

| 用途 | 默认端口 |
| --- | --- |
| 登录、读取存档等游戏请求 | `8443/TCP`（HTTPS） |
| 房间内的实时联机 | `25565/UDP` |

如果你能登录却看不到同房间的朋友，可以先用 `./start.sh status` 检查 LaRoom 是否启动，再检查防火墙是否放行联机端口。如果脚本选错了网卡，可用 `PUBLIC_HOST=你的服务器IP ./start.sh start` 手动指定手机能够访问的 IPv4 地址。[房间配置示例](data/config/room_config.example.json)

## 日常管理

启动 LaServer 后，在开服电脑上打开 `https://localhost:8443/admin`，或在同一局域网用浏览器打开 `https://开服电脑的局域网IP:8443/admin`。面板直接使用运行中的数据库，保存后立即生效。

- **账户管理**支持按账号 ID 或设备名查询、限时或永久封禁、解封、修改十种货币，以及按配置模板解锁全物品和游戏流程。
- **请求监控**每两秒展示最近十条请求的时间、来源 IP、方法、路径、状态码和响应字节数。记录保存在内存中，服务重启后清空。

面板免密码，能直连该地址的局域网用户均可管理账号。请在可信局域网内使用，避免将管理路径通过反向代理、隧道或端口转发对外开放。

在整合包的目录里，用 `./start.sh status` 查看运行状态，`./start.sh logs` 查看日志，`./stop.sh` 停止两个服务（源码目录运行 `bash scripts/stop.sh`）。备份存档时，先停服，再复制 `data/db/`。

源码仓库还提供账户管理脚本，可以查看账号、封禁或解封、修改货币以及解锁物品。先打包并启动过一次服务，停服后在仓库中运行脚本。解锁功能需要安装 `jq`。如果部署了 Nginx 容器，脚本也能查看最近的访问记录。[账户管理脚本](scripts/laserver-admin.sh)

## 从源码构建

安装 JDK 21 和 Maven 3.9 或更高版本，在仓库根目录运行 `mvn -B -ntp clean package`。它会运行测试，并生成 `build/laserver-api-0.1.0-SNAPSHOT.jar`。

在 Linux 上可以用 `./scripts/start.sh start` 启动。脚本会加载 `data/config/` 内的游戏配置。如果还没有准备 LaRoom，只会启动 LaServer，联机所需的房间服务请按 LaRoom 的说明单独构建。[LaRoom 构建说明](https://github.com/JasonCao2003/LaRoom)

如果想了解客户端会调用哪些接口，以及哪些功能做过实机测试，可以查阅接口清单。[接口清单与实机测试记录](docs/API_ENDPOINTS.md)

## 鸣谢

- 感谢 **土豆好吃** 提供的 Python 服务，为本项目迁移接口协议、数据结构和游戏逻辑提供参考。
- 感谢 **Canvas** 提供客户端适配和地图移植工具。[Canvas 项目](https://github.com/thatskymod/Sky-CotL-Scripts)
