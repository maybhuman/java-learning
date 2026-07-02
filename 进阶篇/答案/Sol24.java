/**
 * 答案与详细讲解：线程同步
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.*;

public class Sol24 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：synchronized ====================
        System.out.println("========== 练习1 ==========");
        SyncCounter sc = new SyncCounter();
        runConcurrent(() -> sc.increment(), 10, 10000);
        System.out.println("synchronized 计数器: " + sc.count + " (期望100000)");

        /*
         * 📚 synchronized：
         *
         * 1. 锁的对象：
         *    - synchronized 方法：锁 this（实例方法）或当前类的 Class 对象（静态方法）
         *    - synchronized(obj){...}：锁 obj 这个对象
         *    - synchronized(XX.class){...}：锁类的 Class 对象（静态同步）
         *
         * 2. 互斥：同一时刻只有一个线程能持有该锁进入同步块。
         *    不同对象是不同锁，互不影响。
         *
         * 3. 保证：
         *    - 原子性：同步块整体互斥执行
         *    - 可见性：synchronized 释放锁时把本地内存刷主内存，获取锁时从主内存读
         *    - 有序性：禁止指令重排（通过 happens-before）
         *
         * ⚠️ 注意：synchronized 锁的是对象，不是代码。
         *    两个线程访问不同对象的 synchronized 方法不互斥（锁不同）。
         *    要全局互斥用同一对象（或 Class）。
         *
         * 💡 synchronized 是可重入的：同一线程可多次获取同一锁（避免自锁死锁）。
         */


        // ==================== 练习2：ReentrantLock ====================
        System.out.println("\n========== 练习2 ==========");
        LockCounter lc = new LockCounter();
        runConcurrent(() -> lc.increment(), 10, 10000);
        System.out.println("ReentrantLock 计数器: " + lc.count + " (期望100000)");

        // tryLock 超时获取
        ReentrantLock lock = new ReentrantLock();
        if (lock.tryLock(100, java.util.concurrent.TimeUnit.MILLISECONDS)) {
            try { System.out.println("tryLock 成功"); }
            finally { lock.unlock(); }
        } else {
            System.out.println("tryLock 超时");
        }

        /*
         * 📚 ReentrantLock vs synchronized：
         *
         * ReentrantLock 多的能力：
         * 1. tryLock(timeout)：尝试获取锁，超时返回 false（不无限等待，可避免死锁）
         * 2. 公平锁：new ReentrantLock(true)，按等待顺序获取（默认非公平，吞吐量高）
         * 3. 可中断：lockInterruptibly()，等待时能响应 interrupt
         * 4. Condition：多个条件变量（await/signal），比 wait/notify 灵活
         * 5. 可查询：isLocked/isHeldByCurrentThread
         *
         * 必须手动 unlock（finally），忘记 unlock 会导致永久死锁。
         * synchronized 是自动释放（JVM 保证），更安全。
         *
         * 选择：
         *    - 简单互斥 → synchronized（简洁、JVM 优化好、自动释放）
         *    - 需要 tryLock/公平/Condition/中断 → ReentrantLock
         *
         * ⚠️ 常见错误：lock.lock() 后忘了 finally unlock，异常时锁不释放。
         *    标准模板：
         *       lock.lock();
         *       try { ... } finally { lock.unlock(); }
         */


        // ==================== 练习3：死锁 ====================
        System.out.println("\n========== 练习3 ==========");
        final Object A = new Object(), B = new Object();

        // 死锁版（注释掉，避免真死锁卡住程序）
        // Thread t1 = new Thread(() -> { synchronized(A){ sleep(10); synchronized(B){} } });
        // Thread t2 = new Thread(() -> { synchronized(B){ sleep(10); synchronized(A){} } });
        // t1.start(); t2.start(); t1.join(); t2.join();  // 互相等待，永不结束

        // 避免版：固定顺序加锁（都先 A 后 B）
        Thread t1 = new Thread(() -> { synchronized (A) { sleep(10); synchronized (B) { System.out.println("t1 完成"); } } });
        Thread t2 = new Thread(() -> { synchronized (A) { sleep(10); synchronized (B) { System.out.println("t2 完成"); } } });
        t1.start(); t2.start();
        t1.join(); t2.join();
        System.out.println("固定顺序加锁，无死锁");

        /*
         * 📚 死锁（Deadlock）：
         *
         * 四个必要条件（缺一不可）：
         * 1. 互斥：锁被互斥占用
         * 2. 持有并等待：持有A等B
         * 3. 不可剥夺：不能强行夺锁
         * 4. 循环等待：t1持A等B，t2持B等A
         *
         * 避免方法（破坏条件）：
         * 1. 固定顺序加锁（破坏循环等待）：所有线程按相同顺序获取多把锁
         * 2. tryLock 超时（破坏不可剥夺）：获取不到就放弃已持有的，重试
         * 3. 减小锁粒度：用更细的锁，减少持有多把锁的场景
         * 4. 一次获取所有锁
         *
         * 排查：jstack 打印线程栈，找 "Found one Java-level deadlock"。
         *
         * ⚠️ 死锁不会报错，程序静默卡死。生产环境要监控（jstack/JMX）。
         *
         * 💡 经验：能不持有多把锁就不持有；必须持有多个时固定顺序。
         */


        // ==================== 练习4：ReadWriteLock ====================
        System.out.println("\n========== 练习4 ==========");
        ReadWriteCache cache = new ReadWriteCache();
        cache.put("k", "v1");
        // 多线程读
        runConcurrent(() -> { cache.get("k"); }, 5, 1000);
        System.out.println("读写锁缓存读完成");

        /*
         * 📚 ReadWriteLock（ReentrantReadWriteLock）：
         *
         * 1. 读锁（共享）：多个线程可同时持有，读读不互斥。
         * 2. 写锁（独占）：只一个线程持有，与读互斥。
         * 3. 适合"读多写少"：读并发提升吞吐量。
         *
         * 示例：缓存、配置。写少（偶尔更新），读多（频繁查询）。
         *
         * ⚠️ 注意：
         *    - 写锁可降级为读锁（持有写锁时获取读锁，再释放写锁），
         *      但读锁不能升级为写锁（会死锁）。
         *    - 公平模式：new ReentrantReadWriteLock(true)，按等待顺序。
         *
         * 对比StampedLock（JDK 8）：乐观读，性能更高，但 API 复杂。
         *    乐观读：先乐观读（不加锁），读完校验戳，变了则升级悲观读。
         *    适合高并发读场景。
         *
         * 💡 选择：读多写少 → ReadWriteLock；极高并发读 → StampedLock。
         */


        // ==================== 练习5：volatile ====================
        System.out.println("\n========== 练习5 ==========");
        VolatileDemo demo = new VolatileDemo();
        Thread reader = new Thread(() -> {
            int i = 0;
            while (!demo.running) {   // 不加 volatile 可能看不到主线程修改，死循环
                i++;   // 防止 JVM 优化掉空循环
            }
            System.out.println("子线程感知到 running=true，退出");
        });
        reader.start();
        Thread.sleep(50);
        demo.running = true;
        reader.join(1000);

        /*
         * 📚 volatile：
         *
         * 保证两点：
         * 1. 可见性：写入立即可见其他线程（不缓存在本地内存/CPU缓存）。
         *    读 volatile 每次从主内存读，写 volatile 立即刷主内存。
         * 2. 有序性：禁止指令重排序（加内存屏障）。
         *
         * 不保证：
         *    - 原子性！volatile int count; count++ 仍非原子（读-改-写）。
         *    多线程 count++ 即使用 volatile 也出错。
         *
         * 适用：
         *    - 状态标志（如 running）：一个线程写，其他线程读，用 volatile 保证可见。
         *    - 双重检查锁单例：instance 用 volatile 防止指令重排导致返回未初始化对象。
         *
         * 不加 volatile 的问题：
         *    子线程可能把 running 读入 CPU 缓存，主线程修改主内存，子线程看不到 → 死循环。
         *    （实际是否发生取决于 JVM 优化，可能"碰巧"工作，但不可靠。）
         *
         * 💡 volatile vs synchronized：
         *    volatile：轻量，只保证可见性+有序性，不保证原子性，适合状态标志。
         *    synchronized：重量，保证原子性+可见性+有序性，适合复合操作。
         *    需要原子性用 synchronized 或 AtomicInteger。
         */


        // ==================== 练习6：三种计数器对比 ====================
        System.out.println("\n========== 练习6 ==========");

        // 1. synchronized
        long s1 = System.nanoTime();
        SyncCounter sc2 = new SyncCounter();
        runConcurrent(() -> sc2.increment(), 10, 100000);
        long ms1 = System.nanoTime() - s1;

        // 2. ReentrantLock
        long s2 = System.nanoTime();
        LockCounter lc2 = new LockCounter();
        runConcurrent(() -> lc2.increment(), 10, 100000);
        long ms2 = System.nanoTime() - s2;

        // 3. AtomicInteger
        long s3 = System.nanoTime();
        AtomicInteger ai = new AtomicInteger();
        runConcurrent(ai::incrementAndGet, 10, 100000);
        long ms3 = System.nanoTime() - s3;

        System.out.printf("synchronized: val=%d %.2fms%n", sc2.count, ms1/1e6);
        System.out.printf("ReentrantLock: val=%d %.2fms%n", lc2.count, ms2/1e6);
        System.out.printf("AtomicInteger: val=%d %.2fms%n", ai.get(), ms3/1e6);

        /*
         * 📚 三种线程安全计数器对比：
         *
         * 1. synchronized：JVM 内置锁，JDK 6+ 优化（偏向锁/轻量锁/重量锁），
         *    低竞争下性能不错，高竞争退化。
         *
         * 2. ReentrantLock：基于 AQS，功能多但需手动 unlock。
         *    高竞争下与 synchronized 相当或略好。
         *
         * 3. AtomicInteger：基于 CAS（Compare-And-Swap）无锁。
         *    单个变量原子操作，无锁竞争开销，通常最快。
         *
         * CAS 原理：
         *    compareAndSet(expect, update)：若当前值==expect，则设为 update，返回 true。
         *    失败则重试（自旋）。硬件指令（cmpxchg）保证原子。
         *    无锁、不阻塞线程、无上下文切换开销，单变量高并发下最快。
         *
         * 选择：
         *    - 单变量原子操作 → AtomicInteger/LongAdder（最快）
         *    - 复合操作/代码块互斥 → synchronized 或 ReentrantLock
         *    - 超高并发计数 → LongAdder（比 AtomicInteger 更快，分段累加）
         *
         * 💡 LongAdder：JDK 8，高并发下比 AtomicInteger 快很多（Cells 分段，减少 CAS 竞争）。
         *    sum 时累加所有 Cell。适合统计计数（不要求强一致）。
         *
         * ⚠️ 计数结果都正确（100000×10=1000000），差异在性能。
         *    实际耗时受机器和竞争程度影响，数值仅示意。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习1 synchronized 计数器 ====================
    static class SyncCounter {
        int count = 0;
        synchronized void increment() { count++; }
    }

    // ==================== 练习2 ReentrantLock 计数器 ====================
    static class LockCounter {
        int count = 0;
        private final ReentrantLock lock = new ReentrantLock();
        void increment() {
            lock.lock();
            try { count++; } finally { lock.unlock(); }   // 必须在 finally 释放
        }
    }

    // ==================== 练习4 ReadWriteLock 缓存 ====================
    static class ReadWriteCache {
        private final java.util.Map<String, String> map = new java.util.HashMap<>();
        private final ReentrantReadWriteLock rw = new ReentrantReadWriteLock();

        public String get(String key) {
            rw.readLock().lock();
            try { return map.get(key); } finally { rw.readLock().unlock(); }
        }
        public void put(String key, String value) {
            rw.writeLock().lock();
            try { map.put(key, value); } finally { rw.writeLock().unlock(); }
        }
    }

    // ==================== 练习5 volatile 演示 ====================
    static class VolatileDemo {
        volatile boolean running = false;   // 加 volatile 保证可见性
    }

    // ==================== 辅助：多线程并发执行 ====================
    static void runConcurrent(Runnable task, int threadCount, int timesPerThread) throws InterruptedException {
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> { for (int j = 0; j < timesPerThread; j++) task.run(); });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
