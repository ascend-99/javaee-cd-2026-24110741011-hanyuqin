# 知衡 · 部署说明（JavaEE8 + Tomcat9 + MySQL8）

> 适用环境：Windows / Linux；JDK 11；Maven 3.8+；Apache Tomcat 9.x；MySQL 8.x。
> 本项目固定使用 JavaEE8 的 `javax.servlet.*` 命名空间，不使用 `jakarta.*`，不使用 Tomcat 10+。

## 1. 环境前提

| 组件 | 要求 | 本次验证版本 |
| --- | --- | --- |
| JDK | 8 或 11 | 11.0.33 |
| Maven | 3.8+ | 3.9.14 |
| Tomcat | 9.x | 9.0.121 |
| MySQL | 8.x | 8.0.45 |
| 浏览器 | Chrome / Edge | Edge |

检查命令：

```bash
java -version
mvn -v
mysql --version
```

## 2. 初始化数据库

启动 MySQL80 服务，使用有建库权限的账号执行：

```bash
mysql -u root -p < db/schema.sql
```

默认数据库名为 `grade_manager`，字符集 `utf8mb4`。应用首次启动时也会自动创建数据库、数据表并写入演示数据。

默认连接配置：

```text
URL      jdbc:mysql://localhost:3306/grade_manager?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
USER     root
PASSWORD 123456
```

生产环境请通过环境变量覆盖，不要把真实密码提交到 GitHub：

```bash
set GRADE_DB_URL=jdbc:mysql://localhost:3306/grade_manager?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
set GRADE_DB_USER=grade_app
set GRADE_DB_PASSWORD=你的密码
```

也可以使用 JVM 参数：`-Dgrade.db.url=... -Dgrade.db.user=... -Dgrade.db.password=...`。

## 3. 构建

在项目根目录执行：

```bash
mvn clean package
```

产物：

```text
target/zhihang-grade-studio.war
```

## 4. 部署到外部 Tomcat9

1. 停止 Tomcat9。
2. 删除旧的 `webapps/zhihang-grade-studio` 目录和旧 WAR。
3. 将 `target/zhihang-grade-studio.war` 复制到 Tomcat9 的 `webapps` 目录。
4. 启动 Tomcat9：

```bash
# Windows
set JAVA_HOME=C:\path\to\jdk-11
set CATALINA_HOME=C:\path\to\apache-tomcat-9
%CATALINA_HOME%\bin\startup.bat

# Linux
export JAVA_HOME=/opt/jdk-11
export CATALINA_HOME=/opt/apache-tomcat-9
$CATALINA_HOME/bin/startup.sh
```

5. 部署后健康检查：curl http://localhost:8080/zhihang-grade-studio/health，应返回 OK。

6. 打开：

```text
http://localhost:8080/zhihang-grade-studio/
```

如果 Tomcat 的 8080 端口被占用，修改 `conf/server.xml` 中的 Connector 端口，或停止占用进程。

## 5. 验证步骤

1. 打开登录页，使用教师账号 `teacher / 123456` 登录。
2. 进入工作台，确认班级人数、平均分、及格率有数据。
3. 进入成绩录入，选择班级、课程、考试，保存一条成绩。
4. 进入学生端，使用 `20230101 / 123456` 登录，确认能查询个人成绩。
5. 打开 MySQL 客户端，查询：

```sql
USE grade_manager;
SELECT COUNT(*) FROM students;
SELECT COUNT(*) FROM grades;
SELECT * FROM grade_logs ORDER BY changed_at DESC LIMIT 5;
```

## 6. 常见问题

| 问题 | 定位 | 解决 |
| --- | --- | --- |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | WAR 中缺少 MySQL 驱动 | 确认 `mysql-connector-j` 依赖已打包，重新 `mvn clean package` |
| `Access denied for user` | 数据库账号/密码错误 | 检查 `GRADE_DB_USER`、`GRADE_DB_PASSWORD` |
| `Unknown database 'grade_manager'` | 未初始化数据库 | 执行 `db/schema.sql`，或让应用首次启动自动建库 |
| 404 | WAR 未解压或上下文路径错误 | 访问 `/zhihang-grade-studio/`，检查 `webapps` 目录 |
| 中文乱码 | 数据库或 JSP 编码不对 | 使用 `utf8mb4`，JSP 页面 `pageEncoding="UTF-8"` |
| 端口冲突 | 8080 已占用 | 修改 Tomcat `server.xml` 端口，或停止占用进程 |
| JSP 编译失败 | Tomcat 版本或 JSTL 缺失 | 必须使用 Tomcat9 + JSTL 1.2，不能混用 Jakarta JSTL |

## 7. 运行数据说明

- 数据库：MySQL8 的 `grade_manager`
- 默认演示数据：3 个班级 / 38 名学生 / 5 门课程 / 504 条成绩
- 应用不会把数据库密码写入代码仓库，部署时通过环境变量注入
- 停止应用：`shutdown.bat`（Windows）或 `shutdown.sh`（Linux）

## 8. 项目基线声明

本项目使用：

```text
JavaEE8 / javax.servlet.* / JSP 2.3 / JSTL 1.2
Tomcat9 / JDK11 / Maven / MySQL8
```

仓库和依赖中不包含 `jakarta.*`、Tomcat10+ 或 Jakarta EE 依赖。
