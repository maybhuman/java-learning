/**
 * 练习25：线程通信
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握 wait/notifyAll（必须在 synchronized 内、while 判断）
 * 2. 掌握 Condition 多条件变量
 * 3. 掌握 CountDownLatch/CyclicBarrier/Semaphore
 * 4. 实现生产者-消费者与限流器
 *
 * 提示：完成后对比 答案/Sol25.java，查看逐行讲解与多解法
 */

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

public class Ex25_ThreadComm {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：wait/notify 基本通信 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 对象 lock，主线程 synchronized(lock){ lock.wait(); } 等待
        // 2. 子线程 sleep 后 synchronized(lock){ lock.notifyAll(); } 唤醒
        // 3. 验证主线程被唤醒后继续执行
        //
        // 思考：wait 释放锁吗？notify 唤醒后立即继续吗？

        // TODO: 在这里完成



        // ==================== 练习2：生产者-消费者（wait/notifyAll） ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 写 Buffer 类（Queue + 容量5），put/take 用 synchronized + wait/notifyAll
        // 2. 启动 2 生产者 + 2 消费者，跑一段时间
        // 3. 思考：为什么判断条件用 while 不用 if？

        // TODO: 在这里完成



        // ==================== 练习3：Condition 精确唤醒 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 用 ReentrantLock + 两个 Condition（notFull/notEmpty）重写 Buffer
        // 2. put 用 notFull.await/notEmpty.signal，take 用 notEmpty.await/notFull.signal
        // 3. 思考：Condition 比 wait/notify 好在哪？

        // TODO: 在这里完成



        // ==================== 练习4：CountDownLatch ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 模拟"3 个初始化任务完成后再启动主流程"
        // 2. 用 CountDownLatch(3)，3 个子任务各 countDown，主线程 await
        //
        // 提示：latch.countDown() / latch.await()

        // TODO: 在这里完成



        // ==================== 练习5：CyclicBarrier ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 3 个线程分两阶段，每阶段开始前互相等（CyclicBarrier(3)）
        // 2. 打印每个线程两阶段的开始
        // 3. 思考：CyclicBarrier 和 CountDownLatch 区别？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - Semaphore 限流器 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：停车场限流，最多 3 辆车同时停
        // 要求：
        // 1. 用 Semaphore(3) 模拟
        // 2. 10 个线程尝试 acquire，获取到的停车 100ms 后 release
        // 3. 观察：同一时刻最多 3 个线程进入
        //
        // 提示：sem.acquire() / sem.release()

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol25.java 查看逐行讲解与多解法");
    }
}
