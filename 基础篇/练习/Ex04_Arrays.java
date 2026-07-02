/**
 * 练习4：数组
 *
 * 难度：★★☆☆☆
 * 预计用时：50分钟
 */

import java.util.Arrays;

public class Ex04_Arrays {

    public static void main(String[] args) {

        // ==================== 练习1：数组基本操作 ====================
        System.out.println("========== 练习1 ==========");

        // TODO: 创建一个长度为10的整数数组
        // TODO: 用1-10填充数组
        // TODO: 打印所有元素
        // TODO: 计算数组的和
        // TODO: 找出最大值和最小值


        // ==================== 练习2：数组排序和查找 ====================
        System.out.println("\n========== 练习2 ==========");

        int[] numbers = {5, 2, 8, 1, 9, 3, 7, 4, 6};

        // TODO: 使用 Arrays.sort() 排序
        // TODO: 使用 Arrays.binarySearch() 查找元素7
        // TODO: 自己实现线性查找方法


        // ==================== 练习3：多维数组 ====================
        System.out.println("\n========== 练习3 ==========");

        // TODO: 创建一个3x3的二维数组
        int[][] matrix = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };

        // TODO: 打印矩阵
        // TODO: 计算主对角线之和（1+5+9）
        // TODO: 转置矩阵


        // ==================== 练习4：数组算法实现 ====================
        System.out.println("\n========== 练习4 ==========");

        int[] arr = {1, 2, 3, 4, 5};

        // TODO: 实现数组反转方法
        // public static void reverse(int[] arr)

        // TODO: 实现数组去重方法（返回新数组）
        // public static int[] removeDuplicates(int[] arr)

        // TODO: 实现冒泡排序
        // public static void bubbleSort(int[] arr)


        // ==================== 练习5：Arrays 工具类使用 ====================
        System.out.println("\n========== 练习5 ==========");

        int[] test = {5, 2, 8, 1, 9};

        // TODO: 使用 Arrays.toString() 打印数组
        // TODO: 使用 Arrays.copyOf() 复制数组
        // TODO: 使用 Arrays.fill() 填充数组
        // TODO: 使用 Arrays.equals() 比较两个数组


        // ==================== 练习6：综合 - 成绩管理系统 ====================
        System.out.println("\n========== 练习6 ==========");

        // TODO: 创建一个学生成绩数组（10个学生）
        // TODO: 实现功能：
        //       1. 计算平均分
        //       2. 找出最高分和最低分
        //       3. 统计及格人数（>=60）
        //       4. 按分数排序
        //       5. 打印成绩分布（0-59, 60-69, 70-79, 80-89, 90-100各有多少人）


        System.out.println("\n完成后查看 答案/Sol04_Arrays.java");
    }
}
