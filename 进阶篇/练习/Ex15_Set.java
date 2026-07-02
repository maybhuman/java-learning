/**
 * 练习15：集合框架 - Set
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 理解 Set 去重原理（hashCode + equals）
 * 2. 掌握 HashSet / LinkedHashSet / TreeSet 的选择
 * 3. 正确重写自定义对象的 hashCode/equals
 * 4. 掌握集合运算（并/交/差）
 *
 * 提示：完成后对比 答案/Sol15.java，查看逐行讲解与多解法
 */

import java.util.*;

public class Ex15_Set {

    public static void main(String[] args) {

        // ==================== 练习1：HashSet 基本操作与去重 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 创建 HashSet<String>，添加 "Java","Python","C++","Java","Go"
        // 2. 打印 size 和内容，观察去重
        // 3. 测试 contains("Java") 和 remove("Go")
        //
        // 提示：add 返回 boolean（是否真的添加成功，重复返回 false）

        // TODO: 在这里完成



        // ==================== 练习2：自定义对象去重（重写 hashCode/equals） ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 定义类 Person2 { String name; int age; }，重写 equals 和 hashCode
        //    （相等条件：name 和 age 都相同）
        // 2. 创建 HashSet<Person2>，添加两个 new Person2("张三",20)
        // 3. 打印 size，验证去重生效（应为 1）
        // 4. 思考（写注释）：如果只重写 equals 不重写 hashCode，size 会是多少？为什么？
        //
        // 提示：hashCode 用 Objects.hash(name, age)

        // TODO: 在这里完成



        // ==================== 练习3：LinkedHashSet 保序 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 用 LinkedHashSet 添加 "C","A","B","A"
        // 2. 打印内容，观察顺序（应保持插入顺序：C,A,B）
        // 3. 对比同样操作用 HashSet 的输出顺序（可能不同）
        //
        // 提示：LinkedHashSet 维护插入顺序；HashSet 不保证

        // TODO: 在这里完成



        // ==================== 练习4：TreeSet 排序与范围查询 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 用 TreeSet<Integer> 添加 5,2,8,1,9,3，打印（自动升序）
        // 2. 用 headSet(5) 取 <5 的元素，tailSet(5) 取 >=5，subSet(2,8) 取 [2,8)
        // 3. 用 Comparator.reverseOrder() 创建降序 TreeSet，打印
        //
        // 提示：TreeSet 实现了 NavigableSet，有 headSet/tailSet/subSet

        // TODO: 在这里完成



        // ==================== 练习5：集合运算（并/交/差） ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. set1 = {1,2,3,4}，set2 = {3,4,5,6}
        // 2. 求并集、交集、差集(set1-set2)，分别打印
        //
        // 提示：并集 addAll，交集 retainAll，差集 removeAll（注意操作会修改原集合，需先复制）

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 单词去重统计 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：给定一段文本，统计不重复的单词
        // 要求：
        // 1. 文本 = "to be or not to be that is the question"
        // 2. 用 split(" ") 分词
        // 3. 用 HashSet 去重，打印不重复单词数和集合内容
        // 4. 额外：用 LinkedHashSet 去重并保持首次出现顺序，打印
        //
        // 提示：new HashSet<>(Arrays.asList(words))

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol15.java 查看逐行讲解与多解法");
    }
}
