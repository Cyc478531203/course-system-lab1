# 高校选课系统 · 实验一

功能、技术环境和 Java 契约按照《实验指南一》接口契约 v1.1，在原 demo7 选课系统基础上统一重构。应用仅实现学生登录和浏览可选课程：两个静态页面、两个原生 Servlet，采用 View → Controller → Service → DAO 四层结构，共享指南给定的三个 Model。没有 Spring、ORM、JSON 库、连接池或前端框架，不包含选课写入、访客入口等本阶段未要求的功能。四个 ZIP 的交付结构按本人后续明确要求调整：Service 与 Model 同包，四包合起来包含完整项目源码、构建文件和数据库资料；这与指南原来的“每包一个层目录、不含公共 Model”等打包规则不同。

## 环境与目录

- JDK **17**，Maven **3.9.x**，Apache Tomcat **10.1.62**。
- Jakarta Servlet **6.0.0**，容器提供；只使用 `jakarta.servlet.*`。
- 外部 PostgreSQL **18.7**，UTF-8；JDBC 驱动 **42.7.14**，由 Maven 随 WAR 打包。
- 所有源码、请求与 JSON 响应均为 UTF-8。标准 WAR 名称 `course-system.war`，上下文 `/course-system`。

```text
course-system/
├── pom.xml
├── README.md
├── db/
│   ├── init.sql
│   └── README.md
├── src/main/java/edu/course/
│   ├── controller/  LoginServlet.java、CourseServlet.java、JsonResponse.java
│   ├── service/     CourseService.java
│   ├── dao/         CourseDao.java、Database.java、DataAccessException.java
│   └── model/       Student.java、StudentAccount.java、Course.java
├── src/main/webapp/
│   ├── index.html
│   ├── courses.html
│   ├── css/style.css
│   └── js/          login.js、courses.js
├── view.zip
├── controller.zip
├── service.zip
└── dao.zip
```

原 IDEA 文件夹名称 `demo7` 可以保留；Maven 坐标统一为 `edu.course:course-system:1.0.0`，运行上下文不能沿用旧 `/demo7_war_exploded`。不需要 `web.xml`、JSP 或额外前端服务器。

## 从源码运行

1. 安装上述指定版本。设置 `JAVA_HOME` 为 JDK 17，并将 JDK 的 `bin` 和 Maven 3.9.x 的 `bin` 加入 PATH。检查 `java -version` 与 `mvn -v`，两者均须使用 Java 17。
2. 按 [db/README.md](db/README.md) 创建独立 PostgreSQL 数据库、初始化两张表，并授予实验账号只读权限。真实密码仅在本机配置，不提交到仓库。
3. 在根目录执行 `mvn clean package`，得到 `target/course-system.war`。不需要手动下载 JAR 或将驱动放入 Tomcat 的 lib。
4. 停止 Tomcat，将旧 `course-system.war` 及它对应的展开目录移出 Tomcat 的 webapps；复制新 WAR 到 `webapps/course-system.war`。不要运行旧展开目录。
5. 在用于启动 Tomcat 的终端设置 `COURSE_DB_URL`、`COURSE_DB_USER`、`COURSE_DB_PASSWORD`，见数据库说明中的占位示例。确保 `JAVA_HOME` 仍指向 JDK 17，再在该终端运行 `bin/catalina.bat run`（Windows）或 `bin/catalina.sh run`（Linux/macOS）。检查启动日志为 Tomcat 10.1.62。
6. 访问 `http://localhost:8080/course-system/index.html`（端口可按本机配置调整）。浏览器、静态资源和 API 均来自同一 Web 应用。

IDEA：把 `pom.xml` 作为 Maven 项目重新加载；Project SDK、Maven Runner 的 JRE 均选 17。配置 Tomcat Server → Local，Tomcat Home 选 **10.1.62**；Deployment 添加本项目的 WAR 或 WAR exploded，Application context 填 `/course-system`。在运行配置的环境变量中填写数据库三项，再重启 Tomcat。不要把含真实密码的 `.idea` 配置提交到 GitHub。IDEA 只是编辑和启动工具，应用不依赖 IDE 私有库。

## 统一账号与数据

以下均为指南给定的虚构教学账号，不是真实个人账号：

