/**
 * 练习46：Gradle
 *
 * 难度：★★☆☆☆
 * 预计用时：40分钟
 *
 * 学习目标：
 * 1. 看懂 build.gradle（依赖/插件/Task）
 * 2. 理解 Task 与依赖、增量构建
 * 3. 对比 Maven 理解 Gradle 优势
 *
 * 提示：完成后对比 答案/Sol46.java，查看逐行讲解与多解法
 * 注意：Gradle 是构建工具，用注释展示 build.gradle + Java 模拟 Task 执行
 */

public class Ex46_Gradle {

    public static void main(String[] args) {

        // ==================== 练习1：build.gradle 结构 ====================
        System.out.println("========== 练习1 ==========");
        // 要求（写注释 + build.gradle 片段）：
        // 1. plugins（java/spring-boot 插件）
        // 2. repositories（mavenCentral/阿里云）
        // 3. dependencies（implementation/testImplementation）
        // 4. group/version
        // 5. 思考：对比 Maven pom，Gradle 简洁在哪？

        // TODO: 在这里完成



        // ==================== 练习2：依赖 scope ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求（写注释表格）：
        // 1. implementation / api / testImplementation / compileOnly / runtimeOnly 各对应 Maven 哪个 scope
        // 2. implementation vs api 区别（是否传递）
        // 3. 思考：库开发为什么优先 implementation？

        // TODO: 在这里完成



        // ==================== 练习3：Task 定义与依赖 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求（写 build.gradle + 注释）：
        // 1. 定义 task hello { doLast { println } }
        // 2. dependsOn 声明依赖（build 依赖 compileJava/test）
        // 3. doFirst/doLast 区别
        // 4. 思考：Task 怎么决定执行顺序？

        // TODO: 在这里完成



        // ==================== 练习4：增量构建原理 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求（写注释）：
        // 1. Gradle 追踪 Task 的输入输出
        // 2. 输入没变+输出在 → UP-TO-DATE 跳过
        // 3. 对比 Maven 全量编译
        // 4. 思考：为什么 Gradle 比 Maven 快？

        // TODO: 在这里完成



        // ==================== 练习5：依赖冲突 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求（写注释）：
        // 1. Gradle 默认取最高版本（与 Maven 先声明不同）
        // 2. strict/force 强制版本
        // 3. 思考：为什么 Gradle 选最高版本？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - Task 依赖图执行 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：模拟 Gradle 按依赖图执行 Task（拓扑排序）
        // 要求：
        // 1. 定义 Task 依赖（compileJava←processResources, test←compileJava, build←test）
        // 2. 拓扑排序确定执行顺序
        // 3. 按序执行打印
        // 4. 模拟增量（某 Task UP-TO-DATE 跳过）
        //
        // 思考：为什么 Task 要组成 DAG（有向无环图）？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol46.java 查看逐行讲解与多解法");
    }
}
