/**
 * 答案与详细讲解：Maven
 *
 * 目标：深入浅出、具体易懂，让你快速学会用 Maven 管理依赖和构建。
 * 说明：Maven 是构建工具，用注释展示 pom 配置 + Java 模拟依赖解析（可编译运行）。
 */

import java.util.*;

public class Sol45 {

    public static void main(String[] args) {

        // ==================== 练习1：pom.xml 结构 ====================
        System.out.println("========== 练习1 ==========");

        // 一个 pom.xml 的骨架（对照真实文件看）：
        // <project>
        //   <modelVersion>4.0.0</modelVersion>          <!-- 固定 4.0.0 -->
        //   <groupId>com.example</groupId>              <!-- 你是谁（组织）-->
        //   <artifactId>my-app</artifactId>            <!-- 项目名 -->
        //   <version>1.0.0</version>                    <!-- 版本 -->
        //   <packaging>jar</packaging>                  <!-- jar/war/pom -->
        //   <properties>
        //     <maven.compiler.source>17</maven.compiler.source>
        //     <maven.compiler.target>17</maven.compiler.target>
        //     <spring.version>6.1.0</spring.version>    <!-- 版本集中放这 -->
        //   </properties>
        //   <dependencies>
        //     <dependency>
        //       <groupId>org.springframework</groupId>
        //       <artifactId>spring-core</artifactId>
        //       <version>${spring.version}</version>   <!-- 引用上面的版本 -->
        //       <scope>compile</scope>
        //     </dependency>
        //   </dependencies>
        //   <build>
        //     <plugins>
        //       <plugin>...maven-compiler-plugin...</plugin>
        //     </plugins>
        //   </build>
        // </project>
        System.out.println("(pom.xml 骨架见注释)");

        /*
         * 🔑 GAV 坐标：Maven 用三个东西唯一标识一个构件（库）：
         *    groupId  —— 组织（com.example、org.springframework），像"姓"
         *    artifactId —— 项目名（my-app、spring-core），像"名"
         *    version   —— 版本（1.0.0），像"年龄/代号"
         *    三者组合 com.example:my-app:1.0.0 才唯一（单独 artifactId 可能重名）。
         *
         * 类比：GAV 像身份证——groupId 是地区，artifactId 是名字，version 是出生批次。
         *       全网这么多库，靠这三个精确定位"我要哪个"。
         *
         * packaging：打包类型。
         *    jar（默认，普通库）、war（Web 应用部署 Tomcat）、pom（父/聚合模块，不打包只管理）。
         *
         * properties：变量定义，集中管理版本/编码。
         *    ${spring.version} 引用，改一处全更新，避免版本散落各处难统一。
         *
         * 约定优于配置（Maven 核心）：
         *    Maven 约定目录（src/main/java 放代码、src/test/java 放测试、target 放产物）。
         *    不写"源码在哪"，约定默认，减少配置。
         *    想改才配置。
         *
         * ⚠️ 常见误解：
         *    - modelVersion 4.0.0 是固定值（Maven2/3 的格式版本，不是你项目的版本）。
         *    - version 含 SNAPSHOT 是"开发快照版"（随时变），不带的是"发布稳定版"。
         *      生产用 release，开发期用 SNAPSHOT。
         *
         * 💡 Maven 找依赖的顺序：
         *    本地仓库（~/.m2/repository，已下载的缓存）
         *      → 私服（公司 Nexus，代理中央+内部库）
         *      → 中央仓库（Maven Central，公共）
         *    找到就下载到本地，下次直接用本地。
         *
         * 🔑 扩展：BOM（Bill of Materials）
         *    Spring Boot 用 spring-boot-dependencies BOM 管理一整套版本（几百个依赖协调兼容）。
         *    <dependencyManagement>
         *      <dependency>
         *        <groupId>org.springframework.boot</groupId>
         *        <artifactId>spring-boot-dependencies</artifactId>
         *        <version>3.2.0</version>
         *        <type>pom</type><scope>import</scope>
         *      </dependency>
         *    </dependencyManagement>
         *    引入后，依赖不写 version（BOM 统一管），避免版本不兼容。
         *    这是 Spring Boot"开箱即用"的基础。
         *
         * 🔑 扩展：国内加速（镜像）
         *    访问 Maven Central 慢，settings.xml 配阿里云镜像：
         *    <mirror><id>aliyun</id><mirrorOf>central</mirrorOf>
         *      <url>https://maven.aliyun.com/repository/public</url></mirror>
         *    所有 central 请求走阿里云，下载快很多。
         */


        // ==================== 练习2：依赖范围 ====================
        System.out.println("\n========== 练习2 ==========");

        // scope 决定依赖"什么时候能用"+"打不打包"：
        // ┌──────────┬──────┬──────┬──────┬──────┬──────────────────┐
        // │ scope    │ 编译 │ 测试 │ 运行 │ 打包 │ 典型            │
        // ├──────────┼──────┼──────┼──────┼──────┼──────────────────┤
        // │ compile  │  ✅  │  ✅  │  ✅  │  ✅  │ Spring（默认）   │
        // │ test     │  ❌  │  ✅  │  ❌  │  ❌  │ JUnit/Mockito   │
        // │ provided │  ✅  │  ✅  │  ❌  │  ❌  │ Servlet API     │
        // │ runtime  │  ❌  │  ✅  │  ✅  │  ✅  │ JDBC 驱动       │
        // └──────────┴──────┴──────┴──────┴──────┴──────────────────┘
        System.out.println("(scope 对比见注释表格)");

        /*
         * 🔑 scope 一句话：决定依赖在"哪个阶段"出现在 classpath 上。
         *
         * 四种范围怎么记（按"什么时候需要"）：
         *
         * compile（默认）：编译、测试、运行都要，打包进去。
         *    适合核心依赖（Spring、日志门面）——哪都需要。
         *
         * test：只在测试时用（src/test/java），不进主代码、不打包。
         *    适合 JUnit、Mockito——测试才需要，生产不该有。
         *    隔离测试库，避免主代码误用测试框架。
         *
         * provided：编译测试要用，但运行时"别人提供"，不打包。
         *    适合 Servlet API——Tomcat 容器自己带 servlet-api.jar。
         *    为什么不打包？打包进去会跟 Tomcat 的版本冲突（ClassCastException 等）。
         *    所以声明"编译需要，运行时容器给"，不打包避免冲突。
         *    Lombok 也用 provided：编译期生成代码，运行时不需要。
         *
         * runtime：编译不需要，测试运行要，打包。
         *    适合 JDBC 驱动——编译用 java.sql 接口（JDK自带），运行要具体驱动实现。
         *    避免编译期依赖驱动 API（解耦）。
         *
         * 类比：
         *    compile = 随身带（哪都用）
         *    test = 只在教室用（测试专用）
         *    provided = 学校提供（容器给，不用自带）
         *    runtime = 只干活时用（运行时实现）
         *
         * ⚠️ 常见错误：
         *    - JDBC 驱动用 compile：打进包冗余（应 runtime）。
         *    - Servlet API 用 compile：跟容器冲突（应 provided）。
         *    - JUnit 用 compile：主代码污染测试库（应 test）。
         *
         * 💡 scope 还影响传递：
         *    compile 传递 compile；test 不传递；provided/runtime 传同 scope。
         *    理解传递 scope 有助排查"为什么测试有但运行没有"。
         *
         * 🔑 扩展：optional（可选依赖）
         *    <optional>true</optional>：不传给下游。
         *    适合库的可选功能（如某库可选支持 JSON，下游要用才显式声明）。
         *    减少不必要的传递依赖。
         *
         * 🔑 扩展：scope 与打包
         *    war 打包：compile + runtime 进 WEB-INF/lib，test/provided 不进。
         *    所以 scope 配错会导致"本地能跑（测试classpath有），上线缺类（没打包）"。
         *    排查 ClassNotFoundException 先查 scope。
         */


        // ==================== 练习3：传递依赖与冲突 ====================
        System.out.println("\n========== 练习3 ==========");

        // 场景：你依赖 A 和 B，A 依赖 C:1.0，B 依赖 C:2.0，C 版本打架。
        // 依赖图：
        //   你的项目 → A → C:1.0
        //   你的项目 → B → C:2.0
        Map<String, Map<String, String>> graph = new LinkedHashMap<>();
        graph.put("A", mapOf("C", "1.0"));
        graph.put("B", mapOf("C", "2.0"));

        // 模拟 Maven 解析：收集所有版本，按"先声明优先"选
        Map<String, List<String>> allVersions = new TreeMap<>();
        for (Map.Entry<String, Map<String, String>> e : graph.entrySet()) {
            String parent = e.getKey();
            for (Map.Entry<String, String> d : e.getValue().entrySet()) {
                allVersions.computeIfAbsent(d.getKey(), k -> new ArrayList<>())
                           .add(d.getValue() + "(from " + parent + ")");
            }
        }
        System.out.println("C 的所有版本: " + allVersions.get("C") + " ← 冲突！");
        Map<String, String> resolved = resolveConflicts(graph);
        System.out.println("按先声明优先，选 C:" + resolved.get("C"));

        /*
         * 🔑 传递依赖：你依赖 A，A 依赖 C，你就自动有了 C（不用自己声明）。
         *    好处：声明 A 自动拉来所需 C，简化。
         *    坏处：可能引入不需要的、版本打架。
         *
         * 冲突场景：A 要 C:1.0，B 要 C:2.0，用哪个？
         *
         * Maven 冲突解决规则：
         *    1. 最近优先（路径最短）：
         *       你 → C:1.0（直接，路径1）胜过 你 → A → C:2.0（路径2）。
         *       直接依赖优先于传递依赖。
         *    2. 路径一样长：Maven 3 用"先声明者优先"（pom 里谁写前面谁赢）。
         *       上例 A、B 路径都2，A 在前 → 选 A 的 C:1.0。
         *
         * 排查命令：mvn dependency:tree 看完整依赖树（含传递、版本、谁带来的）。
         *
         * 解决冲突三招：
         *    1. exclusions（排除某传递依赖）：
         *       <dependency>B</dependency>
         *         <exclusions>
         *           <exclusion>C</exclusion>   <!-- 排除 B 带来的 C -->
         *         </exclusions>
         *       </dependency>
         *    2. dependencyManagement（强制版本）：
         *       <dependencyManagement>
         *         <dependency>C<version>2.0</version></dependency>
         *       </dependencyManagement>
         *       不管传递哪个版本，C 统一用 2.0。
         *    3. 直接声明（最近优先）：你直接 <dependency>C:2.0</dependency>，路径最短。
         *
         * 类比：传递依赖像"朋友的朋友"——你请 A 吃饭，A 带了 C 来。
         *       两个朋友带的 C 同名但不同人（版本），得定个规则选谁（最近/先到）。
         *
         * ⚠️ 冲突危害（运行时才暴露，难查）：
         *    - 编译过但运行 ClassNotFoundException/NoSuchMethodError：
         *      编译用了某版本（方法在），运行加载了另一版本（方法没了）。
         *    - 排查：dependency:tree 看实际用了哪个版本，对齐。
         *
         * 💡 避免冲突：
         *    - 统一版本（BOM/dependencyManagement）。
         *    - 少用传递，关键依赖显式声明。
         *    - enforcer 插件 CI 强制版本一致（dependencyConvergence 规则）。
         *
         * 🔑 扩展：dependencyManagement vs dependencies
         *    dependencies：实际引入依赖。
         *    dependencyManagement：只管版本（不引入），子模块/依赖时用此版本。
         *    父 pom 用 dependencyManagement 统一版本，子模块只写 GAV（无 version）。
         *    这就是"统一版本管理"的标准做法。
         *
         * 🔑 扩展：依赖安全
         *    依赖可能有已知漏洞（CVE），传递依赖也查。
         *    OWASP dependency-check 扫描依赖漏洞，集成 CI。
         *    定期升级有漏洞的依赖（供应链安全）。
         *
         * 🔑 扩展：许可证
         *    GPL 传染性（衍生代码需 GPL），商业慎用 GPL 依赖。
         *    检查依赖许可证（mvn license:check）。
         */


        // ==================== 练习4：生命周期命令 ====================
        System.out.println("\n========== 练习4 ==========");

        // 常用命令（在项目根目录执行）：
        //   mvn clean              删 target（清理上次构建产物）
        //   mvn compile            编译 src/main/java → target/classes
        //   mvn test               编译 + 跑测试
        //   mvn package            打包成 jar/war（含编译+测试）
        //   mvn install            package + 装到本地仓库（~/.m2，供其他项目依赖）
        //   mvn deploy             发布到远程仓库（私服/中央）
        //   mvn clean package      最常用组合（清理+打包）
        //   mvn dependency:tree    查看依赖树
        System.out.println("(命令见注释)");

        /*
         * 🔑 Maven 三套生命周期（独立）：
         *    clean：pre-clean → clean → post-clean（清理）
         *    default：validate → compile → test → package → install → deploy（构建）
         *    site：生成项目文档
         *
         * 阶段（phase）会自动触发前面的阶段：
         *    mvn package 会先执行 compile、test（前面阶段都跑）。
         *    生命周期有顺序，后面依赖前面。
         *
         * install 和 package 区别（常问）：
         *    package：打包成 jar/war（产物在 target/）。
         *    install：package + 装到本地仓库 ~/.m2。
         *    装后，其他项目能依赖你的库（mvn install 你的库后，别的项目 <dependency> 可用）。
         *    开发公共库时 install 供本地其他项目用。
         *
         * 跳过测试（加速，但 CI 不该跳）：
         *    mvn package -DskipTests：跳过测试执行（仍编译测试代码）。
         *    mvn package -Dmaven.test.skip=true：跳过测试编译+执行。
         *
         * 多线程加速（多模块）：
         *    mvn -T 4 clean install：4 线程并行。
         *    mvn -T 1C：每核1线程。
         *
         * ⚠️ 注意：
         *    - 不 clean 可能用旧 target（脏数据），重要构建先 clean。
         *    - install 装本地，deploy 发远程，用途不同。
         *
         * 类比：生命周期像"流水线"——clean 是清场，compile 是加工，test 是质检，
         *       package 是装箱，install 是入库。命令是启动流水线到某个工位。
         *
         * 💡 Maven 价值：所有项目命令一致（clean/compile/test/package），
         *    跨项目统一，降低学习成本（约定优于配置的体现）。
         *
         * 🔑 扩展：构建产物
         *    jar（普通库）、war（Web 部署 Tomcat）、
         *    fat jar（含依赖，shade/assembly 打包，Spring Boot 可执行 jar）。
         *
         * 🔑 扩展：CI/CD 集成
         *    CI 执行 mvn clean package/test/deploy，产物发布/部署。
         *    构建产物版本化（不可变），回滚=部署旧版本。
         *
         * 🔑 扩展：构建优化
         *    并行构建（-T）、增量构建、本地仓库缓存、私服代理。
         *    大型项目 Maven 慢，Gradle 增量构建更快。
         *
         * 🔑 扩展：跳测试的场景
         *    本地快速构建可跳测试（-DskipTests）。
         *    但 CI 必须跑测试（质量门禁）。
         *    重要发布前必须全量测试。
         */


        // ==================== 练习5：多模块项目 ====================
        System.out.println("\n========== 练习5 ==========");

        // 结构（一个大项目拆成多个模块）：
        //   parent/                         父项目（packaging=pom）
        //   ├── pom.xml                      聚合+继承配置
        //   ├── domain/                      领域模块
        //   │   └── pom.xml
        //   ├── service/                     业务模块（依赖 domain）
        //   │   └── pom.xml
        //   └── web/                         Web 模块（依赖 service）
        //       └── pom.xml

        // 父 pom（聚合 + 统一管理）：
        //   <packaging>pom</packaging>                       父模块不打包，只管理
        //   <modules>
        //     <module>domain</module>
        //     <module>service</module>
        //     <module>web</module>
        //   </modules>
        //   <dependencyManagement>统一版本</dependencyManagement>   子模块用此版本
        //   <build><pluginManagement>统一插件</pluginManagement></build>

        // 子模块（继承父 pom）：
        //   <parent>
        //     <groupId>com.example</groupId>
        //     <artifactId>parent</artifactId>
        //     <version>1.0.0</version>
        //   </parent>
        //   <artifactId>service</artifactId>                 只写 artifactId，GAV 继承父
        //   <dependencies>
        //     <dependency>com.example:domain</dependency>   依赖兄弟模块（无 version，父管理）
        //   </dependencies>
        System.out.println("(多模块结构见注释)");

        /*
         * 🔑 两个概念：聚合 vs 继承（父 pom 通常同时做两件事）：
         *
         * 聚合（modules）：
         *    父 pom 列出子模块，一条命令构建所有。
         *    在 parent 目录 mvn clean install，Maven 自动按依赖顺序构建所有子模块。
         *    （拓扑排序：被依赖的先建，如 domain 先于 service。）
         *
         * 继承（parent）：
         *    子模块继承父 pom 的配置（版本、插件、属性）。
         *    父用 dependencyManagement 统一版本，子模块 dependencies 不写 version。
         *    避免版本散落、冲突（DRY 原则）。
         *
         * 多模块好处：
         *    1. 分层清晰（domain/service/web 分离，职责明确）。
         *    2. 复用（domain 被多模块依赖）。
         *    3. 统一构建（父目录一条命令全建）。
         *    4. 版本统一（dependencyManagement）。
         *    5. 独立测试（每模块单独测）。
         *
         * 模块间依赖（单向，避免循环）：
         *    web → service → domain（上层依赖下层）。
         *    循环依赖（A 依赖 B，B 依赖 A）Maven 报错（架构问题）。
         *
         * 类比：多模块像公司部门——父 pom 是"总部"（统一政策），
         *       子模块是"各部门"（domain/service/web），部门间有上下游依赖，
         *       总部一声令下（mvn install）所有部门一起干活，按依赖顺序。
         *
         * 💡 多模块适合大型项目：分层架构、微服务公共库、多服务共享代码。
         *    微服务通常每服务独立项目，公共代码抽 common 模块发私服。
         *
         * 🔑 扩展：dependencyManagement 实战
         *    父 pom：
         *    <dependencyManagement>
         *      <dependencies>
         *        <dependency>
         *          <groupId>org.springframework</groupId>
         *          <artifactId>spring-core</artifactId>
         *          <version>6.1.0</version>     父管版本
         *        </dependency>
         *      </dependencies>
         *    </dependencyManagement>
         *    子模块：
         *    <dependency>
         *      <groupId>org.springframework</groupId>
         *      <artifactId>spring-core</artifactId>
         *      <!-- 无 version，用父管理的 6.1.0 -->
         *    </dependency>
         *    升级时只改父一处，所有子模块统一。
         *
         * 🔑 扩展：monorepo vs 多仓库
         *    monorepo（单仓库多模块）：跨服务重构方便、统一版本，但仓库大构建慢。
         *    多仓库（每服务独立）：独立简单，但跨服务重构难、版本协调复杂。
         *    Bazel/Turbo 优化 monorepo 增量构建（Google 用）。
         *    微服务常用多仓库或 monorepo 看团队规模。
         *
         * 🔑 扩展：循环依赖
         *    A 依赖 B，B 依赖 A → Maven 报错。
         *    说明架构有问题（职责没分清），需重构（抽公共模块消除循环）。
         *    enforcer 插件可检测循环依赖。
         */


        // ==================== 练习6：综合 - 依赖解析模拟 ====================
        System.out.println("\n========== 练习6 ==========");

        // 模拟 Maven 解析依赖图，找冲突，选版本
        // 依赖图：项目 → A → C:1.0；项目 → B → C:2.0, E:1.0；A → D:1.0
        Map<String, Map<String, String>> fullGraph = new LinkedHashMap<>();
        fullGraph.put("项目", mapOf("A", "1.0", "B", "2.0"));   // 直接依赖
        fullGraph.put("A", mapOf("C", "1.0", "D", "1.0"));       // A 的传递依赖
        fullGraph.put("B", mapOf("C", "2.0", "E", "1.0"));       // B 的传递依赖

        Map<String, List<String>> versions = new TreeMap<>();
        Set<String> visited = new HashSet<>();
        collectVersions(fullGraph, "项目", versions, visited);

        System.out.println("完整依赖版本:");
        versions.forEach((dep, vers) -> {
            String mark = vers.size() > 1 ? " ← 冲突!" : "";
            System.out.println("  " + dep + ": " + vers + mark);
        });

        Map<String, String> selected = selectVersions(versions);
        System.out.println("最终选择（先声明优先）: " + selected);

        /*
         * 🔑 这个练习模拟 Maven 依赖解析的核心过程：
         *
         * Maven 解析流程：
         *    1. 从项目直接依赖开始（A、B）。
         *    2. DFS 遍历依赖图，收集所有依赖（含传递）的版本。
         *    3. 检测冲突：同一依赖多个版本。
         *    4. 按规则选版本（最近优先/先声明）。
         *    5. 下载到本地仓库，构建 classpath。
         *
         * 本例：
         *    项目 → A → C:1.0, D:1.0
         *    项目 → B → C:2.0, E:1.0
         *    C 有两个版本 → 冲突。
         *    A 在 B 前（直接依赖顺序）→ 选 C:1.0（先声明优先）。
         *
         * 类比：依赖解析像"家谱调查"——从你（项目）出发，顺藤摸瓜（DFS）找所有亲戚（依赖），
         *       发现两个同名亲戚（C 版本冲突），按家规（最近/先到）选一个。
         *
         * 💡 理解这个原理，你就能：
         *    - 用 dependency:tree 排查任何依赖问题。
         *    - 理解 dependencyManagement 为什么能强制版本（覆盖解析规则）。
         *    - 设计依赖（少传递、optional 减少冲突面）。
         *
         * ⚠️ 注意：
         *    - 循环依赖报错（A→B→A）。
         *    - 大依赖图解析慢（Maven 缓存解析结果）。
         *    - 版本冲突常运行时才暴露（ClassNotFound），所以要 dependency:tree 提前查。
         *
         * 🔑 扩展：Gradle 依赖解析
         *    类似 DAG 解析，但默认取"最高版本"（与 Maven 先声明不同）。
         *    可配严格版本/强制版本。
         *    增量解析更快（Gradle 比 Maven 快的原因之一）。
         *
         * 🔑 扩展：Bazel
         *    Google 的多语言构建工具，显式依赖（不自动传递）。
         *    严格、可重现、快，适合超大 monorepo。
         *    但学习成本高，国内少用。
         *
         * 🔑 扩展：可重现构建
         *    锁定依赖版本（相同 pom → 相同依赖图 → 相同产物）。
         *    安全审计要求（供应链可追溯）。
         *    enforcer + 锁文件保证一致。
         *
         * 🔑 总结 Maven 核心（一图记忆）：
         *   pom.xml 声明（GAV + 依赖 + scope）
         *      → Maven 解析依赖图（传递 + 冲突解决）
         *      → 下载到本地仓库
         *      → 生命周期构建（compile/test/package/install）
         *      → 产物（jar/war）
         *   约定优于配置（目录/命令统一）
         *   多模块：聚合（一起建）+ 继承（统一配置）
         *
         * 至此 Maven 核心讲完。
         * 记住：Maven = 依赖管理（自动下载+冲突解决）+ 构建生命周期（统一命令）。
         * 下节课 Gradle（DSL 更灵活，构建更快）。
         *
         * 注意：扩展为深度参考，掌握核心
         * （GAV/scope/传递冲突/dependencyManagement/多模块/生命周期命令）即可。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ============ 练习3 resolveConflicts（先声明优先）============
    static Map<String, String> resolveConflicts(Map<String, Map<String, String>> graph) {
        Map<String, String> result = new TreeMap<>();
        for (Map<String, String> deps : graph.values()) {
            for (Map.Entry<String, String> d : deps.entrySet()) {
                result.putIfAbsent(d.getKey(), d.getValue());   // 先到先得
            }
        }
        return result;
    }

    // ============ 练习6 collectVersions（DFS 收集所有版本）============
    static void collectVersions(Map<String, Map<String, String>> graph, String node,
                                  Map<String, List<String>> allVersions, Set<String> visited) {
        if (visited.contains(node)) return;
        visited.add(node);
        Map<String, String> deps = graph.get(node);
        if (deps == null) return;
        for (Map.Entry<String, String> e : deps.entrySet()) {
            String dep = e.getKey(), ver = e.getValue();
            allVersions.computeIfAbsent(dep, k -> new ArrayList<>())
                       .add(ver + "(from " + node + ")");
            collectVersions(graph, dep, allVersions, visited);   // 递归传递
        }
    }

    static Map<String, String> selectVersions(Map<String, List<String>> allVersions) {
        Map<String, String> selected = new TreeMap<>();
        for (Map.Entry<String, List<String>> e : allVersions.entrySet()) {
            selected.put(e.getKey(), e.getValue().get(0).split(" ")[0]);   // 取第一个（先声明）
        }
        return selected;
    }

    static Map<String, String> mapOf(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }
}