| 学号 | 姓名 | 教学密码 |
| --- | --- | --- |
| 20260001 | 张三 | demo123 |
| 20260002 | 李四 | demo456 |

| 课程编号 | 课程名称 | 教师 | 学分 | 容量 | 剩余 |
| --- | --- | --- | ---: | ---: | ---: |
| CS001 | Web应用开发 | 王老师 | 3 | 40 | 15 |
| CS002 | 计算机网络 | 李老师 | 4 | 50 | 8 |
| CS003 | 数据库原理 | 张老师 | 3 | 40 | 0 |
| CS004 | 操作系统 | 刘老师 | 4 | 60 | 20 |

账号、密码和课程只从数据库查询，不在 Java 或前端维护固定返回数据。DAO 返回全部四门课程，Service 才筛选 `remaining > 0`，页面默认显示 CS001、CS002、CS004。教学明文密码仅用于本实验，不能作为生产系统存储方式。

## 各层职责与契约

| 层 | 代码与职责 |
| --- | --- |
| View | HTML/CSS/原生 JavaScript；提交表单、fetch API、用 textContent 显示数据与错误 |
| Controller | 两个注解映射的 HttpServlet；解析 HTTP、管理 Session、生成状态码和 JSON；JsonResponse 是本层内部辅助类 |
| Service | 保存构造方法传入的 CourseDao；精确核对密码、返回不含密码的 Student、筛选有名额的课程；不依赖 HTTP 或 JDBC |
| DAO | CourseDao 从真实 PostgreSQL 查询，PreparedStatement 绑定参数，try-with-resources 关闭连接、语句与结果集；不验证密码、不筛选课程 |
| 共享 Model | 指南原样的三个 record；StudentAccount 只在 DAO 与 Service 之间传递 |

MVC 中 View 是界面，Controller 协调请求，Model 表示应用数据及业务相关部分。本实验具体分成上述四层，不能把 MVC 简单理解成 Controller、Service、DAO 三层。除 Model 外，各层只能依赖下一层公开契约；Controller 创建 DAO 仅用于组装 CourseService，不直接调用 DAO 查询方法。辅助类留在所属层，没有额外共享工具包。

规定的 Java 公开签名全部保持：

```java
public CourseDao()
public StudentAccount findStudentById(String studentId)
public List<Course> findAllCourses()

public CourseService(CourseDao dao)
public Student login(String studentId, String password)
public List<Course> getAvailableCourses()
```

## API 与 Session

所有下列响应均有 `code`、`message`、`data`，返回 `application/json; charset=UTF-8` 与 `Cache-Control: no-store`。错误 `data` 为 null，课程数字字段为 JSON 数字。Controller 用标准 Java 转义 JSON 字符串，没有 JSON 库。

| 请求 | 条件 | HTTP / code |
| --- | --- | --- |
| POST `./api/login` | UTF-8、URL 编码表单，studentId/password 各一次；验证成功 | 200 / SUCCESS，data 为 Student |
| 同上 | 学号不存在或密码错误 | 401 / INVALID_CREDENTIALS |
| 同上 | 内容类型错误或缺失、缺少/空白/重复参数、含查询字符串 | 400 / INVALID_PARAMETER |
| GET `./api/courses` | 有效登录会话 | 200 / SUCCESS，data 为可选课程数组；无可选课程则为 [] |
| 同上 | 没有有效会话 | 401 / UNAUTHORIZED |
| 上述两个受支持方法 | 数据库或其他内部故障 | 500 / INTERNAL_ERROR |

登录成功时先使旧 Session 失效，创建新 Session，保存 String 类型的 `studentId` 及仅用于展示的 `studentName`，不活动超时 1800 秒。登录失败（400、401、500）也使旧会话失效。课程接口只调用 `getSession(false)` 检查已有会话，不创建匿名会话。Tomcat 自动管理 JSESSIONID Cookie，前端用同源请求自动携带；不手工处理会话 ID，不在 Storage、URL、控制台或页面保存密码、会话标识。表单不预填账号密码。

### 当前学生展示与三门可选课程

