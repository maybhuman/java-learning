/**
 * 练习32：Lambda表达式
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 掌握 Lambda 语法与函数式接口
 * 2. 掌握方法引用（类名::方法、实例::方法、构造器引用）
 * 3. 掌握常用函数式接口（Function/Consumer/Predicate/Supplier）
 * 4. 理解闭包与 effectively final
 *
 * 提示：完成后对比 答案/Sol32.java，查看逐行讲解与多解法
 */

import java.util.*;
import java.util.function.*;

public class Ex32_Lambda {

    public static void main(String[] args) {

        // ==================== 练习1：Lambda 基础 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 用匿名内部类创建 Runnable，打印 "匿名内部类"
        // 2. 用 Lambda 创建 Runnable，打印 "Lambda"
        // 3. 用 Lambda 创建 Comparator<Integer> 降序排序 List
        //
        // 思考：Lambda 比匿名内部类简洁在哪？

        // TODO: 在这里完成



        // ==================== 练习2：函数式接口 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 自定义函数式接口 @FunctionalInterface Calc { int apply(int a, int b); }
        // 2. 用 Lambda 实现：加法、减法、乘法，各调用一次打印
        //
        // 提示：@FunctionalInterface 标记只有一个抽象方法的接口

        // TODO: 在这里完成



        // ==================== 练习3：方法引用 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. List<String> 转 List<Integer>（长度），用 map(String::length)
        // 2. 把 List<String> 全部打印，用 forEach(System.out::println)
        // 3. 构造器引用：用 ArrayList::new 创建空列表
        //
        // 提示：方法引用是 Lambda 的简写（当 Lambda 只调用一个方法时）

        // TODO: 在这里完成



        // ==================== 练习4：四大函数式接口 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. Function<String,Integer>：String→长度
        // 2. Consumer<String>：打印
        // 3. Predicate<String>：判空
        // 4. Supplier<String>：提供默认值
        // 5. BiFunction<Integer,Integer,Integer>：两数相加
        // 各演示一次

        // TODO: 在这里完成



        // ==================== 练习5：闭包与 effectively final ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 局部变量 int base = 10
        // 2. Function<Integer,Integer> addBase = x -> x + base（捕获 base）
        // 3. 调用 addBase.apply(5)，打印 15
        // 4. 思考：为什么 base 后面不能修改？（effectively final）
        //
        // 提示：Lambda 捕获局部变量需 effectively final

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 数据处理管道 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：对一组数字：过滤偶数 → 平方 → 排序 → 取前3 → 求和
        // 要求：
        // 1. List<Integer> = [1,2,3,4,5,6,7,8,9,10]
        // 2. 用 Stream + Lambda 完成上述管道
        // 3. 打印结果
        //
        // 提示：stream().filter().map().sorted().limit().mapToInt().sum()

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol32.java 查看逐行讲解与多解法");
    }
}
