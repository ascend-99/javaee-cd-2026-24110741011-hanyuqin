# 知衡 · 班级学业质量管理系统

> JavaEE8 课程设计 · `javax.servlet.*` + JSP/JSTL + JDBC + Tomcat9 + MySQL8  
> 教师录入成绩、学生查询成绩、班级学情分析、成绩复核锁定与修改审计。

![登录页](docs/screenshots/01-login.png)

## 1. 项目与选题

- 课程：《Java EE及高级开发课程设计》
- 题目：**班级学业质量管理系统**（教务与校园服务类）
- 题目编号：以本人抽题确认单为准
- 学生：韩雨琴　24110741011　2024级软件工程1班
- 仓库：<https://github.com/ascend-99/javaee-cd-2025-24110741011-hanyuqin>

项目从“只记录分数”升级为“记录—分析—复核—审计”的学业质量闭环：教师可批量录入与修改成绩，系统自动计算平均分、及格率、优秀率和排名；学生可查看个人成绩单；教师可对成绩执行“复核锁定”，锁定后禁止修改和删除，并留下审计记录。

## 2. 技术栈与基线

| 层次 | 技术 |
| --- | --- |
| Java | Java 11（编译 `release 11`） |
| Web | JavaEE8：Servlet 4.0、JSP 2.3、JSTL 1.2 |
| 容器 | Apache Tomcat 9.0.121 |
| 数据访问 | JDBC + PreparedStatement + DAO 分层 |
| 数据库 | MySQL 8.0（utf8mb4） |
| 密码 | BCrypt |
| Excel | Apache POI 5.2.5 |
| 构建 | Maven 3.8+，WAR |

> 本项目不使用 `jakarta.*`、Tomcat10+、Spring Boot 3。

## 3. 核心功能

### 教师端

- 工作台：班级人数、平均分、及格率、优秀率、成绩分布、课程表现、班级排名、重点关注学生。
- 成绩录入：班级/课程/考试选择、整班批量录入、Enter 连续录入、0—100 校验。
- 成绩管理：筛选、分页、单条修改（填写原因）、删除、CSV/Excel 导出。
- **成绩复核锁定**：教师可将已核对成绩锁定；锁定后禁止修改、删除和批量覆盖，解锁后才可再次修改；锁定/解锁写入审计日志。
- Excel 模板下载与导入、导入校验。
- 班级、学生、课程管理；删除前检查关联数据。
- 统计分析：平均分、及格率、优秀率、中位数、最高/最低分、分数段、课程对比、班级排名。
- 修改记录：记录前后分数、操作教师、原因、时间；支持按类型筛选。
- 个人中心：资料、修改密码、密码强度提示。

### 学生端

- 学习概览、平均分、班级排名、GPA、已获学分、成绩趋势。
- 我的成绩、成绩单打印。
- 个人中心、修改密码。

### 通用

- 登录/注销、Session 鉴权、教师/学生角色限制。
- 登录失败节流：同一 IP + 账号 10 分钟内连续失败 5 次锁定 5 分钟。
- 统一 UTF-8 编码、安全响应头、错误页和 Flash 提示。
- 响应式布局，Chart.js 本地化。

## 4. 快速运行

### 4.1 环境

- JDK 11（推荐 11.0.33）
- Maven 3.8+
- MySQL 8.0
- Tomcat 9.0.121（外部部署时）
- IDEA（可选）

### 4.2 初始化数据库

```bash
mysql -u root -p < db/schema.sql
```

默认数据库 `grade_manager`，默认连接 `root / 123456`。可通过环境变量覆盖：

```text
GRADE_DB_URL / GRADE_DB_USER / GRADE_DB_PASSWORD
```

### 4.3 运行

```bash
mvn clean package
mvn compile exec:java
```

或 IDEA 运行 `src/main/java/com/zhihang/grade/Launcher.java`；项目根目录也有 `run.bat`。

访问：

```text
http://localhost:8080
```

### 4.4 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 教师 | teacher | 123456 |
| 学生 | 20230101 | 123456 |

### 4.5 外部 Tomcat9 部署

```bash
mvn clean package
# 将 target/zhihang-grade-studio.war 复制到 Tomcat9/webapps
# 启动 Tomcat9
# 访问 http://localhost:8080/zhihang-grade-studio/
```

详见 [`DEPLOY.md`](DEPLOY.md)。

## 5. 项目结构

