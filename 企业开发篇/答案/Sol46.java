/**
 * 答案与详细讲解：Gradle
 *
 * 目标：深入浅出、具体易懂，让你快速看懂 Gradle 配置、理解它比 Maven 强在哪。
 * 说明：Gradle 是构建工具，用注释展示 build.gradle + Java 模拟 Task 依赖图执行。
 */

import java.util.*;

public class Sol46 {

    public static void main(String[] args) {

        // ==================== 练习1：build.gradle 结构 ====================
        System.out.println("========== 练习1 ==========");

        // build.gradle（Groovy DSL）骨架，对照 Maven pom 看：
        // plugins {
        //     id 'java'                                    Java 项目插件
        //     id 'org.springframework.boot' version '3.2.0'
        // }
        // group = 'com.example'                           = Maven groupId
        // version = '1.0.0'                              = Maven version
        // repositories {
        //     mavenCentral()                              中央仓库
        //     maven { url 'https://maven.aliyun.com/repository/public' }   阿里云镜像
        // }
        // dependencies {
        //     implementation 'org.springframework:spring-core:6.1.0'
        //     testImplementation 'junit:junit:4.13.2'
        // }
        System.out.println("(build.gradle 骨架见注释)");

        /*
         * 🔑 对比 Maven，Gradle 简洁在哪：
         *
         * Maven（XML，啰嗦）：
         *    <dependency>
         *      <groupId>org.springframework</groupId>
         *      <artifactId>spring-core</artifactId>
         *      <version>6.1.0</version>
         *    </dependency>
         *    5 层标签，4 行，全是样板。
         *
         * Gradle（一行）：
         *    implementation 'org.springframework:spring-core:6.1.0'
         *    一个字符串 "组:名:版本" 搞定。
         *
         * 类比：Maven 像"填表格"（每项一个框，啰嗦但严谨），
         *       Gradle 像"写代码"（一行搞定，还能加逻辑）。
         *
         * Gradle 能写逻辑（XML 不能）：
         *    // 只在开发环境加 H2
         *    if (project.hasProperty('dev')) {
         *        dependencies { runtimeOnly 'com.h2database:h2' }
         *    }
         *    XML 难表达这种条件逻辑。
         *
         * 🔑 build.gradle 关键部分：
         *    plugins：声明插件（java 提供 Java 构建任务，spring-boot 提供打包等）。
         *    group/version：项目坐标（对应 Maven GAV）。
         *    repositories：去哪下载依赖（mavenCentral 中央、maven{} 私服/镜像）。
         *    dependencies：项目依赖（scope 是方法名，简洁）。
         *
         * ⚠️ 注意：
         *    - Gradle 不需 packaging 配置（自动按插件，java 插件产 jar，war 插件产 war）。
         *    - 约定目录同 Maven（src/main/java、src/test/java）。
         *    - settings.gradle（多模块配置，列子项目）。
         *
         * 💡 Gradle 用 Groovy/Kotlin DSL，配置即代码，灵活且简洁。
         *    Android 项目默认 Gradle（构建快、灵活）。
         *
         * 🔑 扩展：Kotlin DSL
         *    build.gradle.kts（Kotlin 写配置）：
         *    - 类型安全（编译期检查，IDE 补全好）
         *    - 比 Groovy 啰嗦但更可靠
         *    - 新项目推荐 Kotlin DSL
         *    Groovy DSL 灵活但无类型检查，Kotlin DSL 更现代。
         *
         * 🔑 扩展：版本目录（Version Catalog）
         *    Gradle 7+ 用 libs.versions.toml 集中管理版本：
         *    [versions] spring = "6.1.0"
         *    [libraries] spring-core = { module = "org.springframework:spring-core", version.ref = "spring" }
         *    build.gradle: implementation libs.spring.core
         *    类似 Maven properties + dependencyManagement，集中版本。
         */


        // ==================== 练习2：依赖 scope ====================
        System.out.println("\n========== 练习2 ==========");

        // Gradle scope 对应 Maven：
        // ┌──────────────────────┬───────────┬────────────────────────────┐
        // │ Gradle               │ Maven     │ 说明                       │
        // ├──────────────────────┼───────────┼────────────────────────────┤
        // │ implementation        │ compile   │ 编译+运行（默认，不传递）  │
        // │ api                  │ compile   │ 编译+运行（传递给下游）    │
        // │ testImplementation   │ test      │ 仅测试                     │
        // │ compileOnly          │ provided  │ 编译要，运行不打包         │
        // │ runtimeOnly          │ runtime   │ 运行时才要                 │
        // └──────────────────────┴───────────┴────────────────────────────┘
        System.out.println("(scope 对比见注释)");

        /*
         * 🔑 implementation vs api（Gradle 特有，重要区别）：
         *
         * implementation：依赖不传递给下游。
         *    你的库 A 用 implementation 依赖 X。
         *    项目 B 依赖你的库 A，B 看不到 X（X 是 A 的内部实现细节）。
         *    好处：A 换 X 实现不影响 B（B 不依赖 X），减少耦合。
         *
         * api：依赖传递给下游。
         *    你的库 A 用 api 依赖 X（X 是 A 的 API 一部分，B 用 A 时会用到 X 的类型）。
         *    项目 B 依赖 A，B 也能用 X（X 传递给 B）。
         *    场景：A 的方法签名用了 X 的类型，B 调用时需要 X。
         *
         * 类比：
         *    implementation = 你的私人物品（自己用，别人来你家看不到）
         *    api = 你公开的物品（别人来你家能用，因为你借出去了）
         *
         * 库开发为什么优先 implementation？
         *    1. 减少下游可见的依赖（封装内部实现）。
         *    2. 换实现不影响下游（改 implementation 不破坏 B）。
         *    3. 加速下游编译（X 变了不触发 B 重编译，因为 B 不直接依赖 X）。
         *    只在"API 类型暴露给下游"时才用 api。
         *
         * Maven 没这个区分（compile 既编译又传递），Gradle 更精细。
         *
         * 🔑 其他 scope：
         *    testImplementation：测试专用（JUnit/Mockito），不进主代码不打包。
         *    compileOnly：编译需要，运行时容器/环境提供（Servlet API、Lombok），不打包。
         *    runtimeOnly：编译不需要，运行时要（JDBC 驱动），打包。
         *    （语义同 Maven，名字不同。）
         *
         * ⚠️ 常见错误：
         *    - 用 api 当 implementation（过度暴露，下游耦合）。
         *    - 库开发用 compile（Gradle 已废弃 compile，用 implementation/api 替代）。
         *
         * 💡 规则：默认 implementation，仅在"下游会用到该依赖的类型"时才 api。
         *    这是 Gradle 比 Maven 更好的依赖管理（封装性）。
         *
         * 🔑 扩展：依赖隔离（Configuration）
         *    Gradle 可自定义配置（如 shadow 用于打 fat jar）。
         *    implementation/testImplementation 是内置配置。
         *    灵活度高于 Maven 的固定 scope。
         *
         * 🔑 扩展：BOM 导入
         *    implementation platform('org.springframework.boot:spring-boot-dependencies:3.2.0')
         *    导入 BOM 后依赖不写版本（BOM 管理）。
         *    同 Maven 的 import BOM。
         */


        // ==================== 练习3：Task 定义与依赖 ====================
        System.out.println("\n========== 练习3 ==========");

        // Task 定义：
        // task hello {
        //     doLast {
        //         println 'Hello Gradle'
        //     }
        // }
        // 执行：./gradlew hello
        //
        // Task 依赖：
        // task build {
        //     dependsOn 'compileJava', 'test'    先执行 compileJava 和 test
        //     doLast { println '构建完成' }
        // }
        // 执行 build 时，先跑 compileJava、test，再跑 build 的 doLast。
        //
        // doFirst/doLast：
        // task myTask {
        //     doFirst { println '最先执行' }      在任务动作前加
        //     doLast { println '最后执行' }       在任务动作后加
        // }
        System.out.println("(Task 定义见注释)");

        /*
         * 🔑 Task 是 Gradle 的执行单元，一切构建都是 Task。
         *
         * Task 组成：
         *    动作（doFirst/doLast）：实际执行的代码。
         *    依赖（dependsOn）：声明要先跑哪些 Task。
         *    输入/输出（用于增量判断）。
         *
         * Task 怎么决定执行顺序？
         *    Gradle 把所有 Task 组织成「有向无环图（DAG）」：
         *    - dependsOn 声明边（A dependsOn B → B 先执行）。
         *    - Gradle 拓扑排序，确定执行顺序（被依赖的先跑）。
         *    - 按序执行 Task 的动作。
         *    循环依赖（A→B→A）报错。
         *
         * 类比：Task 像"流水线工位"，dependsOn 是"工位顺序"——
         *       组装（build）工位依赖零件加工（compileJava）和质检（test）工位，
         *       必须先加工零件、质检通过，才能组装。Gradle 按依赖排好顺序自动跑。
         *
         * doFirst vs doLast：
         *    doLast：Task 动作之后执行（最常用，如"构建完成后通知"）。
         *    doFirst：Task 动作之前执行（如"构建前清理"）。
         *    一个 Task 可有多个 doFirst/doLast（按添加顺序执行）。
         *
         * 内置 Task（java 插件提供）：
         *    compileJava：编译 src/main/java
         *    test：跑测试
         *    jar：打包
         *    build：组合（依赖 compileJava、test、jar 等）
         *    clean：清理 build 目录
         *    ./gradlew build 会触发整个依赖链。
         *
         * 🔑 扩展：Task 类型
         *    task copyDocs(type: Copy) {
         *        from 'src/docs'; into 'build/docs'
         *    }
         *    Copy 是内置类型，提供文件复制功能。
         *    其他：Jar/Zip/Exec（执行命令）/JavaExec（运行 Java）等。
         *    复用内置类型少写代码。
         *
         * 🔑 扩展：自定义 Task
         *    class MyTask extends DefaultTask {
         *        @TaskAction
         *        void doSomething() { ... }
         *    }
         *    task myTask(type: MyTask)
         *    复杂逻辑封装成自定义 Task 类，可复用、可配置。
         *
         * 🔑 扩展：Task 配置避坑
         *    配置阶段（执行 build.gradle）会执行所有 Task 的配置块（非 doLast）。
         *    重逻辑（读文件、网络）别放配置块，放 doLast（执行阶段）。
         *    否则每次 ./gradlew 都跑配置，慢。
         *
         * 🔑 扩展：生命周期 Hook
         *    afterEvaluate { }：配置完成后
         *    tasks.named('build') { dependsOn 'myTask' }：动态加依赖
         *    Gradle 生命周期：初始化→配置→执行。
         *
         * 🔑 扩展：多项目构建
         *    settings.gradle: include 'sub1', 'sub2'
         *    子项目间依赖：implementation project(':sub1')
         *    同 Maven 多模块，但 Gradle 配置更简洁。
         *
         * 🔑 扩展：Gradle Wrapper
         *    ./gradlew（wrapper 脚本）用项目指定的 Gradle 版本。
         *    不依赖机器装的 Gradle，保证团队/CI 版本一致。
         *    gradle wrapper 命令生成 wrapper 文件。
         *    必须提交 wrapper 到 git。
         *
         * 🔑 扩展：常用命令
         *    ./gradlew build：构建（编译+测试+打包）
         *    ./gradlew test：跑测试
         *    ./gradlew clean：清理
         *    ./gradlew tasks：列出所有 Task
         *    ./gradlew dependencies：查看依赖树
         *    ./gradlew build --scan：构建分析报告
         *
         * 🔑 扩展：Gradle daemon
         *    Gradle daemon 后台进程，复用 JVM 加速后续构建。
         *    首次慢（启动 daemon），后续快。
         *    CI 可禁用 daemon（--no-daemon，每次新进程）。
         *
         * 🔑 扩展：构建扫描（build scan）
         *    ./gradlew build --scan 生成构建分析报告（哪些 Task 慢、依赖解析等）。
         *    优化构建速度利器。
         */


        // ==================== 练习4：增量构建原理 ====================
        System.out.println("\n========== 练习4 ==========");

        // Gradle 增量构建：
        // 每个 Task 声明输入和输出：
        //   compileJava {
        //       inputs.dir 'src/main/java'          输入：源码目录
        //       outputs.dir 'build/classes'         输出：编译产物
        //   }
        // 执行时检查：
        //   - 输入没变（文件内容 hash 没变）+ 输出存在 → UP-TO-DATE，跳过！
        //   - 输入变了 → 重跑该 Task。
        System.out.println("(增量构建原理见注释)");

        /*
         * 🔑 为什么 Gradle 比 Maven 快？核心是增量构建。
         *
         * Maven：每次全量
         *    mvn compile：重新编译所有 .java（不管改没改）。
         *    改了1个文件，编译全部，浪费。
         *
         * Gradle：增量
         *    追踪每个 Task 的输入（源文件）和输出（产物）。
         *    用 hash/时间戳判断输入是否变。
         *    输入没变 + 输出在 → 标记 UP-TO-DATE，跳过该 Task。
         *    输入变了 → 只重跑该 Task（及依赖它的）。
         *    改了1个文件，只重编译相关，快。
         *
         * 类比：Maven 像"每次都全部重做一遍菜"（不管剩菜），
         *       Gradle 像"检查食材有没有变，没变就用上次做好的"（聪明复用）。
         *
         * 编译器增量（Gradle 4+）：
         *    不只 Task 级增量，连编译器内部也增量（只编译变化的类及其依赖类）。
         *    改 A.java，只编译 A 和依赖 A 的类，不编译无关的。
         *
         * 构建缓存（Gradle 4+）：
         *    跨项目/跨机器缓存 Task 结果（相同输入直接复用输出）。
         *    CI 上效果明显（不同分支相同代码命中缓存）。
         *    ./gradlew build --build-cache 开启。
         *
         * 配置缓存（Gradle 6+）：
         *    缓存配置阶段结果（任务图），下次跳过配置。
         *    配置阶段（执行 build.gradle）也耗时，缓存加速。
         *
         * ⚠️ 增量构建的前提：
         *    - Task 正确声明输入输出（没声明的 Task 无法增量）。
         *    - 输出可复现（相同输入产生相同输出）。
         *    - 避免在 Task 里读未声明的输入（破坏增量）。
         *
         * 💡 Gradle 快的原因组合：
         *    1. 增量构建（只重跑变化的）
         *    2. 编译器增量（类级增量）
         *    3. 构建缓存（跨项目复用）
         *    4. 配置缓存（跳过配置阶段）
         *    5. daemon（复用 JVM）
         *    大型项目 Gradle 比 Maven 快几倍。
         *
         * 🔑 扩展：增量构建陷阱
         *    - Task 未声明输入输出 → 无法增量（每次都跑）。
         *    - Task 有副作用（如写日志到输出目录）→ 破坏增量（输出变，总重跑）。
         *    - 输入输出声明要精确（过宽总重跑，过窄漏构建）。
         *
         * 🔑 扩展：Maven 增量构建
         *    Maven 3+ 有部分增量（compiler 插件 staleness 检查），但弱于 Gradle。
         *    Maven 4 改进增量构建，但 Gradle 仍领先。
         *
         * 🔑 扩展：构建缓存 vs 构建加速
         *    构建缓存（跨机器复用输出）：CI 场景强。
         *    增量构建（本机只跑变化的）：开发场景强。
         *    两者结合最快。
         *
         * 🔑 扩展：为什么大项目选 Gradle
         *    大项目构建慢（Maven 全量几分钟），影响开发效率。
         *    Gradle 增量+缓存把构建从分钟级降到秒级。
         *    Android 项目代码量大，Gradle 是默认选择。
         *
         * 🔑 扩展：构建优化技巧
         *    - 正确声明输入输出（增量生效）
         *    - 开启构建缓存（--build-cache）
         *    - 开启配置缓存（org.gradle.configuration-cache=true）
         *    - 用 daemon（默认开启）
         *    - 并行构建（org.gradle.parallel=true，多模块）
         *    - 用 build scan 分析瓶颈
         *
         * 🔑 扩展：Bazel（Google）
         *    比 Gradle 更严格的增量构建（显式依赖，不自动传递）。
         *    超大 monorepo（Google 内部）构建快。
         *    但学习成本高，国内少用。
         *    Gradle 增量理念来自 Bazel。
         *
         * 🔑 扩展：可重现构建
         *    相同输入→相同输出（hash 一致）。
         *    构建缓存要求可重现（否则缓存命中错）。
         *    避免在构建中用时间戳/随机数（破坏可重现）。
         *
         * 🔑 扩展：原生镜像与构建
         *    GraalVM 原生镜像构建慢（AOT 分析）。
         *    Gradle 增量加速原生镜像构建分析。
         *    Spring Boot AOT + Gradle 原生镜像支持。
         *
         * 🔑 扩展：构建与 CI
         *    CI 构建慢影响流水线。
         *    构建缓存（跨 job 复用）+ 增量加速 CI。
         *    Gradle 企业版提供共享构建缓存。
         *
         * 🔑 扩展：构建监控
         *    build scan 分析构建时间（哪些 Task 慢）。
         *    监控构建趋势（变慢预警）。
         *    优化瓶颈 Task。
         *
         * 🔑 扩展：构建与开发体验
         *    构建快→开发循环快→生产力高。
         *    增量构建是 Gradle 核心卖点。
         *    IDE 集成（IntelliJ 增量编译更快）。
         *
         * 🔑 扩展：增量构建与测试
         *    只跑受影响的测试（依赖变化的测试）。
         *    Gradle 测试过滤加速。
         *    大项目测试全跑慢，增量测试关键。
         *
         * 🔑 扩展：增量与持续构建
         *    ./gradlew build --continuous：监听文件变化自动重建。
         *    开发时边改边构建，及时反馈。
         *
         * 🔑 扩展：增量构建与可靠性
         *    增量可能漏构建（输入输出声明不准）。
         *    怀疑问题时 ./gradlew clean build 全量验证。
         *    正确声明输入输出是增量可靠的基础。
         *
         * 🔑 扩展：增量与多模块
         *    多模块增量：只重建变化的模块及依赖它的。
         *    改 service 模块，web 模块重编译，domain 不动。
         *    Maven 多模块增量弱（全量）。
         *
         * 🔑 扩展：增量与依赖
         *    依赖变了，使用它的模块重编译。
         *    Gradle 追踪类级依赖（API/ABI 变化）。
         *    implementation 的依赖变化不触发下游重编译（封装性+加速）。
         *
         * 🔑 扩展：增量与清理
         *    clean 清空 build 目录，下次全量重建。
         *    增量失效时 clean 一下。
         *    CI 通常 clean build（保证干净）。
         *
         * 🔑 扩展：增量与磁盘
         *    增量构建需存中间状态（.gradle 目录）。
         *    占磁盘，但加速构建值得。
         *    CI 清理时注意保留缓存。
         *
         * 🔑 扩展：增量与内存
         *    daemon 占内存（常驻 JVM）。
         *    增量数据占内存。
         *    多项目时可能内存紧张，调 daemon jvmargs。
         *
         * 🔑 扩展：增量与并发
         *    多 Task 并行执行（无依赖关系的）。
         *    org.gradle.parallel=true 开启。
         *    多核加速。
         *
         * 🔑 扩展：增量与分布式
         *    分布式构建缓存（多机器共享）。
         *    Gradle 企业版特性。
         *    团队/CI 共享构建结果。
         *
         * 🔑 扩展：增量与未来
         *    增量构建是构建工具核心能力。
         *    Gradle 持续优化（配置缓存、编译器增量）。
         *    Bazel 推动更严格增量。
         *
         * 至此增量构建讲完，下节依赖冲突。
         *
         * 注意：扩展为深度参考，掌握核心
         * （输入输出追踪+UP-TO-DATE+构建缓存）即可。
         */


        // ==================== 练习5：依赖冲突 ====================
        System.out.println("\n========== 练习5 ==========");

        // Gradle 默认取最高版本（与 Maven 先声明不同）：
        //   项目 → A → C:1.0
        //   项目 → B → C:2.0
        //   Gradle 选 C:2.0（最高版本），不管谁先声明。
        //
        // 强制版本：
        //   dependencies {
        //       implementation('C') { version { strictly '1.0' } }   强制 1.0
        //       // 或
        //       configurations.all { resolutionStrategy.force 'C:1.0' }
        //   }
        System.out.println("(依赖冲突见注释)");

        /*
         * 🔑 Gradle 依赖冲突默认规则：取最高版本。
         *
         * 对比 Maven：
         *    Maven：先声明优先（或最近优先）。
         *    Gradle：最高版本优先。
         *
         * 为什么 Gradle 选最高版本？
         *    假设最高版本兼容低版本（向后兼容），用最新版减少 bug。
         *    但这不总是对（高版本可能移除 API），需强制。
         *
         * 类比：Maven 像"先来后到"（谁先声明用谁），
         *       Gradle 像"选最新版"（默认最新，除非强制）。
         *
         * 强制版本（resolutionStrategy.force / strictly）：
         *    强制用某版本，覆盖默认规则。
         *    适合：已知某版本必须用（如 bug 修复版、不兼容高版本）。
         *
         * 🔑 扩展：依赖约束（constraints）
         *    dependencies {
         *        constraints { implementation('C:1.0') {} }   约束版本
         *    }
         *    约束：该依赖被引入时用此版本（不主动引入）。
         *    比 force 更语义化（只约束，不强制引入）。
         *
         * 🔑 扩展：依赖锁定（lock）
         *    gradle dependencies --write-locks 生成锁文件（锁定所有版本）。
         *    可重现构建（相同锁文件相同依赖）。
         *    类似 npm package-lock。
         *
         * 🔑 扩展：BOM 导入
         *    implementation platform('spring-boot-dependencies:3.2.0')
         *    导入 BOM 统一版本，依赖不写版本。
         *    同 Maven BOM。
         *
         * 🔑 扩展：依赖图分析
         *    ./gradlew dependencies：查看依赖树。
         *    ./gradlew dependencyInsight --dependency C：看某依赖来源。
         *    排查冲突用。
         *
         * 🔑 扩展：依赖替换
         *    configurations.all {
         *        resolutionStrategy.dependencySubstitution {
         *            substitute module('old:lib') using module('new:lib:1.0')
         *        }
         *    }
         *    替换废弃依赖为新版。
         *
         * 🔑 扩展：排除依赖
         *    implementation('A:1.0') { exclude group: 'C' }
         *    排除传递依赖 C。
         *    同 Maven exclusions。
         *
         * 🔑 扩展：可选依赖
         *    implementation('lib') { optional = true }
         *    不传递给下游。
         *    同 Maven optional。
         *
         * 🔑 扩展：依赖与多项目
         *    子项目间依赖：implementation project(':other')
         *    版本协调（BOM/约束）。
         *    同 Maven 多模块。
         *
         * 🔑 扩展：依赖与安全
         *    依赖扫描漏洞（OWASP dependency-check Gradle 插件）。
         *    定期升级有漏洞依赖。
         *    供应链安全。
         *
         * 🔑 扩展：依赖与许可证
         *    检查依赖许可证（GPL 风险）。
         *    license-report 插件生成许可证报告。
         *
         * 🔑 扩展：依赖与镜像
         *    repositories { maven { url '阿里云' } } 加速下载。
         *    同 Maven 镜像。
         *
         * 🔑 扩展：依赖与私服
         *    repositories { maven { url '公司 Nexus' } }
         *    内部依赖发私服。
         *    同 Maven 私服。
         *
         * 🔑 扩展：依赖与缓存
         *    Gradle 缓存依赖（~/.gradle/caches）。
         *    离线模式（--offline）。
         *    同 Maven 本地仓库。
         *
         * 🔑 扩展：依赖与并行下载
         *    Gradle 并行下载依赖（快）。
         *    org.gradle.parallel=true。
         *
         * 🔑 扩展：依赖与元数据
         *    Gradle 用 .module 元数据（比 pom 更丰富）。
         *    支持依赖变体（variants，按平台/JVM 版本选）。
         *    比 Maven 更灵活。
         *
         * 🔑 扩展：依赖变体（variants）
         *    Gradle 7+ 依赖变体：同一库不同变体（如 jdk8/jdk11 版本）。
         *    按运行环境选合适变体。
         *    比 Maven 单一依赖更精细。
         *
         * 🔑 扩展：依赖与原生镜像
         *    原生镜像需反射配置。
         *    Gradle 原生镜像插件自动生成元数据。
         *    依赖反射分析。
         *
         * 🔑 扩展：依赖与版本目录
         *    libs.versions.toml 集中版本。
         *    implementation libs.spring.core。
         *    类型安全引用（编译期检查）。
         *
         * 🔑 扩展：依赖与未来
         *    Gradle 依赖管理持续演进（变体、版本目录）。
         *    比 Maven 更现代（但生态 Maven 更成熟）。
         *
         * 至此依赖冲突讲完，下节综合 Task 图。
         *
         * 注意：扩展为深度参考，掌握核心
         * （最高版本默认/强制版本/排除/查看依赖树）即可。
         */


        // ==================== 练习6：综合 - Task 依赖图执行 ====================
        System.out.println("\n========== 练习6 ==========");

        // 模拟 Gradle 按 DAG 执行 Task（拓扑排序）
        // 依赖关系：build ← test ← compileJava ← processResources
        // processResources ← clean（假设 clean 是最早）
        Map<String, List<String>> taskDeps = new LinkedHashMap<>();
        taskDeps.put("processResources", new ArrayList<>());               // 无依赖
        taskDeps.put("compileJava", List.of("processResources"));          // 依赖 processResources
        taskDeps.put("test", List.of("compileJava"));                      // 依赖 compileJava
        taskDeps.put("build", List.of("test"));                            // 依赖 test

        List<String> order = topologicalSort(taskDeps);
        System.out.println("执行顺序: " + order);

        // 模拟增量：compileJava 输入没变，UP-TO-DATE 跳过
        Set<String> upToDate = Set.of("compileJava");   // 假设 compileJava 没变化
        System.out.println("增量执行:");
        for (String task : order) {
            if (upToDate.contains(task)) {
                System.out.println("  " + task + ": UP-TO-DATE（跳过）");
            } else {
                System.out.println("  " + task + ": 执行");
            }
        }

        /*
         * 🔑 这个练习模拟 Gradle 核心：把 Task 组成 DAG，拓扑排序后执行。
         *
         * 为什么 Task 要组成 DAG（有向无环图）？
         *    1. 表达依赖：dependsOn 声明边，A dependsOn B → B 先执行。
         *    2. 拓扑排序：确定执行顺序（被依赖的先跑）。
         *    3. 检测循环：A→B→A 报错（DAG 不能有环）。
         *    4. 并行优化：无依赖关系的 Task 可并行。
         *
         * 增量执行：
         *    执行 Task 前检查输入输出。
         *    输入没变 → UP-TO-DATE 跳过（如本例 compileJava）。
         *    输入变了 → 执行。
         *    跳过的 Task 的下游也检查（可能也 UP-TO-DATE）。
         *
         * 类比：DAG 像"施工图纸"——哪些工位先做、哪些后做、哪些可并行，
         *       拓扑排序排出施工顺序，增量是"检查上次做的是否还能用，能用就跳过"。
         *
         * 💡 理解 DAG 后你能：
         *    - 看懂 ./gradlew build 触发哪些 Task（依赖链）。
         *    - 理解增量构建（UP-TO-DATE 跳过）。
         *    - 理解并行构建（无依赖 Task 并行）。
         *    - 自定义 Task 时正确声明 dependsOn。
         *
         * 🔑 扩展：Task 并行
         *    无依赖关系的 Task 可并行执行（org.gradle.parallel=true）。
         *    如 processResources 和 compileJava 无依赖可并行。
         *    多核加速。
         *
         * 🔑 扩展：Task 输入输出与增量
         *    Task 声明 inputs.dir / outputs.dir。
         *    Gradle hash 输入，对比上次。
         *    没变 → UP-TO-DATE。
         *    本例 compileJava 假设没变跳过。
         *
         * 🔑 扩展：Task 排除
         *    ./gradlew build -x test：排除 test Task。
         *    跳过某 Task（如快速构建跳测试）。
         *
         * 🔑 扩展：Task 继续
         *    ./gradlew build --continue：失败继续跑其他 Task。
         *    默认遇错即停，--continue 收集所有错误。
         *
         * 🔑 扩展：Task 超时
         *    task myTask { timeout = Duration.ofMinutes(10) }
         *    超时中断，避免卡住。
         *
         * 🔑 扩展：Task 重试
         *    Gradle 8+ Task 自动重试（可配）。
         *    不稳定 Task（如网络）重试。
         *
         * 🔑 扩展：Task 与插件
         *    插件提供 Task（java 插件提供 compileJava/test/jar 等）。
         *    apply plugin: 'java' 引入一组 Task。
         *    自定义插件提供项目专属 Task。
         *
         * 🔑 扩展：Task 与生命周期
         *    Gradle 生命周期：初始化→配置→执行。
         *    配置阶段构建 Task DAG。
         *    执行阶段按 DAG 顺序跑 Task 动作。
         *
         * 🔑 扩展：Task 与构建缓存
         *    Task 结果可缓存（跨项目复用）。
         *    相同输入→命中缓存→直接用输出（不执行）。
         *    比 UP-TO-DATE 更强（跨机器）。
         *
         * 🔑 扩展：Task 与配置缓存
         *    配置阶段结果缓存（任务图）。
         *    下次跳过配置阶段（直接执行）。
         *    加速启动。
         *
         * 🔑 扩展：Task 与 daemon
         *    daemon 复用 JVM，Task 在 daemon 内执行。
         *    避免每次启动 JVM，加速。
         *
         * 🔑 扩展：Task 与监控
         *    build scan 看 Task 耗时。
         *    慢 Task 优化。
         *    构建趋势分析。
         *
         * 🔑 扩展：Task 与 CI
         *    CI 跑 build Task，产物发布。
         *    构建缓存加速 CI。
         *    Task 失败 CI 失败。
         *
         * 🔑 扩展：Task 与多项目
         *    多项目 Task：./gradlew :sub1:build。
         *    跨项目依赖：project(':sub1') 依赖关系。
         *    聚合 Task：一次跑所有子项目。
         *
         * 🔑 扩展：Task 与自定义
         *    自定义 Task 类（DefaultTask 子类）。
         *    @TaskAction 标记执行方法。
         *    可配置属性（输入输出）。
         *    复用复杂逻辑。
         *
         * 🔑 扩展：Task 与规则
         *    tasks.named('build') { dependsOn 'myTask' }。
         *    动态配置 Task（在配置阶段）。
         *    灵活定制构建。
         *
         * 🔑 扩展：Task 与组合
         *    Task 可组合（dependsOn 多个）。
         *    复杂构建流程由 Task 组合表达。
         *    DAG 自动排序。
         *
         * 🔑 扩展：Task 与并行构建
         *    org.gradle.parallel=true。
         *    无依赖 Task 并行（如多模块）。
         *    多核加速明显。
         *
         * 🔑 扩展：Task 与 Worker API
         *    Worker API：Task 内部并行（多线程执行）。
         *    比 Task 级并行更细粒度。
         *    适合 CPU 密集 Task 内部并行。
         *
         * 🔑 扩展：Task 与原生镜像
         *    nativeImage Task 构建 GraalVM 原生镜像。
         *    AOT 分析（慢），增量加速。
         *    Spring Boot AOT + 原生镜像。
         *
         * 🔑 扩展：Task 与未来
         *    Task 是构建核心抽象。
         *    Gradle 持续优化 Task 执行（增量/缓存/并行）。
         *    Bazel 更严格的 Task 依赖（显式）。
         *
         * 至此 Gradle 核心讲完。
         * 记住：Gradle = DSL 配置（简洁灵活）+ Task DAG（增量执行）+ 缓存（快）。
         * 下节课 Git（版本控制）。
         *
         * 注意：扩展为深度参考，掌握核心
         * （build.gradle/scope/Task/dependsOn/增量构建/依赖冲突）即可。
         *
         * 🔑 总结 Gradle vs Maven（一图记忆）：
         *   Maven：XML 配置（约定强）+ 全量构建（慢）+ 生态成熟
         *   Gradle：DSL 配置（灵活）+ 增量构建（快）+ 缓存（更快）
         *   选型：Java 企业项目 Maven 多，Android/新项目/大项目 Gradle。
         *
         * 至此企业篇 Gradle 完成，下节课 Git。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ============ 练习6 拓扑排序（Kahn 算法）============
    static List<String> topologicalSort(Map<String, List<String>> taskDeps) {
        // taskDeps: task → 它依赖的 tasks（要先执行的）
        // 我们要输出：被依赖的先执行
        Map<String, Integer> inDegree = new HashMap<>();
        Map<String, List<String>> graph = new HashMap<>();   // 反向：被依赖→依赖它的
        for (String t : taskDeps.keySet()) { inDegree.put(t, 0); graph.put(t, new ArrayList<>()); }
        for (Map.Entry<String, List<String>> e : taskDeps.entrySet()) {
            String task = e.getKey();
            for (String dep : e.getValue()) {
                graph.get(dep).add(task);   // dep 完成后可执行 task
                inDegree.merge(task, 1, Integer::sum);
            }
        }
        // 入度为0的先执行
        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) queue.add(e.getKey());
        }
        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String t = queue.poll();
            result.add(t);
            for (String next : graph.get(t)) {
                if (inDegree.merge(next, -1, Integer::sum) == 0) queue.add(next);
            }
        }
        return result;
    }
}
