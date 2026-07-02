/**
 * 练习18：泛型
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握泛型类、泛型方法、泛型接口
 * 2. 理解类型擦除及其影响
 * 3. 掌握通配符 ? extends / ? super（PECS）
 * 4. 能编写类型安全的通用工具
 *
 * 提示：完成后对比 答案/Sol18.java，查看逐行讲解与多解法
 */

import java.util.*;

public class Ex18_Generics {

    public static void main(String[] args) {

        // ==================== 练习1：泛型类 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 定义泛型类 Pair<T, U>，持有 first 和 second 两个字段
        // 2. 提供构造器、getter、toString
        // 3. 创建 Pair<String, Integer> 和 Pair<Double, String>，打印
        //
        // 提示：class Pair<T, U> { T first; U second; ... }

        // TODO: 在这里完成



        // ==================== 练习2：泛型方法 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 写泛型方法 <T> T getFirst(List<T> list)，返回列表第一个元素（空列表返回 null）
        // 2. 写泛型方法 <T> List<T> reverse(List<T> list)，返回反转后的新列表
        // 3. 测试：传入 List<String> 和 List<Integer>
        //
        // 提示：泛型方法在返回类型前声明 <T>

        // TODO: 在这里完成



        // ==================== 练习3：类型擦除观察 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：运行并解释结果
        // 1. List<String> 和 List<Integer> 的 class 是否相同？打印 list.getClass()
        // 2. 思考（写注释）：为什么泛型不保留运行时类型？这叫什么机制？
        //
        // 提示：泛型在编译后擦除为 Object，运行时 List<String> 和 List<Integer> 都是 List

        // TODO: 在这里完成



        // ==================== 练习4：上界通配符 ? extends ====================
        System.out.println("\n========== 练习4 ==========");
        // 场景：有类层次 Number ← Integer, Double
        // 要求：
        // 1. 写方法 double sum(List<? extends Number> list)，求和
        // 2. 测试传入 List<Integer> 和 List<Double>
        // 3. 思考：为什么不能往 List<? extends Number> 里 add 元素？（写注释）
        //
        // 提示：? extends 是"生产者"，只读不写

        // TODO: 在这里完成



        // ==================== 练习5：下界通配符 ? super ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 写方法 void addNumbers(List<? super Integer> list)，向 list 添加 1,2,3
        // 2. 测试：传入 List<Integer> 和 List<Number> 都能编译通过
        // 3. 思考：为什么能 add Integer 但不能从中 get（get 返回 Object）？（写注释）
        //
        // 提示：? super 是"消费者"，只写不读（读只能当 Object）

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 泛型缓存工具 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：实现一个类型安全的简单缓存
        // 要求：
        // 1. 泛型类 Cache<K, V>，内部用 Map<K,V> 存储
        //    - put(K, V) / get(K) / remove(K) / size()
        // 2. 泛型方法 <K, V> Cache<K, V> from(Map<K,V> map)，从现有 Map 构造
        // 3. 测试：Cache<String, Integer> 缓存几个值并取出
        //
        // 思考：为什么不用 Object 而是泛型？类型安全体现在哪？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol18.java 查看逐行讲解与多解法");
    }
}
