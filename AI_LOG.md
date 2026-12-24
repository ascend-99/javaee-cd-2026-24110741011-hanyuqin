# AI_LOG · AI 使用日志

> 课程为 AI 友好型课程。本日志如实记录当前课程设计中的实质性 AI 协作，不把 AI 生成内容冒充为全部手写，也不虚构“未使用 AI”。
> 工具：DeepSeek Harness / DeepSeek 编程助手（对话式）。
> 所有 AI 输出均经人工阅读、修改、编译、测试、运行验证后采用。

## 记录 1｜2026-12-21｜项目初始化与工程结构

- 目的：建立 JavaEE8 课程设计工程，确定包结构、JSP/JSTL、JDBC 与数据库基线。
- 提示要点：课程要求 JavaEE8 `javax.*` / Tomcat9 / JDK11 / MySQL8；需要班级、学生、课程、成绩、日志、用户六类数据。
- AI 产出：Maven 结构、依赖清单、包结构、数据库初稿、页面结构建议。
- 人工修改：核对 `javax.servlet-api`、JSP/JSTL、Tomcat9、MySQL8 依赖；确认不使用 `jakarta.*`；调整页面与 DAO 分层。
- 验证：`mvn test`、`mvn clean package` 通过；Tomcat9 启动并连接 MySQL8。
- 未采纳：引入 Spring/Jakarta/Tomcat10+ 的建议，与课程基线冲突。

## 记录 2｜2026-12-22｜成绩复核锁定

- 目的：解决“成绩修改后没有最终复核状态、教师之间容易误改”的业务缺口。
- 提示要点：现有 `grades` 表、`GradeService.updateScore/delete/saveBatch`、`GradeServlet` 和 `grades.jsp`；要求锁定后修改/删除/批量保存都被拦截，并写审计日志。
- AI 产出：`locked` 字段、DAO `setLocked`、Service `lock/unlock`、Servlet action、JSP 按钮和禁用输入、`grade_logs` 的 LOCK/UNLOCK 方案。
- 人工修改：把锁定检查同时放在 Service 的更新、删除、批量保存三处，避免只靠页面按钮；保留已有数据库字段兼容；复核日志 action 文案。
- 验证：JUnit 测试；页面锁定后修改/删除被提示；解锁后可修改；日志出现 LOCK/UNLOCK。
- 未采纳：AI 初期只在 JSP 隐藏按钮，未在服务端拦截；已拒绝并补充服务端校验。

## 记录 3｜2026-12-22｜登录失败节流（LoginAttemptService）

- 目的：补充基础安全，降低暴力登录风险。
- 提示要点：现有 LoginServlet 无失败计数；要求轻量、无外部依赖、可测试。
- AI 产出：`LoginAttemptService`、`LoginServlet` 接入、JUnit 测试。
- 人工修改：限定 10 分钟窗口/5 次失败/5 分钟锁定；使用 IP + 账号作为键；成功登录后清除计数；提示不暴露账号是否存在。
- 验证：连续 5 次失败后第 6 次请求返回 429；正确账号可正常登录；测试 `LoginAttemptServiceTest` 通过。
- 未采纳：引入 Redis/Spring Security；课程项目无需额外容器，保持 JavaEE8 + JDBC 的轻量实现。

## 记录 4｜2026-12-22｜报告与答辩材料

- 目的：生成课程设计 Word 文档与 6—8 分钟答辩 PPT 草稿。
- 提示要点：按三份课程要求文件和最终代码，写需求、架构、数据库、接口、测试、AI 日志与总结；PPT 控制在 6—8 分钟。
- AI 产出：文档与 PPT 初稿、演示脚本。
- 人工修改：核对数字、接口路径、代码方法名与截图；删除无法证实的测试/运行结果；补充真实提交和部署路径。
- 验证：文档与仓库代码/数据库一致；PPT 页数与讲稿时长匹配；不包含伪造的运行结果。

## 功能覆盖索引

| 功能/代码 | AI_LOG 记录 | 代码或测试证据 |
| --- | --- | --- |
| 登录失败节流 | 记录 3 | `LoginAttemptService.java`、`LoginServlet.java`；`LoginAttemptServiceTest.java` 覆盖第 5/6 次失败与 429 |
| 成绩复核锁定/解锁 | 记录 2 | `GradeService.java`、`GradeDao.java`、`GradeServlet.java`、`grades.jsp`、`grade-history.jsp` |
| 页面与 CRUD 草稿 | 记录 1 | `src/main/java`、`src/main/webapp`；人工核对接口、SQL 与页面流程 |
| 文档、测试与答辩材料 | 记录 4 | `docs/`、`提交材料/`、`README.md`、`DEPLOY.md` |
| 登录节流的人工取舍 | 记录 3 | 10 分钟窗口、5 次失败、5 分钟锁定、IP+账号键、成功清除；在 `LoginAttemptService` 与 `LoginServlet` 中实现 |

> 说明：本索引用于核对代码功能与 AI_LOG 的对应关系；记录 3 已包含登录节流的实现、人工修改和验证。

## 汇总

| 项目 | 说明 |
| --- | --- |
| AI 工具 | DeepSeek Harness / DeepSeek |
| 使用阶段 | 工程结构、页面/CRUD 草稿、锁定/节流实现与审查、文档与 PPT 草稿 |
| 人工责任 | 需求取舍、功能验收、编译/测试/部署验证、报告数字与截图核对 |
| 未采纳建议 | 不兼容技术栈、只在前端隐藏按钮、引入不必要的外部缓存、伪造“未使用 AI” |
| 诚信说明 | 本日志如实记录 AI 协作；项目代码可现场解释、可构建、可运行、可追溯提交记录 |
