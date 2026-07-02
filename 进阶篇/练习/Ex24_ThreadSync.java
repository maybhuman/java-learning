/**
 * 练习24：线程同步
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握 synchronized 方法/块
 * 2. 掌握 ReentrantLock（lock/tryLock/公平）
 * 3. 理解死锁与避免（顺序加锁）
 * 4. 掌握 ReadWriteLock、volatile 可见性
 *
 * 提示：完成后对比 答案/Sol24.java，查看逐行讲解与多解法
 */

import java.util.concurrent.locks.*;

public class Ex24_ThreadSync {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：synchronized 解决竞态 ====================
        System.out.println("========== 练习1 ==========");
        // 场景：多线程自增计数器
        // 要求：
        // 1. 写 SyncCounter，increment() 用 synchronized 修饰
        // 2. 10 个线程各 increment 10000 次，join 后打印 count（应=100000）
        // 3. 思考：synchronized 锁的是什么？（方法/this/类对象）
        //
        // 提示：public synchronized void increment() { count++; }

        // TODO: 在这里完成



        // ==================== 练习2：ReentrantLock ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 用 ReentrantLock 实现计数器（lock/unlock，try-finally）
        // 2. 演示 tryLock（超时获取，避免死等）
        // 3. 思考：ReentrantLock 比 synchronized 多了什么能力？
        //
        // 提示：lock.lock(); try{ ... }finally{ lock.unlock(); }

        // TODO: 在这里完成



        // ==================== 练习3：死锁演示与避免 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 演示死锁：线程1 先锁A再锁B，线程2 先锁B再锁A → 互相等待
        // 2. 用"固定顺序加锁"避免死锁：两个线程都先A后B
        // 3. 思考：还有什么避免死锁的方法？（tryLock 超时、减小锁粒度）
        //
        // 提示：死锁需两个线程持有对方想要的锁

        // TODO: 在这里完成



        // ==================== 练习4：ReadWriteLock ====================
        System.out.println("\n========== 练习4 ==========");
        // 场景：缓存读多写少
        // 要求：
        // 1. 用 ReentrantReadWriteLock：readLock 读、writeLock 写
        // 2. 多线程读可并发，写互斥
        // 3. 思考：什么场景适合 ReadWriteLock？
        //
        // 提示：readLock().lock() 读，writeLock().lock() 写

        // TODO: 在这里完成



        // ==================== 练习5：volatile 可见性 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 写类 VolatileDemo，有 boolean running = true（不加 volatile）
        //    子线程 while(running) 循环，主线程改 running=false
        // 2. 观察子线程是否停止（可能不停止，因为不可见）
        // 3. 改成 volatile running，验证子线程能感知并退出
        //
        // 思考：volatile 保证什么？不保证什么？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 线程安全计数器多种实现 ====================
        System.out.println("\n========== 练习6 ==========");
        // 要求：
        // 1. 用三种方式实现线程安全计数器：
        //    a. synchronized
        //    b. ReentrantLock
        //    c. AtomicInteger（CAS 无锁）
        // 2. 各跑 10 线程×10000 次自增，对比正确性和耗时
        // 3. 思考：哪种最快？为什么？
        //
        // 提示：AtomicInteger.incrementAndGet() 基于 CAS

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol24.java 查看逐行讲解与多解法");
    }
}
