# 实验一验收记录

验收日期：2026-12-04。依据《实验指南一》接口契约 v1.1。

## 环境与构建

实际使用 Microsoft OpenJDK 17.0.21.1、Apache Maven 3.9.9、Apache Tomcat 10.1.62、Jakarta Servlet 6.0.0、独立进程 PostgreSQL 18.7。使用 JDK 17 执行 `mvn clean package`，成功生成 `target/course-system.war`；在全新 Tomcat CATALINA_BASE 部署该 WAR，应用上下文 `/course-system`。

`dependency:tree` 的应用依赖仅有：

```text
edu.course:course-system:war:1.0.0
+- jakarta.servlet:jakarta.servlet-api:jar:6.0.0:provided
\- org.postgresql:postgresql:jar:42.7.14:compile
```

WAR 的第三方运行库仅 PostgreSQL 驱动；Servlet API 由容器提供。没有 Spring、JSON 库、ORM、连接池或前端框架。应用不读取原开发机的外部配置文件，只从进程环境变量读取三项数据库配置。

## 指南 T01—T15

| 编号 | 实际验证 | 结果 |
| --- | --- | --- |
| T01 | 20260001 正确密码登录，返回张三；浏览器自动进入课程页 | 通过 |
| T02 | 20260002 正确密码登录，返回李四 | 通过 |
| T03 | 错误密码返回 401 / INVALID_CREDENTIALS | 通过 |
| T04 | 不存在学号返回相同 401 错误结构 | 通过 |
| T05 | 缺少、空白、重复学号或密码，七组参数边界，均返回 400 | 通过 |
| T06 | 新会话查询课程返回 401 / UNAUTHORIZED，不创建 Session Cookie | 通过 |
| T07 | 登录后得到三条记录，六个字段和值及数字类型完全匹配 | 通过 |
| T08 | CS003 被 Service 排除，返回 CS001、CS002、CS004，顺序正确 | 通过 |
| T09 | 同一 Cookie 重复请求、浏览器刷新均无需重复登录 | 通过 |
| T10 | 浏览器清除 Cookie 后刷新，API 401，页面提示并回登录页 | 通过 |
| T11 | 成功登录后再次错误登录，使旧 Session 失效，随后查询为 401 | 通过 |
| T12 | 独立调用真实 DAO 返回四门、Service 返回三门，Student 无密码；核对三个 record、构造与方法契约 | 通过 |
| T13 | JDK 17 干净 Maven 打包，驱动由 WAR 提供，全新 Tomcat 10.1.62 同源部署运行 | 通过 |
| T14 | 仅在独立测试库将 CS003 剩余 0→1，下一请求立刻包含；恢复 0 后消失 | 通过 |
| T15 | 临时将测试专用账号设为 NOLOGIN，使新连接认证失败；已认证课程与登录均返回 500 / INTERNAL_ERROR；恢复 LOGIN 后正常 | 通过 |

T15 发生在已经登录的同一测试实例，不只测试启动失败；还确认 500 登录使旧会话失效。没有停止其他用户数据库，没有使用硬编码备用数据。测试结束恢复统一数据、账号 LOGIN 与正确配置。

## 扩展检查

58 项 Java 分层契约断言、32 组真实 HTTP 检查、12 组 Edge 浏览器检查，全部通过：

- Service 使用实际传入的 DAO，拒绝 null；学号与密码按原始字符串匹配，不 trim、不转大小写；SQL 注入形式输入不会登录成功。
- DAO 查询全部课程并升序，返回不可修改列表；关闭 Connection、PreparedStatement、ResultSet；不声明额外受检异常。
- Servlet 公开无参构造与两个 @WebServlet 映射正确；Session 仅保存 String 类型 studentId，超时 1800 秒。
- 错误或缺失 Content-Type、登录含 URL 查询字符串均为 400；400 同样使旧登录失效；再次正确登录更换 Session ID。
- 所有定义响应含三个顶层字段、UTF-8 JSON、no-store；密码、连接串不进入响应。引号、反斜杠、换行、控制字符、中文可正确转义和解析。
- 全部课程剩余为 0 时 API 返回 []，浏览器显示“暂无可选课程”。
- 浏览器以 textContent 渲染课程名，HTML 字符串不执行；不写 localStorage/sessionStorage；没有未捕获脚本异常。
- 登录页及课程页能够处理网络失败和 JSON 解析失败；课程页对 500 提示服务器错误。
- 两张运行截图位于 docs/，不含密码、Cookie 或连接凭证。

## 提交检查

最终从四个实际源码目录生成独立 ZIP；逐文件检查压缩包路径、内容及源码一致性。每包仅有 webapp/、controller/、service/、dao/ 中对应的唯一顶层目录，不含共享 Model、README、构建文件、数据库资料、第三方 JAR、编译产物或 IDE 配置。

完整项目单独保留 pom.xml、公共 model/、db/ 初始化资料和说明；四个 ZIP 位于仓库根目录。提交前扫描实际暂存文件及 ZIP 内文件，排除真实数据库密码、会话标识、API Token、绝对路径运行依赖和旧框架代码。

已知范围：这是实验一要求的“登录与浏览可选课程”，不实现选课写入、注册、退出或管理员功能。教学明文密码只存在统一初始化数据中。没有发现尚未修复的实验一功能问题；教师最终验收仍以指定环境和指南为准。
