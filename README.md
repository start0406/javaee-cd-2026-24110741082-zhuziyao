# javaee-cd-2026-24110741082-zhuziyao

《Java EE 及高级开发课程设计》课程设计仓库｜题目：**校园二手交易平台（管理员后台）**

## 一、基本信息

| 项目 | 内容 |
| --- | --- |
| 课程 | Java EE 及高级开发课程设计（I123S00102，3 学分，48 学时） |
| 学号 | 24110741082 |
| 姓名 / 姓名拼音 | 朱自姚 / zhuziyao |
| 题目类别 | 2 电子商务与在线交易 |
| 题目名称 | 校园二手交易平台（本人承担管理员后台部分） |
| 抽题编号 | BN.22C |
| 仓库地址 | https://github.com/start0406/javaee-cd-2026-24110741082-zhuziyao |
| 主干分支 | `main`（可运行主干）、`dev`（集成）、`feature/功能名`（功能分支） |

> 仓库地址按平台「我的令牌」页要求填写：`https://github.com/账号/仓库名` 的完整链接，仓库名为 `javaee-cd-年份-学号-姓名拼音`，不使用邀请链接、不只写仓库名。

## 二、题目与业务边界

校园二手交易中，卖家发布商品后需要有人核对信息是否合规，买家下单后平台需要能追溯订单，用户举报的违规商品需要有人核实并联动下架。本仓库实现这条链路上的**管理员后台**：

- **做**：管理员登录/退出与未登录拦截；商品列表、新增、编辑、下架、审核（通过/驳回）；平台订单查询；举报处理（核实后联动下架商品、或驳回）；部署健康检查。
- **不做**（主动放弃，理由见 [需求规格说明书 3.2](docs/需求/需求规格说明书.md)）：买家端下单流程、卖家端发布页、支付与物流对接、图片上传与存储、消息通知。这些属于同一业务的其他角色端，本人在 48 学时内优先把"审核—订单—举报"的管理闭环做扎实。

## 三、技术栈与选型

| 层 | 选型 | 说明 |
| --- | --- | --- |
| 语言/规范 | Java 8，Java EE 8（`javax.servlet.*`） | 课程要求不使用 `jakarta.*` |
| Web 容器 | Tomcat 9.0.85（建议固定此补丁版以便复现；同 9.0.x 补丁线的其他版本亦可） | Tomcat 10+ 使用 `jakarta.*`，本项目 Servlet 无法加载 |
| 数据库 | MySQL 8.0（utf8mb4） | JDBC + `PreparedStatement`，不引入 ORM |
| 视图 | JSP + JSTL/EL | 服务端渲染，配合 `LoginFilter` 统一拦截 |
| 构建 | Maven（`war`） | 目录非标准 Maven 布局，`pom.xml` 已显式指定 `sourceDirectory`/`warSourceDirectory` |

