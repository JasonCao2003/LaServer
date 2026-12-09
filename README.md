# LaServer Java API

LaServer 的游戏业务 API 正从 Python Flask 迁移到 Java。这个项目承载账号登录、好友、货币与库存、任务、聊天和房间分配等 HTTP API。实时联机继续由独立的 Node.js 房间服务处理。

目前项目包含 MySQL 表结构、POJO、Mapper 和 Service 接口，业务实现和 Controller 仍在迁移中。应用启动后可以验证 Spring Boot 骨架，游戏客户端暂时仍需使用原 Python API。

## 技术栈

- Java 21、Maven
- Spring Boot 3.5.8、Spring Web
- MyBatis-Plus 3.5.14、MySQL 8.0.17 或更高版本、MySQL Connector/J

## 本地启动

1. 在 MySQL 中创建空数据库 `laserver`，并为应用账号授权。首次启动前，在 Windows 命令提示符中执行建表脚本，将 `laserver` 用户名替换为本地账号。

   ```cmd
   mysql --user=laserver --password --database=laserver < src\main\resources\db\mysql\schema.sql
   ```

2. 在仓库根目录打开 PowerShell，填写数据库连接配置后启动。

   ```powershell
   $env:DB_URL = 'jdbc:mysql://localhost:3306/laserver'
   $env:DB_USER = 'laserver'
   $env:DB_PASSWORD = '替换为本地数据库密码'
   mvn spring-boot:run
   ```

   HTTP 默认监听端口为 `8080`。如果本机房间服务的管理接口已使用该端口，可在启动前设置 `$env:SERVER_PORT = '8081'`。

需要迁移旧数据时，使用 [SQLite 导出工具](tools/export_sqlite_to_mysql.py) 从一致性备份生成导入 SQL，再导入已经建表的空库。主库与 legacy 库分别导入不同的 MySQL schema，导出文件存放在仓库外。

```cmd
python tools\export_sqlite_to_mysql.py "C:\migration\instance-users.db" "C:\migration\instance-data.sql"
mysql --user=laserver --password --database=laserver < "C:\migration\instance-data.sql"
```
