# LaServer Java API

Spring Boot、MyBatis-Plus 和 MySQL 的 API 服务骨架。Maven 构建使用 Java 21 或更高版本。

## 迁移 SQLite 数据库

准备 MySQL 8.0.17 或更高版本，以及一份一致的 SQLite 备份。复制开启 WAL 的运行中数据库时，使用 SQLite 的备份工具取得完整快照。主库和 legacy 库分别迁到不同的 MySQL schema。

1. 在新建的空 schema 执行建表 SQL。以下两条 mysql 命令在 Windows 命令提示符中执行，按部署情况替换账号和库名。

   ```cmd
   mysql --user=laserver --password --database=laserver < src\main\resources\db\mysql\schema.sql
   ```

2. 用 Python 3.10 或更高版本从 SQLite 备份导出数据。导出使用标准库，输出路径须位于仓库外的现有目录。主库的原路径为 `services/api-service/var/data/instance/users.db`，legacy 的原路径为 `services/api-service/var/data/legacy/users.db`。

   ```cmd
   python tools\export_sqlite_to_mysql.py "C:\migration\instance-users.db" "C:\migration\instance-data.sql"
   mysql --user=laserver --password --database=laserver < "C:\migration\instance-data.sql"
   ```

3. 对照导出的总数和各表行数，再通过 `DB_URL`、`DB_USER`、`DB_PASSWORD` 指向目标库。Legacy 库可用相同命令对独立目标执行，前提是导出器接受其表与列。

导出器按外键依赖顺序输出数据，保留主键，在一个事务中执行 INSERT。导入时保留外键和唯一约束，并使用 mysql 批处理默认的遇错退出行为。遇到未知表、未知列、缺失必需列或不兼容的值，导出会指出位置。校验和导出均应使用备份。SQL 导出含账号和会话等业务数据，应放在访问受限的位置。

设计上用 BIGINT 保留 SQLite 的 64 位整数范围，字符串使用 utf8mb4 二进制排序规则，JSON 和 Base64 文本按原字符串保存。DateTime 列转成 DATETIME(6)，带时区或 Unix 秒值的时间归一为 UTC。Python 中的 UUID、当前时间等应用生成字段由后续 Java 服务写入。自增序列从导入的行推导。文件存档及静态资源不属于此次 SQLite 迁移。

单主键实体的 Mapper 继承 MyBatis-Plus BaseMapper。Message、BoatFollow、ColorDyeCurrency 和 ItemDye 的 Mapper 使用完整复合键，并提供显式查询、插入、更新及删除方法。
