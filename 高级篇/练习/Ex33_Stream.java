/**
 * 练习33：Stream API
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握 Stream 创建与三类操作（中间/终止/短路）
 * 2. 掌握 collect 与 Collectors（groupingBy/joining/partitioningBy）
 * 3. 掌握 reduce 归约
 * 4. 理解并行流与惰性求值
 *
 * 提示：完成后对比 答案/Sol33.java，查看逐行讲解与多解法
 */

import java.util.*;
import java.util.stream.*;

public class Ex33_Stream {

    public static void main(String[] args) {

        // ==================== 练习1：创建与中间操作 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 从 List 创建 Stream，filter 偶数，map 平方，distinct 去重
        // 2. 从数组创建 Stream（Arrays.stream）
        // 3. Stream.of / Stream.generate / IntStream.range 各演示
        //
        // 提示：list.stream() / Arrays.stream(arr) / IntStream.range(0,10)

        // TODO: 在这里完成



        // ==================== 练习2：终止操作 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. forEach 遍历打印
        // 2. count 计数
        // 3. reduce 求和（reduce(0, Integer::sum)）
        // 4. min/max（Optional 接收）
        // 5. anyMatch/allMatch/noneMatch 判断
        //
        // 提示：终止操作才触发 Stream 执行

        // TODO: 在这里完成



        // ==================== 练习3：collect 收集 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. collect(Collectors.toList()) 收集成 List
        // 2. collect(Collectors.joining(",")) 拼接字符串
        // 3. collect(Collectors.groupingBy(分类器)) 分组
        // 4. collect(Collectors.counting()) 计数
        //
        // 提示：Collectors 工具类提供各种收集器

        // TODO: 在这里完成



        // ==================== 练习4：flatMap 扁平化 ====================
        System.out.println("\n========== 练习4 ==========");
        // 场景：List<List<Integer>> 扁平成 List<Integer>
        // 要求：
        // 1. flatMap 把嵌套列表展平
        // 2. 对 "Hello World Java" 按空格分词后 flatMap 成字符流
        // 3. 统计不同字符数
        //
        // 提示：flatMap(list::stream) / flatMap(s -> Arrays.stream(s.split("")))

        // TODO: 在这里完成



        // ==================== 练习5：分组与分区 ====================
        System.out.println("\n========== 练习5 ==========");
        // 场景：学生列表按专业分组、按及格分区
        // 要求：
        // 1. groupingBy(Student::getMajor) 按专业分组
        // 2. groupingBy + counting 每专业人数
        // 3. partitioningBy(s -> s.score >= 60) 按及格分区
        // 4. groupingBy 多级：先按专业再按及格
        //
        // 提示：Collectors.partitioningBy / groupingBy(... counting())

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 数据分析 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：对销售数据分析
        // 数据：List<Sale>，每条含 product/category/amount
        // 要求：
        // 1. 按类别分组求总金额（groupingBy + summingDouble）
        // 2. 找金额最大的销售
        // 3. 按金额降序取前3
        // 4. 计算总金额和平均金额
        // 5. 并行流处理大数据（optional）
        //
        // 提示：groupingBy(sale->sale.category, summingDouble(...))

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol33.java 查看逐行讲解与多解法");
    }
}
