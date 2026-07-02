/**
 * 答案与详细讲解：多线程基础
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class Sol23 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：三种方式创建线程 ====================
        System.out.println("========== 练习1 ==========");

        // 方式1：继承 Thread
        class MyThread extends Thread {
            public void run() { System.out.println("[Thread] " + Thread.currentThread().getName()); }
        }
        new MyThread().start();

        // 方式2：实现 Runnable（推荐）
        Thread t2 = new Thread(() -> System.out.println("[Runnable] " + Thread.currentThread().getName()));
        t2.start();

        // 方式3：实现 Callable + FutureTask（有返回值）
        Callable<Integer> c = () -> { Thread.sleep(50); return 42; };
        FutureTask<Integer> ft = new FutureTask<>(c);
        new Thread(ft, "callable-thread").start();
        System.out.println("[Callable] 返回值: " + ft.get());   // 阻塞直到完成

        /*
         * 📚 三种创建方式对比：
         *
         * 1. 继承 Thread：简单，但 Java 单继承，继承 Thread 就不能再继承其他类。
         *    且任务与线程耦合（任务就是线程类本身）。
         *
         * 2. 实现 Runnable（推荐）：任务与线程分离。
         *    - new Thread(runnable).start()
         *    - 任务是实现 Runnable 的对象，可被线程池复用。
         *    - 无返回值，无异常检查（run 不抛受检异常）。
         *
         * 3. 实现 Callable + FutureTask：有返回值，可抛异常。
         *    - Callable<V>.call() 返回 V，可抛受检异常。
         *    - 配合 Future.get() 获取结果（阻塞）。
         *    - 通常配合线程池 submit(Callable) 使用。
         *
         * 💡 实际开发：几乎不用 new Thread，而用线程池（见下节课/26课）。
         *    但理解三种方式是基础。
         *
         * ⚠️ start vs run：
         *    t.start()：启动新线程，JVM 调用 run。
         *    t.run()：普通方法调用，在当前线程执行，不开新线程！
         *    常见错误：误调 run() 以为开了线程。
         */


        // ==================== 练习2：线程生命周期观察 ====================
        System.out.println("\n========== 练习2 ==========");
        Thread obs = new Thread(() -> {
            try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        System.out.println("NEW: " + obs.getState());       // NEW
        obs.start();
        Thread.sleep(20);    // 给点时间进入运行/阻塞
        System.out.println("启动后: " + obs.getState());     // RUNNABLE 或 TIMED_WAITING
        obs.join();          // 等待结束
        System.out.println("结束后: " + obs.getState());     // TERMINATED

        /*
         * 📚 线程生命周期（6 种状态）：
         *    NEW：创建了但未 start
         *    RUNNABLE：已 start，可运行（可能正在 CPU 上跑或在就绪队列）
         *    BLOCKED：等待 monitor 锁（synchronized）
         *    WAITING：无限期等待（wait/join 无超时/LockSupport.park）
         *    TIMED_WAITING：限时等待（sleep/wait(timeout)/join(timeout)）
         *    TERMINATED：run 执行完毕
         *
         * 注意：Java 没有"RUNNING"独立状态——RUNNABLE 包含"正在运行"和"就绪"。
         *    操作系统层面区分运行/就绪，但 Java 把它们合并为 RUNNABLE。
         *
         * getState 是诊断工具：死锁排查、等待分析时用。
         *
         * ⚠️ 注意：sleep 不释放锁，wait 释放锁。这是后面线程通信的重点（25课）。
         */


        // ==================== 练习3：线程方法应用 ====================
        System.out.println("\n========== 练习3 ==========");

        // sleep：当前线程休眠
        long s = System.currentTimeMillis();
        Thread.sleep(50);
        System.out.println("sleep(50) 实际耗时: " + (System.currentTimeMillis() - s) + "ms");

        // join：主线程等待子线程
        Thread worker = new Thread(() -> {
            try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            System.out.println("worker 完成");
        });
        worker.start();
        worker.join();    // 主线程阻塞直到 worker 结束
        System.out.println("join 后，worker 已结束");

        // interrupt：中断线程
        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                System.out.println("被中断，退出");
                Thread.currentThread().interrupt();
            }
        });
        sleeper.start();
        Thread.sleep(20);
        sleeper.interrupt();   // 中断

        /*
         * 📚 线程方法：
         *
         * sleep(ms)：当前线程休眠 ms 毫秒，不释放锁。
         *    休眠中若被 interrupt，抛 InterruptedException。
         *
         * join()：当前线程等待目标线程结束（阻塞）。
         *    join(ms)：最多等 ms 毫秒。
         *    用于"主线程等所有子线程完成"的场景。
         *
         * interrupt()：设置中断标志。
         *    - 若线程在 sleep/wait/join，抛 InterruptedException 并清除标志。
         *    - 否则只设标志，线程自己检查 Thread.interrupted()/isInterrupted() 决定是否退出。
         *
         * ⚠️ InterruptedException 处理规范：
         *    catch 后不能"吞掉"中断！应：
         *    1. 不再抛异常时：调 Thread.currentThread().interrupt() 恢复中断标志，
         *       让上层能感知（上层检查 isInterrupted）。
         *    2. 能抛异常时：直接 throws InterruptedException 往上传。
         *    吞掉中断会导致线程无法正确停止，是并发 bug 常见来源。
         *
         * 💡 停止线程的正确方式：用 interrupt + 检查标志，而非过时的 stop()（已废弃）。
         */


        // ==================== 练习4：守护线程 ====================
        System.out.println("\n========== 练习4 ==========");
        Thread daemon = new Thread(() -> {
            while (true) {
                try { Thread.sleep(200); } catch (InterruptedException e) {
                    System.out.println("守护线程被中断");
                    return;
                }
                System.out.println("守护线程运行中...");
            }
        });
        daemon.setDaemon(true);   // 必须在 start 前设置
        daemon.start();
        Thread.sleep(350);
        // 主线程结束 → JVM 不等守护线程，直接退出

        /*
         * 📚 守护线程（Daemon）：
         *
         * 1. setDaemon(true)：标记为守护线程，必须在 start 前调用。
         * 2. 特性：JVM 退出时只看"用户线程"，所有用户线程结束才退出，
         *    守护线程会被强制终止（不保证执行完）。
         *
         * 3. 用途：后台任务（GC、心跳、日志），随主程序退出而终止。
         *    不适合有资源清理需求的任务（可能被突然终止，资源未释放）。
         *
         * ⚠️ 注意：
         *    - 守护线程创建的子线程默认也是守护线程。
         *    - 守护线程中的 finally 不保证执行（JVM 退出时直接停）。
         *    - 不要在守护线程做关键 IO/资源操作。
         *
         * 💡 典型守护线程：GC 线程、Finalizer。
         */


        // ==================== 练习5：线程安全问题 ====================
        System.out.println("\n========== 练习5 ==========");

        UnsafeCounter unsafe = new UnsafeCounter();
        Thread[] threads = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10000; j++) unsafe.increment();
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("期望 100000，实际(不安全): " + unsafe.count);   // < 100000

        /*
         * 📚 线程不安全演示：
         *
         * 10 个线程各 increment 10000 次，期望 count=100000，但实际更小。
         *
         * 原因：count++ 不是原子操作，分三步：
         *    1. 读 count 到寄存器
         *    2. 寄存器 +1
         *    3. 写回 count
         * 多线程交错执行时，两个线程可能同时读到旧值，都+1写回，丢失一次自增（丢失更新）。
         *
         * 这是"竞态条件"（race condition）：结果依赖线程交错时序。
         *
         * 解决（下节课 24 线程同步）：
         *    - synchronized：加锁，保证互斥
         *    - AtomicInteger：原子类，CAS 无锁
         *    - Lock：ReentrantLock
         *
         * ⚠️ 即使 count 是 volatile 也不能解决——volatile 保证可见性不保证原子性。
         *    count++ 仍非原子，volatile 不够，要用 synchronized 或 AtomicInteger。
         *
         * 💡 这是并发编程核心认知：可见性、原子性、有序性（Java 内存模型 JMM，35课 JVM 详讲）。
         */


        // ==================== 练习6：多线程下载器 ====================
        System.out.println("\n========== 练习6 ==========");

        // 模拟：3 个线程各下载一部分，主线程等待全部完成
        int totalParts = 3;
        ExecutorService pool = Executors.newFixedThreadPool(totalParts);
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < totalParts; i++) {
            final int part = i;
            futures.add(pool.submit(() -> {
                Thread.sleep((part + 1) * 100);   // 模拟不同耗时
                return "part" + part + " 下载完成";
            }));
        }
        // 主线程等待所有完成
        for (Future<String> f : futures) {
            System.out.println(f.get());   // 阻塞直到该任务完成
        }
        System.out.println("所有分片下载完成");
        pool.shutdown();

        /*
         * 📚 多线程下载器（综合）：
         *
         * 1. 把大文件分成 N 块，每块一个线程下载，并行加速。
         * 2. 用线程池（ExecutorService）管理线程，submit 提交 Callable，返回 Future。
         * 3. 主线程调 future.get() 等待每个任务完成（阻塞）。
         * 4. 全部完成后合并分片。
         *
         * 用线程池而非 new Thread 的好处：
         *    - 复用线程，避免频繁创建销毁开销
         *    - 控制并发数，避免资源耗尽
         *    - 提供更丰富的 API（submit/invokeAll/定时任务）
         *
         * 真实下载器还需：
         *    - 断点续传（记录已下载偏移，重启续传）
         *    - 分片合并
         *    - 进度回调
         *    - 失败重试
         *    详见 26 课线程池和实战项目 5（分布式文件系统）。
         *
         * ⚠️ shutdown vs shutdownNow：
         *    shutdown：不再接受新任务，已提交任务执行完。
         *    shutdownNow：尝试中断所有任务，返回未执行任务列表。
         *    线程池用完必须关闭，否则 JVM 不退出（线程池线程默认非守护）。
         *
         * 💡 invokeAll 更优雅：一次提交多个任务，全部完成后返回 List<Future>。
         *    invokeAny：任一完成即返回。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习5 不安全计数器 ====================
    static class UnsafeCounter {
        int count = 0;
        void increment() { count++; }   // 非原子，线程不安全
    }
}
