/**
 * 练习16：集合框架 - Map
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 */

import java.util.*;

public class Ex16_Map {

    public static void main(String[] args) {

        // ==================== 练习1：HashMap 基本操作 ====================
        System.out.println("========== 练习1 ==========");

        // TODO: 创建 HashMap，存储学生姓名和成绩
        // TODO: 添加5个学生
        // TODO: 查询某个学生的成绩
        // TODO: 修改某个学生的成绩
        // TODO: 删除某个学生
        // TODO: 遍历所有学生


        // ==================== 练习2：词频统计 ====================
        System.out.println("\n========== 练习2 ==========");

        String text = "apple banana apple cherry banana apple orange banana";

        // TODO: 统计每个单词出现的次数
        // 提示：使用 Map<String, Integer>


        // ==================== 练习3：分组操作 ====================
        System.out.println("\n========== 练习3 ==========");

        // TODO: 创建学生列表（name, major）
        // TODO: 按专业分组，统计每个专业有多少学生
        // 提示：Map<String, List<Student>>


        // ==================== 练习4：LRU 缓存实现 ====================
        System.out.println("\n========== 练习4 ==========");

        // TODO: 使用 LinkedHashMap 实现 LRU 缓存
        // 容量：3
        // 添加超过容量时，删除最久未使用的


        // ==================== 练习5：TreeMap 排序 ====================
        System.out.println("\n========== 练习5 ==========");

        // TODO: 使用 TreeMap 存储学生分数（自动按键排序）
        // TODO: 使用自定义 Comparator 实现降序排序


        // ==================== 练习6：综合 - 学生成绩管理系统 ====================
        System.out.println("\n========== 练习6 ==========");

        // TODO: 设计系统存储多个学生的多门课程成绩
        // 数据结构：Map<String, Map<String, Integer>>
        //          学生名 -> (课程名 -> 分数)

        // TODO: 实现功能：
        //       1. 添加学生成绩
        //       2. 查询某个学生的所有成绩
        //       3. 计算某个学生的平均分
        //       4. 找出某门课程分数最高的学生


        System.out.println("\n完成后查看 答案/Sol16.java");
    }
}
