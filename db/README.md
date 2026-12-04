# PostgreSQL 初始化与连接

使用独立运行的 PostgreSQL 18.7，数据库 UTF-8；不使用嵌入式数据库。JDBC 驱动为 `org.postgresql:postgresql:42.7.14`，已经在根目录 `pom.xml` 声明并随 WAR 打包。应用不需要 IDE 私有 JAR，也不会自动建表或回退到内存数据。

## 1. 安装、启动与建库

在 PostgreSQL 官网安装 PostgreSQL 18.7，并安装命令行工具。Windows 可在服务管理器启动 PostgreSQL 服务；使用独立数据目录时，依次执行 `initdb -D <数据目录> -E UTF8 -U <管理员> -W`、`pg_ctl -D <数据目录> -l <日志路径> start`。默认端口 5432；本项目原开发机使用 55432，其他机器不必使用相同端口。

用管理员连接 PostgreSQL，在 `psql` 中执行以下语句。示例密码是占位符，必须替换，不上传真实密码：

```sql
CREATE ROLE course_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE PASSWORD '<仅本机使用的实验密码>';
CREATE DATABASE course_system ENCODING 'UTF8' TEMPLATE template0;
REVOKE ALL ON DATABASE course_system FROM PUBLIC;
GRANT CONNECT ON DATABASE course_system TO course_app;
```

使用管理员身份，在项目根目录执行（`-W` 交互输入管理员密码）：

```sh
psql -h localhost -p 5432 -U <管理员> -W -d course_system -v ON_ERROR_STOP=1 -f db/init.sql
```

再以管理员连接 `course_system`，授权 Web 应用专用账号只读两张实验表：

```sql
GRANT USAGE ON SCHEMA public TO course_app;
GRANT SELECT ON student_accounts, courses TO course_app;
```

不要将管理员账号作为 Web 应用账号。初始化脚本仅在新建的独立实验库执行；两张表的主键保证编号唯一，CHECK 约束保证 `0 <= remaining <= capacity`。脚本使用事务，可以重复执行：已存在的两名学生、四门课程会恢复为指南给定值，不删除其他表、不清空整张表。不要在已有同名业务表的非实验库执行。

## 2. 连接测试与查看二维表

```sh
psql -h localhost -p 5432 -U course_app -W -d course_system
```

连接后执行：

```sql
SELECT student_id, student_name FROM student_accounts ORDER BY student_id;
SELECT * FROM courses ORDER BY course_id;
```

应分别得到 2 名学生与 4 门课程（含剩余名额为 0 的 CS003）。请勿把账号密码表、连接密码或会话标识截图上传。

## 3. 把连接配置传给 Tomcat 进程

DAO 只读取这三个环境变量，不读取外部配置文件：

```powershell
$env:COURSE_DB_URL = 'jdbc:postgresql://localhost:5432/course_system'
$env:COURSE_DB_USER = 'course_app'
$env:COURSE_DB_PASSWORD = '<仅本机使用的实验密码>'
```

在同一 PowerShell 终端执行 Tomcat 的 `bin\catalina.bat run`，子进程将继承变量。Linux/macOS 使用 `export COURSE_DB_URL=...` 等，再执行 `bin/catalina.sh run`。

IDEA 本地运行：Run → Edit Configurations → Tomcat Server → Local，在 Startup/Connection → Run 的环境变量设置中填写上述三项，再停止并重启该 Tomcat。也可以完全退出 IDEA，在设置好变量的终端重新启动 IDEA，让它与随后启动的 Tomcat 继承变量。修改环境变量后必须重启相应进程；仅刷新网页不生效。不要把真实值写入受版本管理的运行配置、源码、README 或 ZIP。

## 4. 数据变化与故障验证

只针对自己建立的独立测试库，使用管理员或具有修改权限的测试账号执行 T14：将 CS003 的 `remaining` 从 0 改为 1，重新请求 API 应出现该课程；恢复为 0 后再次请求应消失。应用账号保持只读。

T15：先登录取得浏览器会话，临时停止自己的测试数据库，或者将测试账号改成 `NOLOGIN`（使后续新建连接失败）；请求已认证课程 API、登录 API 均应返回 HTTP 500 / `INTERNAL_ERROR`。使用无效连接 URL 启动另一测试实例也可以验证连接失败响应。恢复数据库或 `LOGIN` 后重新登录、查询应恢复正常。登录过程出现 500 后旧会话必须失效。不要停止他人共用的数据库。

测试结束后恢复正确连接配置及 `db/init.sql` 中的统一数据；不向源码中加入测试数据、备用账号或内存回退。
