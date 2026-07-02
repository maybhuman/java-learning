/**
 * 练习14：集合框架 - List
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 */

import java.util.*;

public class Ex14_List {

    public static void main(String[] args) {

        // ==================== 练习1：ArrayList 基本操作 ====================
        System.out.println("========== 练习1 ==========");

        // TODO: 创建 ArrayList，添加5个水果名称
        // TODO: 在索引2插入"Orange"
        // TODO: 删除"Banana"
        // TODO: 修改第一个元素
        // TODO: 遍历并打印所有元素


        // ==================== 练习2：LinkedList 队列/栈操作 ====================
        System.out.println("\n========== 练习2 ==========");

        // TODO: 使用 LinkedList 实现队列
        // - 添加元素到队尾（offer）
        // - 从队头取出元素（poll）
        // - 查看队头元素但不删除（peek）

        // TODO: 使用 LinkedList 实现栈
        // - 压栈（push）
        // - 出栈（pop）
        // - 查看栈顶（peek）


        // ==================== 练习3：三种 List 性能对比 ====================
        System.out.println("\n========== 练习3 ==========");

        // TODO: 测试 ArrayList 和 LinkedList 的性能差异
        // 1. 创建两个 List，各添加 100,000 个元素
        // 2. 测试随机访问时间（get 操作）
        // 3. 测试头部插入时间（add(0, element)）
        // 4. 对比并分析结果


        // ==================== 练习4：迭代器使用 ====================
        System.out.println("\n========== 练习4 ==========");

        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));

        // TODO: 使用迭代器删除所有偶数


        // ==================== 练习5：集合排序与搜索 ====================
        System.out.println("\n========== 练习5 ==========");

        List<Integer> nums = new ArrayList<>(Arrays.asList(5, 2, 8, 1, 9, 3));

        // TODO: 排序（升序）
        // TODO: 反转
        // TODO: 打乱
        // TODO: 找出最大值和最小值
        // TODO: 二分查找（先排序）


        // ==================== 练习6：综合 - 学生管理系统 ====================
        System.out.println("\n========== 练习6 ==========");

        // TODO: 创建 Student 类（id, name, score）
        // TODO: 创建 List<Student>，添加多个学生
        // TODO: 实现功能：
        //       1. 按分数排序
        //       2. 找出分数最高的学生
        //       3. 计算平均分
        //       4. 删除不及格的学生（score < 60）


        System.out.println("\n完成后查看 答案/Sol14.java");
    }
}
