# helium-codegen

## 项目说明
基于 [renren-generator](https://gitee.com/renrenio/renren-generator) 二次开发，适配 Helium 脚手架的独立代码生成器，点点点几下即可生成标准 CRUD 骨架，减少无谓的重复劳动

注意：它是独立项目，升级要单独拉取

【[文档站](https://helium.uncarbon.cc/)】

## 它能做什么？
1. 后端 Java 代码
   1. Controller（分页/详情/新增/修改/删除）
   2. Query/Request 模型、DTO
   3. Entity、Mapper（可选 XML）
   4. Service 接口与实现
   5. 新菜单 DDL SQL
2. 管理前端 Vue3 代码（适配 `helium-admin-ui`）
   1. API 契约 TS 类型与接口
   2. 列表页
   3. 表格列/表单定义
   4. 新增/编辑表单
   5. 前端工程重新运行`pnpm dev`，会自动同步 `src/api` 各级 `index.ts`（也可手动执行 `pnpm gen:api-barrels`）

## 如何使用

1. 克隆项目源码，到自己的电脑上
2. 找到`resources/application-datasource.yml`，修改里面的数据库数据源——指向**目标业务库**（要生成哪张表就连哪个库）
3. 找到`CodegenApplication`启动类，运行项目
4. 浏览器访问 http://127.0.0.1:6688 ，就能看到代码生成器页面了
5. 在 WebUI 上勾选目标表（可同时选择多个），点击「生成」按钮后，弹出 zip 包下载
6. 解压后：**新菜单 DDL SQL 需要手动在业务数据库中运行**；源代码分别合入到后端工程、管理前端工程，也可交给 AI Agent 自动合入（见下节）

## 用 AI Agent 自动部署生成产物

把生成器下载的 zip 交给 AI Agent（Claude Code、Codex 等），替换下面三个占位符后整段粘贴即可：

```text
帮我部署代码生成器产物。参数：
ZIP=<生成的zip包全路径>
FRONTEND_ROOT=<前端工程根目录全路径，如 D:\code\helium-admin-ui>
BACKEND_ROOT=<后端工程根目录全路径，如 D:\code\helium-monolith>
缺参数先问我，不要猜。


工程结构（已验证，勿再探索猜测）：
- 后端是 Maven 多模块：endpoints/admin-api + modules/*（sys-service、tenant-service、file-service 等）
- 前端实际代码在 FRONTEND_ROOT/apps/web-antdv-next/src，根级 src 不是前端目录
- zip 内文件名可能是 GBK 编码：用 Python 按 cp437→gbk 解码文件名解压，勿直接 unzip
- Mapper *.xml 与 Java 同包目录放置（root pom 已 include src/main/java/**/*.xml），参照 modules/sys-service 现状

要求：
1. 先把 zip 解压到独立空目录（不要在工程里直接解压），列出生成文件结构后再移动。
2. 后端（Java/Maven）：
   - *.java 按文件内 package 声明放到对应模块 src/main/java 包目录：
     * 包名含 adminapi 的放 endpoints/admin-api；其余按包名（如 module.marketing）放 modules/<x>-service
   - 若包名对应的模块（如 marketing-service）不存在：新建 modules/<x>-service，
     pom 照抄 modules/sys-service/pom.xml 风格（parent、commons/tenant-contract、helium-starter-db-* 依赖），
     并改 BACKEND_ROOT/pom.xml：加 <module>modules/<x>-service</module> + <x>.version 属性，
     再给 endpoints/admin-api/pom.xml 加该模块依赖（version 用 <x>.version）
   - Mapper *.xml 与 Mapper.java 同目录放置
   - sys_menu.sql 不要自动执行，报告文件位置和执行方式即可
3. 前端（pnpm + Vue3，适配 helium-admin-ui）：
   - api/*.ts 放到 apps/web-antdv-next/src/api/<模块名>/
   - views/* 放到 apps/web-antdv-next/src/views/<模块名>/，保持 index.vue、data.ts、modules/ 结构
   - import 用 #/api/common、#/api/request 别名（与现有 api 一致）
4. 目标文件已存在≥1 个：停下给我看 diff，我确认后才能覆盖；全新文件批量直接复制。
5. 两个工程分别 git add（只 add 不 commit），输出 git status --short 摘要。
6. 汇报：新增/覆盖文件清单、git add 结果、待执行 SQL 路径，
   并提醒开发者：后端需重新编译运行、前端需重新运行 pnpm dev，新接口/新页面才生效。
```

## License
[GPL-3.0](./LICENSE)

## UI 截图
![](.readme_static/homepage.png)
