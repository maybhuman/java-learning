/**
 * 练习17：集合框架 - Queue
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 掌握 Queue/Deque/BlockingQueue 的区别
 * 2. 掌握 PriorityQueue（堆）的用法与自定义排序
 * 3. 用 ArrayDeque 作队列/栈
 * 4. 用 BlockingQueue 实现生产者-消费者
 *
 * 提示：完成后对比 答案/Sol17.java，查看逐行讲解与多解法
 */

import java.util.*;
import java.util.concurrent.*;

public class Ex17_Queue {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：Queue 基本操作 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 用 ArrayDeque 实现 Queue<Integer>，offer 1,2,3
        // 2. peek 查看队头，poll 出队，打印每次结果
        // 3. 思考：为什么用 ArrayDeque 而非 LinkedList？
        //
        // 提示：Queue<Integer> q = new ArrayDeque<>(); offer/poll/peek

        // TODO: 在这里完成



        // ==================== 练习2：PriorityQueue 最小堆/最大堆 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 最小堆：offer 5,2,8,1,9，逐个 poll 打印（应升序）
        // 2. 最大堆：用 Comparator.reverseOrder()，offer 同样数字，poll 打印（应降序）
        // 3. 思考（写注释）：直接打印 PriorityQueue（不 poll）为什么不是有序的？
        //
        // 提示：堆只保证堆顶最小/最大，整体无序，必须 poll 才有序

        // TODO: 在这里完成



        // ==================== 练习3：Deque 当队列与栈 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 用 ArrayDeque 当队列：offerLast 入队，pollFirst 出队
        // 2. 用同一个 ArrayDeque 当栈：push 压栈，pop 出栈
        // 3. 打印操作过程验证 FIFO 与 LIFO
        //
        // 提示：push = addFirst，pop = removeFirst

        // TODO: 在这里完成



        // ==================== 练习4：ArrayDeque vs Stack 性能 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 用 Stack<Integer> push/pop 100000 次计时
        // 2. 用 ArrayDeque<Integer> push/pop 100000 次计时
        // 3. 对比耗时，思考为什么 ArrayDeque 更快
        //
        // 提示：Stack 方法 synchronized 有同步开销；ArrayDeque 无同步

        // TODO: 在这里完成



        // ==================== 练习5：找第 K 大元素（Top-K） ====================
        System.out.println("\n========== 练习5 ==========");
        // 场景：从数组 [3,2,1,5,6,4] 中找第 2 大的元素
        // 要求：
        // 1. 用大小为 K 的最小堆：遍历数组，堆满后若当前元素>堆顶则替换
        // 2. 最终堆顶即第 K 大
        // 3. 测试 K=2，预期 5
        //
        // 提示：PriorityQueue 默认最小堆，peek 是最小；维护大小 K 的堆，堆顶即第 K 大

        // TODO: 在这里完成



        // ==================== 练习6：BlockingQueue 生产者-消费者 ====================
        System.out.println("\n========== 练习6 ==========");
        // 要求：
        // 1. 创建 LinkedBlockingQueue<Integer> 容量 5
        // 2. 生产者线程：put 0-9
        // 3. 消费者线程：take 并打印，消费完 10 个后退出
        // 4. 等两个线程结束后打印"完成"
        //
        // 提示：put 队满阻塞，take 队空阻塞；用 AtomicInteger 计数判断结束
        //
        // 注意：消费者用 while 循环 take，计数到 10 break

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol17.java 查看逐行讲解与多解法");
    }
}
