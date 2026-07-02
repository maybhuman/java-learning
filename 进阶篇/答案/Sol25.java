/**
 * 答案与详细讲解：线程通信
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.*;

public class Sol25 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：wait/notify 基本通信 ====================
        System.out.println("========== 练习1 ==========");
        Object lock = new Object();

        Thread notifier = new Thread(() -> {
            sleep(100);
            synchronized (lock) {
                System.out.println("子线程发出通知");
                lock.notifyAll();   // 唤醒所有在 lock 上 wait 的线程
            }
        });
        notifier.start();

        synchronized (lock) {
            System.out.println("主线程开始等待");
            lock.wait();   // 释放 lock，阻塞，被 notifyAll 唤醒后重新获取 lock 继续
            System.out.println("主线程被唤醒");
        }

        /*
         * 📚 wait/notify 机制：
         *
         * 1. 必须在 synchronized(lock) 内调用 lock.wait() / lock.notifyAll()，
         *    且调用对象与锁对象一致。否则抛 IllegalMonitorStateException。
         *    原因：wait/notify 操作对象的 monitor（等待队列），必须持有 monitor。
         *
         * 2. wait 释放锁吗？释放！
         *    wait = 释放锁 + 进入对象的等待队列 + 阻塞。
         *    被唤醒后：重新竞争锁，获取到锁后从 wait 处继续。
         *    这是与 sleep 最大区别——sleep 不释放锁。
         *
         * 3. notify 唤醒后立即继续吗？不是！
         *    被唤醒的线程要重新竞争锁，notify 的线程还没退出 synchronized（锁还在它手里），
         *    等 notify 线程退出同步块释放锁，被唤醒线程才能获取锁继续。
         *
         * 4. notify vs notifyAll：
         *    notify 唤醒一个（随机），notifyAll 唤醒全部。
         *    优先 notifyAll，避免"信号丢失"（notify 可能唤醒不该醒的线程，导致真正该醒的没醒）。
         *
         * ⚠️ 常见错误：在 synchronized 块外调 wait → 异常。
         *    或用 sleep 模拟等待——sleep 不释放锁，会死锁。
         */


        // ==================== 练习2：生产者-消费者 ====================
        System.out.println("\n========== 练习2 ==========");
        WaitNotifyBuffer buf = new WaitNotifyBuffer();
        ExecutorService es = Executors.newFixedThreadPool(4);
        for (int i = 0; i < 2; i++) {
            final int id = i;
            es.submit(() -> {
                for (int j = 0; j < 5; j++) {
                    buf.put(id * 100 + j);
                    sleep(10);
                }
            });
            es.submit(() -> {
                for (int j = 0; j < 5; j++) {
                    System.out.println("消费: " + buf.take());
                }
            });
        }
        es.shutdown();
        es.awaitTermination(3, TimeUnit.SECONDS);

        /*
         * 📚 生产者-消费者（wait/notifyAll）：
         *
         * 1. put：满了就 wait（释放锁），不满就放入，notifyAll 唤醒消费者。
         * 2. take：空了就 wait，不空就取出，notifyAll 唤醒生产者。
         * 3. 互斥（synchronized）保证队列操作安全；
         *    通信（wait/notifyAll）协调生产者与消费者节奏。
         *
         * 为什么用 while 不用 if 判断条件？
         *    wait 可能被"虚假唤醒"（spurious wakeup，JVM 规范允许无故唤醒），
         *    或被 notifyAll 唤醒但条件已被其他线程改变。
         *    if 判断的话，唤醒后不重新检查就继续操作 → 出错（如队列已满还放）。
         *    while 判断：唤醒后重新检查条件，不满足继续 wait。
         *
         *    Java 规范明确要求：wait 总应在 while 循环中（检查条件）。
         *
         * ⚠️ 陷阱：
         *    - 用 if 不用 while → 虚假唤醒时出错
         *    - 用 notify 而非 notifyAll → 可能只唤醒同类线程，死锁
         *    - 忘记 notifyAll → 等待线程永不唤醒
         *
         * 💡 生产环境用 BlockingQueue（封装了上述逻辑），比手写安全。
         *    手写用于理解原理。
         */


        // ==================== 练习3：Condition ====================
        System.out.println("\n========== 练习3 ==========");
        ConditionBuffer cb = new ConditionBuffer();
        ExecutorService es2 = Executors.newFixedThreadPool(2);
        es2.submit(() -> { for (int j = 0; j < 3; j++) cb.put(j); });
        es2.submit(() -> { for (int j = 0; j < 3; j++) System.out.println("CB消费: " + cb.take()); });
        es2.shutdown();
        es2.awaitTermination(2, TimeUnit.SECONDS);

        /*
         * 📚 Condition（配合 Lock）：
         *
         * 1. lock.newCondition() 创建条件变量，await/signal 通信。
         * 2. 多条件变量：notFull（生产者等）、notEmpty（消费者等）。
         *    - 生产者满了在 notFull 上 await，放数据后 signal notEmpty（精确唤醒消费者）
         *    - 消费者空了在 notEmpty 上 await，取数据后 signal notFull（精确唤醒生产者）
         *
         * Condition 比 wait/notify 好在哪：
         *    1. 多条件变量，可精确唤醒某一类线程（生产者/消费者分开）
         *    2. 配合 Lock（可中断、可超时、公平）
         *    3. 不需要同步块，但需持有 Lock（lock.lock 后 await）
         *
         * await 和 wait 一样：
         *    - 释放锁 + 阻塞
         *    - 被唤醒后重新获取锁
         *    - 必须 while 判断（防虚假唤醒）
         *
         * ⚠️ 注意：
         *    - await 必须在持有 Lock 时调用（lock.lock 之后）
         *    - signal 后，await 的线程要重新竞争 Lock 才继续
         *    - signal 不释放锁，需在 finally 中 unlock
         *
         * 💡 对比：
         *    synchronized + wait/notify：简洁，单条件变量
         *    Lock + Condition：灵活，多条件变量，精确唤醒
         *    生产环境：BlockingQueue（最简洁）
         */


        // ==================== 练习4：CountDownLatch ====================
        System.out.println("\n========== 练习4 ==========");
        CountDownLatch latch = new CountDownLatch(3);
        for (int i = 0; i < 3; i++) {
            final int id = i;
            new Thread(() -> {
                sleep(id * 30 + 20);
                System.out.println("初始化任务" + id + "完成");
                latch.countDown();   // 计数-1
            }).start();
        }
        latch.await();   // 阻塞直到计数归0
        System.out.println("所有初始化完成，启动主流程");

        /*
         * 📚 CountDownLatch：
         *
         * 1. countDown()：计数-1（不阻塞）。
         * 2. await()：阻塞直到计数归0（或被中断/超时）。
         *
         * 典型场景：
         *    - 主线程等 N 个子任务完成（本例）
         *    - 多个服务等待初始化完成才提供服务
         *    - 并发测试：所有线程就绪后一起开始（用 CyclicBarrier 更合适）
         *
         * 特点：一次性！计数到 0 后不可重置。
         *    想复用用 CyclicBarrier。
         *
         * ⚠️ 注意：countDown 必须调用（异常也要 countDown），
         *    否则 await 永远不返回。建议放 finally。
         *
         * 💡 对比 join：
         *    join 等线程结束；CountDownLatch 等计数归0（不依赖线程结束）。
         *    线程池场景用 CountDownLatch（线程不结束，任务完成 countDown），
         *    join 无法用于线程池任务。
         */


        // ==================== 练习5：CyclicBarrier ====================
        System.out.println("\n========== 练习5 ==========");
        CyclicBarrier barrier = new CyclicBarrier(3, () -> System.out.println(">>> 3个线程都到屏障，一起进入下一阶段"));
        Runnable task = () -> {
            String name = Thread.currentThread().getName();
            System.out.println(name + " 阶段1开始");
            sleep(50);
            try { barrier.await(); } catch (Exception e) { return; }
            System.out.println(name + " 阶段2开始");
            sleep(30);
        };
        new Thread(task, "T1").start();
        new Thread(task, "T2").start();
        new Thread(task, "T3").start();
        sleep(200);

        /*
         * 📚 CyclicBarrier：
         *
         * 1. N 个线程调用 await()，都到达后一起继续（屏障放行）。
         * 2. 可指定 barrierAction：所有线程到达后执行的动作。
         * 3. 可复用：放行后自动重置，可再次 await。
         *
         * 典型场景：多线程分阶段并行计算（如并行算法每个阶段结束同步）。
         *
         * vs CountDownLatch：
         *    CountDownLatch：一个线程等多个线程（1 等 N），一次性，countDown 触发。
         *    CyclicBarrier：N 个线程互等（N 等 N），可复用，await 触发。
         *
         *    用例：
         *      - 主线程等3子任务 → CountDownLatch
         *      - 3线程每阶段同步 → CyclicBarrier
         *
         * ⚠️ 注意：
         *    - 任一线程在屏障前异常/中断，屏障"破裂"，其他线程抛 BrokenBarrierException
         *    - await 可超时避免死等
         *
         * 💡 还有 Phaser（更灵活的多阶段同步），但复杂，少用。
         */


        // ==================== 练习6：Semaphore 限流 ====================
        System.out.println("\n========== 练习6 ==========");
        Semaphore sem = new Semaphore(3);   // 3 个许可（最多3并发）
        AtomicInteger active = new AtomicInteger(0);
        AtomicInteger maxActive = new AtomicInteger(0);
        Thread[] cars = new Thread[10];
        for (int i = 0; i < 10; i++) {
            final int id = i;
            cars[i] = new Thread(() -> {
                try {
                    sem.acquire();   // 获取许可（无许可则阻塞）
                    int cur = active.incrementAndGet();
                    maxActive.accumulateAndGet(cur, Math::max);   // 记录最大并发
                    System.out.println("车" + id + "进入停车场 (当前" + cur + "辆)");
                    sleep(80);
                    active.decrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    sem.release();   // 释放许可
                }
            });
            cars[i].start();
        }
        for (Thread c : cars) c.join();
        System.out.println("最大并发数: " + maxActive.get() + " (应<=3)");

        /*
         * 📚 Semaphore（信号量）：
         *
         * 1. acquire()：获取许可（许可-1），无许可则阻塞。
         * 2. release()：释放许可（许可+1），唤醒一个等待线程。
         * 3. new Semaphore(N)：N 个许可，控制最多 N 个线程同时进入临界区。
         *
         * 限流原理：
         *    初始3许可，前3个线程各 acquire 成功（许可→0），后续线程 acquire 阻塞。
         *    某线程 release 后许可+1，唤醒一个等待线程。
         *    始终最多3个线程在临界区。
         *
         * 应用场景：
         *    - 停车场/连接池：控制资源并发访问数
         *    - 接口限流：控制QPS
         *    - 限流下载/爬虫
         *
         * 特殊用法：
         *    - Semaphore(1)：等价于互斥锁
         *    - Semaphore(0)：所有线程初始阻塞，release 见发（类似事件）
         *
         * ⚠️ 注意：
         *    - release 必须在 finally，否则许可泄漏（线程异常不释放，许可永远少1）
         *    - acquire 可中断/超时：tryAcquire(timeout)
         *
         * 💡 Semaphore vs synchronized/Lock：
         *    Lock：互斥（1个线程）
         *    Semaphore：限流（N个线程）
         *    控制并发数用 Semaphore，控制互斥用 Lock。
         *
         * 三个工具对比：
         *    CountDownLatch：1 等 N，一次性（主等子）
         *    CyclicBarrier：N 等 N，可复用（互等）
         *    Semaphore：控制并发数（限流）
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习2 Buffer（wait/notifyAll）====================
    static class WaitNotifyBuffer {
        private final Queue<Integer> queue = new LinkedList<>();
        private final int CAP = 5;

        public synchronized void put(int x) {
            while (queue.size() == CAP) {   // while 不用 if（防虚假唤醒）
                try { wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            }
            queue.offer(x);
            System.out.println("生产: " + x + " (size=" + queue.size() + ")");
            notifyAll();   // 唤醒消费者
        }

        public synchronized int take() {
            while (queue.isEmpty()) {
                try { wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return -1; }
            }
            int x = queue.poll();
            notifyAll();   // 唤醒生产者
            return x;
        }
    }

    // ==================== 练习3 Buffer（Condition）====================
    static class ConditionBuffer {
        private final Queue<Integer> queue = new LinkedList<>();
        private final int CAP = 5;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notFull = lock.newCondition();
        private final Condition notEmpty = lock.newCondition();

        public void put(int x) {
            lock.lock();
            try {
                while (queue.size() == CAP) notFull.await();   // 满了等 notFull
                queue.offer(x);
                notEmpty.signal();   // 精确唤醒消费者
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        }

        public int take() {
            lock.lock();
            try {
                while (queue.isEmpty()) notEmpty.await();   // 空了等 notEmpty
                int x = queue.poll();
                notFull.signal();   // 精确唤醒生产者
                return x;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return -1;
            } finally {
                lock.unlock();
            }
        }
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
