/**
 * 练习45：Maven
 *
 * 难度：★★☆☆☆
 * 预计用时：40分钟
 *
 * 学习目标：
 * 1. 理解 pom.xml 结构（坐标/依赖/插件）
 * 2. 掌握依赖范围、传递依赖、冲突排除
 * 3. 掌握生命周期命令、多模块
 *
 * 提示：完成后对比 答案/Sol45.java，查看逐行讲解与多解法
 * 注意：Maven 是构建工具，练习用注释展示 pom + Java 模拟依赖解析
 */

public class Ex45_Maven {

    public static void main(String[] args) {

        // ==================== 练习1：pom.xml 结构 ====================
        System.out.println("========== 练习1 ==========");
        // 要求（写注释 + pom 片段）：
        // 1. GAV 坐标（groupId/artifactId/version）
        // 2. packaging（jar/war/pom）
        // 3. properties 集中版本
        // 4. dependencies 声明依赖
        // 5. build/plugins 插件
        //
        // 思考：GAV 三者哪个唯一标识构件？

        // TODO: 在这里写注释 + pom 片段



        // ==================== 练习2：依赖范围 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求（写注释表格）：
        // 1. compile/test/provided/runtime 各何时可用（编译/测试/运行）
        // 2. 举例：JUnit 用 test、Servlet API 用 provided、JDBC 驱动用 runtime
        // 3. 思考：为什么 Servlet API 用 provided？

        // TODO: 在这里完成



        // ==================== 练习3：传递依赖与冲突 ====================
        System.out.println("\n========== 练习3 ==========");
        // 场景：项目依赖 A、B，A 依赖 C:1.0，B 依赖 C:2.0
        // 要求：
        // 1. 写注释说明冲突解决规则（最近优先、短路径、先声明）
        // 2. 写 exclusions 排除某依赖的 pom 片段
        // 3. 用 Java 模拟：构建依赖树，找某依赖的版本
        //
        // 提示：用 Map<依赖, 版本> 模拟

        // TODO: 在这里完成



        // ==================== 练习4：生命周期命令 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求（写注释）：
        // 1. clean/compile/test/package/install 各做什么
        // 2. 常用组合 mvn clean package
        // 3. dependency:tree 查依赖树
        // 4. 思考：install 和 package 区别？

        // TODO: 在这里完成



        // ==================== 练习5：多模块项目 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求（写注释 + pom 片段）：
        // 1. 父 pom（packaging=pom + modules）
        // 2. 子模块（parent 继承）
        // 3. dependencyManagement 统一版本
        // 4. 思考：多模块好处？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 依赖解析模拟 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：模拟 Maven 解析依赖，构建依赖树，检测版本冲突
        // 要求：
        // 1. 用 Map 表示项目依赖（A→{B,C}，B→{D:1.0}，C→{D:2.0}）
        // 2. 遍历找 D 的所有版本，判断冲突
        // 3. 按规则（先声明）选版本
        // 4. 打印依赖树和冲突结果
        //
        // 思考：Maven 怎么处理复杂依赖图？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol45.java 查看逐行讲解与多解法");
    }
}