登录成功后，现有 courses.html 页面展示“当前学生：张三（学号：20260001）”或“当前学生：李四（学号：20260002）”。姓名取自 Service 返回的 Student，由服务器会话保存；GET 课程成功时，通过额外的 `X-Student-Id`、`X-Student-Name` 响应头提供展示信息，使用标准 URL 编码传输中文，前端解码后用 textContent 显示。课程响应的 JSON 仍严格保持指南的 `code/message/data` 结构及数组字段，没有增加 API、Model 字段或第三个网页。

不在浏览器 Storage 中缓存账号或姓名，也不从 URL、用户输入或硬编码名单判断当前用户。刷新课程页、同一浏览器其他标签页切换登录账号后，展示信息随当前服务器会话重新获取；未登录时不返回个人信息。

指南第 11 部分的 T07 明确要求课程响应包含 3 条，T08 明确排除满员 CS003，T12 明确“DAO 返回 4 门、Service 返回 3 门”。因此数据库有四门不代表可选课程页面应默认显示四门：CS003 的 remaining 为 0，必须被 Service 排除。T14 将其临时改为 1 后，下一请求应显示四门；恢复为 0 后回到三门。不能为展示四门而删除筛选规则或改动统一数据。

## DevTools 课堂演示

打开浏览器 F12 → Network，勾选 Preserve log：

1. 在登录页输入教学账号并登录。查看 `api/login`：Request Method 为 POST，Payload 的 Form Data 是 `studentId` 与 `password`，Response 是 Student JSON。
2. 自动进入课程页。查看 `api/courses`：Request Method 为 GET，没有表单请求体，Response 是三门可选课程。Cookie 由浏览器自动携带。
3. 刷新课程页，仍应成功查询。在 Application → Cookies 清除本站 Cookie 后刷新，应返回 401，并提示登录。
4. 错误登录、修改自己测试数据库的 CS003 剩余名额、临时使测试连接失效，分别观察 401、数据变化、500。结束后恢复数据与连接。

只在本机观察请求凭证，不上传包含密码、连接串或完整 Cookie 的 DevTools 截图。

## 验收与四个 ZIP

验收记录见 [CHECKS.md](CHECKS.md)。按最新交付要求，四个 ZIP 合起来包含完整项目的全部 Java、HTML、CSS、JavaScript、Maven 构建文件、数据库初始化脚本、说明及截图。每个文件只归入一个 ZIP，保留相对于项目根目录的原始路径，内容与最终源码逐字节一致。

| ZIP | 包内路径 | 内容 |
| --- | --- | --- |
| view.zip | src/main/webapp/、docs/ | 两个 HTML、CSS、两个 JS，以及运行截图 |
| controller.zip | src/main/java/edu/course/controller/ | LoginServlet.java、CourseServlet.java、JsonResponse.java |
| service.zip | src/main/java/edu/course/service/、src/main/java/edu/course/model/，以及根目录公共文件 | CourseService.java、三个公共 Model、pom.xml、README.md、CHECKS.md、.gitignore、.gitattributes |
| dao.zip | src/main/java/edu/course/dao/、db/ | 三个 DAO 层源码、init.sql、数据库 README.md |

Service 与 Model 只是放进同一个 ZIP；Java 包仍分别为 `edu.course.service` 和 `edu.course.model`，类、方法和字段契约均不改变。这里不再使用此前的 `service.zip → service/` 单层目录打包方式。

还原方法：创建一个空目录，将四个 ZIP 全部解压到该目录，不选择“每个压缩包解压到各自同名文件夹”。解压后 `pom.xml` 应与 `src/`、`db/`、`docs/` 同级；使用 JDK 17、Maven 3.9.x 执行 `mvn clean package` 即可生成 WAR。数据库初始化、环境变量和部署步骤仍按上文执行。

四个 ZIP 位于仓库根目录，与 pom.xml 同级，不再合成总包，也不互相嵌套。保留独立的完整源码树，便于 GitHub 浏览和后续开发。压缩包不包含 target/、.git/、IDE 配置、JDK、Tomcat、第三方 JAR、真实数据库凭证或本机运行数据。这些本机产物不是可交付源码；驱动仍由 Maven 获取，真实配置由运行者提供。

AI 用于辅助约束核对、重构和测试；提交者仍须理解并对代码负责。已知问题及未完成事项以 CHECKS.md 的实测结果为准。