```text
zhihang-grade-studio/
├─ README.md
├─ DEPLOY.md
├─ AI_LOG.md
├─ pom.xml
├─ db/
│  └─ schema.sql
├─ docs/
│  ├─ 需求/需求规格说明书.md
│  ├─ 设计/架构设计说明书.md
│  ├─ 设计/数据库设计说明书.md
│  ├─ 设计/接口清单.md
│  ├─ 测试/测试用例.md
│  ├─ 测试/测试报告.md
│  ├─ 测试/缺陷记录.md
│  ├─ 评审/需求评审记录.md
│  ├─ 评审/整改台账.md
│  └─ 答辩/答辩提纲.md
└─ src/
   ├─ main/java/com/zhihang/grade/
   │  ├─ config/        MySQL 连接、建表、演示数据
   │  ├─ dao/           JDBC DAO
   │  ├─ model/         实体与页面模型
   │  ├─ service/       业务校验与事务
   │  ├─ util/          密码、CSV、Excel、登录节流、Web 工具
   │  └─ web/           Servlet、Filter、Listener
   └─ main/webapp/
      ├─ assets/        CSS / JS / Chart.js
      └─ WEB-INF/
         ├─ web.xml     JavaEE8 Servlet 4.0 配置
         └─ views/      JSP 页面
```

## 6. 分层与关键设计

```text
Browser
  │  HTTP / Session
  ▼
Filter 链：EncodingFilter → AuthFilter → FlashFilter → ErrorLogFilter
  ▼
Servlet（控制层，只取参、调用 Service、转发）
  ▼
Service（业务规则、事务、ServiceResult）
  ▼
DAO（PreparedStatement、结果集映射）
  ▼
MySQL 8
```

关键决策：

1. **Servlet + JSP/JSTL，不引入 Spring**：课程基线是 JavaEE8，WAR 直接在 Tomcat9 运行；降低依赖和部署复杂度。
2. **DAO + Service 分层**：SQL 只在 DAO，业务规则和事务只在 Service，Servlet 不直接连库。
3. **成绩复核锁定**：在 `grades.locked` 上增加状态字段，修改/删除/批量保存统一在 Service 层检查，防止绕过页面按钮。
4. **修改审计**：`grade_logs` 记录 CREATE、UPDATE、DELETE、LOCK、UNLOCK；教师、原因和时间可追溯。
5. **登录失败节流**：不依赖外部缓存，使用内存 Map 做课程环境的轻量防爆破；生产可替换为 Redis/网关限流。

详细设计见 `docs/设计/`。

## 7. 测试

```bash
mvn test
mvn clean package
```

测试覆盖：工具类、登录失败节流、成绩业务规则等，详见 `docs/测试/测试报告.md`。

## 8. AI 使用声明（如实）

本课程是 **AI 友好型**课程。本项目在以下环节使用了 AI 编程助手（DeepSeek Harness / DeepSeek）：

- 初始 JavaEE8 工程脚手架、部分 CRUD 代码与 JSP 页面草稿；
- 从旧版 Jakarta/Tomcat11/H2 迁移到 JavaEE8/Tomcat9/MySQL8 的批量替换建议；
- 部分文档、测试用例和答辩 PPT 的结构草稿；
- 代码审查建议（例如发现 SQL 拼接空格、数据库方言和依赖 scope 问题）。

AI 生成内容均经过人工阅读、修改、编译、测试和运行验证后再采用；未采纳的建议（如升级 Tomcat10+、使用 Spring Boot 3、使用 H2）及原因记录在 `AI_LOG.md`。本声明不虚构“完全未使用 AI”，也不把 AI 生成内容冒充为全部手写。

## 9. 文档索引

- [需求规格说明书](docs/需求/需求规格说明书.md)
- [架构设计说明书](docs/设计/架构设计说明书.md)
- [数据库设计说明书](docs/设计/数据库设计说明书.md)
- [接口清单](docs/设计/接口清单.md)
- [测试用例](docs/测试/测试用例.md)
- [测试报告](docs/测试/测试报告.md)
- [缺陷记录](docs/测试/缺陷记录.md)
- [需求评审记录](docs/评审/需求评审记录.md)
- [整改台账](docs/评审/整改台账.md)
- [答辩提纲](docs/答辩/答辩提纲.md)
- [AI 使用日志](AI_LOG.md)

## 10. 版本与过程说明

本仓库保留了原班级成绩系统的早期提交历史，并在新仓库继续按“品牌更名 → 功能改进 → 安全改进 → 文档完善”的方式提交。仓库不包含任何实验报告 Word/PDF；实验课报告单独提交，不进入本项目仓库。

当前阶段的核心变更：

- 系统更名为“知衡 · 班级学业质量管理系统”；
- 增加成绩复核锁定/解锁与审计；
- 增加登录失败节流；
- 增加需求、架构、数据库、接口、测试、评审与 AI_LOG 文档。
