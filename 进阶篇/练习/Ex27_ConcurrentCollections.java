/**
 * 练习27：并发容器
 *
 * 难度：★★★★☆
 * 预计用时：55分钟
 *
 * 学习目标：
 * 1. 掌握 ConcurrentHashMap（含原子复合操作）
 * 2. 掌握 CopyOnWriteArrayList（读多写少）
 * 3. 掌握 BlockingQueue 生产者-消费者
 * 4. 理解并发容器选择
 *
 * 提示：完成后对比 答案/Sol27.java，查看逐行讲解与多解法
 */

import java.util.concurrent.*;

public class Ex27_ConcurrentCollections {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：ConcurrentHashMap 基本 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 用 ConcurrentHashMap，put/get 3 个 key
        // 2. forEach 遍历打印
        // 3. 思考：ConcurrentHashMap 允许 null key/value 吗？

        // TODO: 在这里完成



        // ==================== 练习2：原子复合操作 ====================
        System.out.println("\n========== 练习2 ==========");
        // 场景：多线程对同一 key 计数
        // 要求：
        // 1. 10 个线程各对 map["count"] 自增 10000 次
        // 2. 用 merge(k, 1, Integer::sum) 原子合并
        // 3. 最终值应为 100000
        //
        // 思考：用 get+put 为什么不行？

        // TODO: 在这里完成



        // ==================== 练习3：CopyOnWriteArrayList ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 用 CopyOnWriteArrayList，一个线程遍历，另一个线程 add
        // 2. 观察遍历是否抛 CME（应不抛，遍历是快照）
        // 3. 思考：为什么读多写少适合它？

        // TODO: 在这里完成



        // ==================== 练习4：BlockingQueue 生产者-消费者 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 用 ArrayBlockingQueue(5)
        // 2. 1 生产者 put 0-9，1 消费者 take 并打印
        // 3. 用 put/take（阻塞版），join 等待
        //
        // 提示：put 队满阻塞，take 队空阻塞

        // TODO: 在这里完成



        // ==================== 练习5：ConcurrentLinkedQueue ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 用 ConcurrentLinkedQueue，多线程并发 offer
        // 2. 统计最终 size
        // 3. 思考：它和 BlockingQueue 的区别？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 并发计数对比 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：多线程统计单词出现次数
        // 要求：
        // 1. 给定单词数组，10 线程各处理一部分
        // 2. 用 ConcurrentHashMap + merge 统计词频
        // 3. 打印结果
        // 4. 思考：为什么不能直接用 HashMap？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol27.java 查看逐行讲解与多解法");
    }
}