选型依据与放弃的备选方案见 [架构设计说明书 ADR 部分](docs/设计/架构设计说明书.md#五架构决策记录adr)。

## 四、目录说明

```
javaee-cd-2026-24110741082-zhuziyao/
├── README.md                    # 本文件：题目、技术栈、运行步骤、AI 使用声明
├── AI_LOG.md                    # AI 协作记录（时间/工具/目的/提示要点/产出/采纳与修改）
├── .gitignore                   # 排除编译产物、IDE 配置、本地数据库配置
├── pom.xml                      # Maven 打包配置（war）
├── db/
│   ├── init.sql                 # 建库 + 四张表（admin/goods/order/report）
│   └── data.sql                 # 初始化演示数据
├── src/                         # 源码（分层包结构）
│   ├── jdbc.properties          # 数据库连接模板（可被环境变量覆盖）
│   └── com/campus/
│       ├── entity/              # 实体：Admin / Goods / Order / Report
│       ├── dao/                 # 数据访问：AdminDao / GoodsDao / OrderDao / ReportDao
│       ├── service/             # 业务规则：GoodsService（校验、状态流转）
│       ├── servlet/             # 控制器：登录、商品、订单、举报、健康检查等 12 个 Servlet
│       ├── filter/              # LoginFilter 登录拦截
│       ├── exception/           # BizException 业务异常
│       └── util/                # DBUtil 连接与配置读取
├── WebContent/                  # 视图层
│   ├── WEB-INF/web.xml          # Servlet/Filter 映射
│   ├── login.jsp  index.jsp  goods_list.jsp  goods_add.jsp
│   ├── goods_edit.jsp  order_list.jsp  report_list.jsp
│   └── static/style.css
└── docs/
    ├── 需求/需求规格说明书.md
    ├── 设计/架构设计说明书.md、数据库设计说明书.md、接口清单.md
    ├── 测试/测试用例.md、测试报告.md、缺陷登记.md
    ├── 部署说明.md
    └── 课程实验报告/            # 实验一至实验八报告（过程材料）
```

## 五、运行步骤

环境前提：JDK 8 或 11、Tomcat 9.0.85（9.0.x 补丁线）、MySQL 8.0+、Maven 3.8+（可选）。

```bash
# 1. 建库建表 + 初始化数据
mysql -u root -p --default-character-set=utf8mb4 < db/init.sql
mysql -u root -p --default-character-set=utf8mb4 < db/data.sql

# 2. 数据库连接（可直接改文件，也可用环境变量覆盖）
#    src/jdbc.properties 中的 db.user / db.password 改成本机 MySQL 账号
#    或设置 DB_URL / DB_USER / DB_PASSWORD（优先级：系统属性 > 环境变量 > 文件 > 默认值）

# 3. 构建
mvn clean package          # 产物：target/CampusSecondHand.war

# 4. 部署启动
#    把 war 放进 Tomcat9 的 webapps，执行 bin/startup.bat（或 startup.sh）
```

验证访问（上下文路径 `/CampusSecondHand`）：

| 检查项 | 地址 | 期望 |
| --- | --- | --- |
| 登录页 | `http://localhost:8080/CampusSecondHand/login.jsp` | 显示管理员登录表单 |
| 健康检查 | `http://localhost:8080/CampusSecondHand/health` | `{"status":"UP","db":"CONNECTED","dbOk":true,"goods":9,...}` |
| 未登录拦截 | `http://localhost:8080/CampusSecondHand/goodsList` | 302 跳转 `login.jsp` |

测试账号：`admin / 123456`（另有 `lizl / 123456`）。完整部署步骤、故障分支与非 IDE 验证记录见 [部署说明](docs/部署说明.md)。

## 六、数据库初始化说明

- 库名 `javaee_cd_2026_24110741082`，字符集 `utf8mb4`，引擎 `InnoDB`。
- 四张表：`admin`（管理员）、`goods`（商品）、`order`（订单）、`report`（举报）。
- `goods.status`：`0` 待审核（`STATUS_PENDING`）、`1` 已通过（`STATUS_APPROVED`）、`2` 已驳回（`STATUS_REJECTED`）、`3` 已下架（`STATUS_OFFLINE`）、`4` 管理员软删除（`STATUS_DELETED`，与字典存在偏差，已登记为 D-01）。审核状态机（常量 + `canTransition`）集中在 `GoodsService`，禁止 `REJECTED → APPROVED` 直接通过，详见需求 BR-01。
- `report.status`：`0` 待处理、`1` 已核实、`2` 已驳回。
- `order` 是 MySQL 保留字，SQL 中必须写成 `` `order` ``。
- 表结构与字段说明见 [数据库设计说明书](docs/设计/数据库设计说明书.md)。

## 七、AI 工具使用声明

本课程为 AI 友好型课程，本人在开发过程中使用了 AI 辅助工具，使用范围与留痕方式如下：

| 用途 | 工具 | 留痕要求 | 记录位置 |
| --- | --- | --- | --- |
| 代码补全、报错解释、语法与 API 查询 | Trae（DeepSeek-V4.1-Flash）、VS Code AI 插件 | 在 README 声明即可（L1） | 本节 |
| 文档骨架生成、文档措辞与结构整理、需求清单补盲、建库脚本拆分 | Trae（DeepSeek-V4.1-Flash） | 逐条记录（L2） | [AI_LOG.md](AI_LOG.md) |
| 架构方案比选、数据库与接口设计草案 | Trae（DeepSeek-V4.1-Flash） | 逐条记录并说明修改（L2） | [AI_LOG.md](AI_LOG.md) |
| 业务状态机设计（商品审核状态常量与转换规则） | Trae（DeepSeek-V4.1-Flash） | 逐条记录并说明修改（L2） | [AI_LOG.md](AI_LOG.md) A-011 |

声明要点：

1. 所有业务规则（审核状态流转、举报联动下架、参数校验）均由本人核对代码后确认，AI 生成的建议若与本人判断不一致则以本人判断为准，未采纳的建议在 AI_LOG 中注明原因。
2. AI 未参与伪造运行结果、测试数据与提交时序；测试报告中未实际执行的用例已明确标注"未执行"。
3. AI 生成内容本人均能解释其调用链与取舍理由，答辩时可就任意文件接受质询。

## 八、文档索引

| 文档 | 内容 |
| --- | --- |
| [需求规格说明书](docs/需求/需求规格说明书.md) | 系统边界、角色权限、用例（主流程+异常流程）、功能与非功能需求、验收标准 |
| [架构设计说明书](docs/设计/架构设计说明书.md) | 分层图、模块图、部署图、调用链、ADR 决策记录、与代码的已知偏差 |
| [数据库设计说明书](docs/设计/数据库设计说明书.md) | E-R、表结构、字段字典、索引与约束、扩展性分析 |
| [接口清单](docs/设计/接口清单.md) | 12 个 Servlet 的路径、方法、参数、返回、异常与错误提示 |
| [测试用例](docs/测试/测试用例.md) / [测试报告](docs/测试/测试报告.md) / [缺陷登记](docs/测试/缺陷登记.md) | 用例设计、执行记录、缺陷与回归 |
| [部署说明](docs/部署说明.md) | 环境、构建、部署、验证、故障分支 |
| [AI_LOG.md](AI_LOG.md) | AI 协作逐条留痕 |

## 九、里程碑与标签

| 标签 | 含义 | 对应节点 |
| --- | --- | --- |
| `v0.1` | 需求冻结 | 第 2 周：需求规格说明书 |
| `v0.2` | 架构评审通过 | 第 4 周：架构与数据库文档、接口清单 |
| `v0.3` | 中期版本一 | 第 6 周：可运行系统 + 整改计划 |
| `v0.5` | 中期版本二 | 第 10 周：测试报告、安全自查、部署说明 |
| `v1.0` | 答辩版本 | 第 11 周：答辩材料齐全 |

标签在对应节点由本人打在本仓库的提交上，作为成绩认定的时间锚点。
