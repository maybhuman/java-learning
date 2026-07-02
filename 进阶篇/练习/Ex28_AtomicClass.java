/**
 * 练习28：原子类
 *
 * 难度：★★★★☆
 * 预计用时：55分钟
 *
 * 学习目标：
 * 1. 掌握 AtomicInteger/Reference 原子操作
 * 2. 理解 CAS 原理与 compareAndSet
 * 3. 理解 ABA 问题与版本号解决
 * 4. 掌握 LongAdder 高并发计数
 *
 * 提示：完成后对比 答案/Sol28.java，查看逐行讲解与多解法
 */

import java.util.concurrent.atomic.*;

public class Ex28_AtomicClass {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：AtomicInteger 基本 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 创建 AtomicInteger(10)
        // 2. getAndIncrement / incrementAndGet / getAndAdd / addAndGet 各演示
        // 3. compareAndSet(当前值, 新值)，打印是否成功
        //
        // 思考：getAndIncrement 和 incrementAndGet 返回值区别？

        // TODO: 在这里完成



        // ==================== 练习2：CAS 原子自增 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 10 线程各 incrementAndGet 10000 次
        // 2. 最终值应为 100000
        // 3. 思考：为什么不用 synchronized 也能线程安全？

        // TODO: 在这里完成



        // ==================== 练习3：AtomicReference ====================
        System.out.println("\n========== 练习3 ==========");
        // 场景：无锁状态机（INIT → RUNNING → DONE）
        // 要求：
        // 1. 用 AtomicReference<String> 存状态
        // 2. compareAndSet 实现状态转换（INIT→RUNNING→DONE）
        // 3. 演示非法转换失败（如 INIT→DONE 直接跳）
        //
        // 提示：ref.compareAndSet("INIT", "RUNNING")

        // TODO: 在这里完成



        // ==================== 练习4：ABA 问题 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 用 AtomicReference 演示 ABA（线程1读A，线程2把A→B→A，线程1 CAS(A,C) 仍成功）
        // 2. 用 AtomicStampedReference 加版本号，CAS 失败
        // 3. 思考：ABA 在什么场景有危害？

        // TODO: 在这里完成



        // ==================== 练习5：LongAdder vs AtomicLong ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. AtomicLong：10 线程各 increment 1百万次，计时
        // 2. LongAdder：同样操作，计时
        // 3. 对比耗时，思考为什么 LongAdder 快
        //
        // 提示：al.incrementAndGet() / la.increment()

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 无锁计数器 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：实现一个线程安全的序列号生成器
        // 要求：
        // 1. 用 AtomicInteger，方法 nextId() 返回递增 ID
        // 2. 多线程各取 1000 个 ID，验证无重复
        // 3. 思考：无锁相比 synchronized 的优劣

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol28.java 查看逐行讲解与多解法");
    }
}
