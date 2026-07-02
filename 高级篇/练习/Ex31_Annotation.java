/**
 * 练习31：注解
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 掌握自定义注解 + 元注解
 * 2. 运行时反射读取注解
 * 3. 用注解实现声明式逻辑（路由/测试运行器）
 *
 * 提示：完成后对比 答案/Sol31.java，查看逐行讲解与多解法
 */

import java.lang.annotation.*;
import java.lang.reflect.*;

public class Ex31_Annotation {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：内置注解 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 定义类，方法用 @Override 重写 toString
        // 2. 一个方法标 @Deprecated，调用观察警告
        // 3. 用 @SuppressWarnings("deprecation") 抑制
        //
        // 思考：@Override 不加会怎样？

        // TODO: 在这里完成



        // ==================== 练习2：自定义注解 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 定义 @MyTest 注解：@Target(METHOD) @Retention(RUNTIME)
        //    元素：String value() default ""; int timeout() default 0;
        // 2. 在方法上标注 @MyTest(value="case1", timeout=100)
        // 3. 反射读取并打印 value/timeout

        // TODO: 在这里完成



        // ==================== 练习3：运行时反射读注解 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 定义 @Route(path="/users") RUNTIME
        // 2. 方法 listUsers 标注 @Route(path="/api/users")
        // 3. 反射判断方法是否有 @Route，有则取 path 打印
        //
        // 提示：isAnnotationPresent / getAnnotation

        // TODO: 在这里完成



        // ==================== 练习4：模拟路由扫描 ====================
        System.out.println("\n========== 练习4 ==========");
        // 场景：扫描类的所有 @Route 方法，建 path→method 映射
        // 要求：
        // 1. 类 UserController 有多个 @Route 方法
        // 2. 扫描所有方法，打印 path 与方法名
        // 3. 模拟请求 "/api/users" 调用对应方法
        //
        // 思考：Spring MVC 怎么用这套机制？

        // TODO: 在这里完成



        // ==================== 练习5：注解默认值与 value 简写 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. @Log 注解只有 String value()
        // 2. 标注 @Log("操作日志") 和 @Log(value="操作日志")，反射读出验证等价
        // 3. 标注有默认值的 @MyTest（不填 timeout），读出 default 0
        //
        // 提示：value 是特殊元素名，单元素时可省略

        // TODO: 在这里完成



        // ==================== 练习6：综合 - @Test 运行器 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：实现简易测试框架，扫描 @TestCase 方法并运行
        // 要求：
        // 1. @TestCase 注解（RUNTIME，METHOD）
        // 2. 类 Calculator 有方法 add/sub 标注 @TestCase
        // 3. 写方法 runTests(Class)：扫描 @TestCase 方法，invoke 执行，统计通过/失败
        // 4. 打印测试报告
        //
        // 思考：JUnit 怎么用注解运行测试？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol31.java 查看逐行讲解与多解法");
    }
}
