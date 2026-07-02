/**
 * 答案与详细讲解：线程池
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Sol26 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：ExecutorService 基本使用 ====================
        System.out.println("========== 练习1 ==========");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 5; i++) {
            final int taskNo = i;
            pool.submit(() -> {
                System.out.println("任务" + taskNo + " 由 " + Thread.currentThread().getName() + " 执行");
                sleep(50);
            });
        }
        pool.shutdown();   // 不再接受新任务，已提交任务执行完
        pool.awaitTermination(5, TimeUnit.SECONDS);   // 阻塞直到全部完成
        System.out.println("全部完成");

        /*
         * 📚 ExecutorService 基本用法：
         *
         * 1. newFixedThreadPool(n)：固定 n 线程的池。
         * 2. submit(task)：提交任务（Runnable 或 Callable），返回 Future。
         * 3. shutdown()：平滑关闭（不再接受新任务，已提交任务执行完）。
         *    shutdownNow()：立即关闭（中断正在执行的任务，返回未执行任务）。
         * 4. awaitTermination(timeout)：阻塞等待关闭完成。
         *
         * 为什么用线程池而非 new Thread？
         *    - 复用线程，避免频繁创建销毁开销
         *    - 控制并发数，防止资源耗尽
         *    - 统一管理（监控、调优、优雅关闭）
         *    - 提供丰富 API（Future、定时、批量）
         *
         * ⚠️ 线程池必须关闭！否则 JVM 不退出（池内线程默认非守护）。
         *    shutdown 后用 awaitTermination 确保任务完成。
         *
         * 💡 但注意：Executors.newFixedThreadPool/newSingleThreadExecutor 内部用
         *    无界队列（LinkedBlockingQueue），可能堆积大量任务导致 OOM（见练习2）。
         *    生产环境推荐手动构造 ThreadPoolExecutor（阿里巴巴规约明确）。
         */


        // ==================== 练习2：手动构造 ThreadPoolExecutor ====================
        System.out.println("\n========== 练习2 ==========");
        ThreadPoolExecutor tpe = new ThreadPoolExecutor(
                2,                              // corePoolSize：核心线程数（即使空闲也保留）
                4,                              // maximumPoolSize：最大线程数
                30, TimeUnit.SECONDS,           // keepAliveTime + unit：非核心线程空闲存活时间
                new ArrayBlockingQueue<>(10),   // workQueue：任务队列（有界！）
                Executors.defaultThreadFactory(),// threadFactory：创建线程的工厂
                new ThreadPoolExecutor.CallerRunsPolicy()  // 拒绝策略
        );

        for (int i = 0; i < 20; i++) {
            final int n = i;
            tpe.submit(() -> {
                System.out.println("任务" + n + " " + Thread.currentThread().getName());
                sleep(50);
            });
        }
        tpe.shutdown();
        tpe.awaitTermination(5, TimeUnit.SECONDS);

        /*
         * 📚 ThreadPoolExecutor 7 个参数：
         *
         * 1. corePoolSize：核心线程数（预热线程，即使空闲也不回收）
         * 2. maximumPoolSize：最大线程数
         * 3. keepAliveTime：非核心线程空闲存活时间（超时回收）
         * 4. unit：时间单位
         * 5. workQueue：任务队列（核心线程忙时，新任务排队）
         * 6. threadFactory：线程工厂（命名、守护属性等）
         * 7. handler：拒绝策略（队列满且达最大线程时的处理）
         *
         * 任务调度流程（重要！）：
         *    1. 新任务来 → 若线程数 < core，创建核心线程执行
         *    2. 若线程数 >= core，任务入 workQueue 排队
         *    3. 若队列满 → 若线程数 < max，创建非核心线程执行
         *    4. 若队列满且线程数 = max → 触发拒绝策略
         *
         *    注意顺序：先核心 → 再队列 → 再非核心 → 拒绝。
         *    所以队列用无界（如 LinkedBlockingQueue）时，max 永远不会达到（队列永远不满）。
         *    这是 Executors.newFixedThreadPool 的隐患。
         *
         * 为什么推荐手动构造而非 Executors 工厂？
         *    - newFixedThreadPool/newSingleThread：用无界队列 → OOM 风险
         *    - newCachedThreadPool：max=Integer.MAX_VALUE → 创建过多线程 OOM
         *    - 手动构造：可控队列大小、最大线程、拒绝策略
         *    阿里巴巴规约明确：禁用 Executors 工厂，手动构造。
         *
         * ⚠️ 队列选择：
         *    - ArrayBlockingQueue(有界)：推荐，防 OOM
         *    - LinkedBlockingQueue：默认无界（Integer.MAX_VALUE），危险
         *    - SynchronousQueue：无容量，直接交接（newCachedThreadPool 用）
         *    - PriorityBlockingQueue：优先级
         *
         * 💡 合理配置（见练习6）：CPU 密集 core=N+1，IO 密集 core=2N。
         */


        // ==================== 练习3：四种拒绝策略 ====================
        System.out.println("\n========== 练习3 ==========");
        String[] policies = {"AbortPolicy", "CallerRunsPolicy", "DiscardPolicy", "DiscardOldestPolicy"};
        for (String policy : policies) {
            System.out.println("--- " + policy + " ---");
            RejectedExecutionHandler handler;
            switch (policy) {
                case "AbortPolicy": handler = new ThreadPoolExecutor.AbortPolicy(); break;
                case "CallerRunsPolicy": handler = new ThreadPoolExecutor.CallerRunsPolicy(); break;
                case "DiscardPolicy": handler = new ThreadPoolExecutor.DiscardPolicy(); break;
                default: handler = new ThreadPoolExecutor.DiscardOldestPolicy();
            }
            AtomicInteger done = new AtomicInteger();
            ThreadPoolExecutor p = new ThreadPoolExecutor(
                    1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1), handler);
            for (int i = 0; i < 5; i++) {
                final int n = i;
                try {
                    p.submit(() -> { done.incrementAndGet(); sleep(20); });
                } catch (RejectedExecutionException e) {
                    System.out.println("任务" + n + "被拒绝");
                }
            }
            p.shutdown();
            p.awaitTermination(3, TimeUnit.SECONDS);
            System.out.println("完成数: " + done.get());
        }

        /*
         * 📚 四种拒绝策略（队列满且达最大线程时触发）：
         *
         * 1. AbortPolicy（默认）：抛 RejectedExecutionException。
         *    适合：任务不能丢，需要感知过载（但调用方要处理异常）。
         *
         * 2. CallerRunsPolicy：让提交任务的线程自己执行该任务。
         *    作用：降低提交速度（背压，backpressure），保护系统。
         *    适合：不希望任务丢失，且可接受降速（如日志、上报）。
         *
         * 3. DiscardPolicy：默默丢弃新任务（不抛异常）。
         *    适合：任务可丢弃（如监控数据，丢一些无所谓）。
         *
         * 4. DiscardOldestPolicy：丢弃队列最老的任务，放入新任务。
         *    适合：新任务比旧任务重要（如实时数据，旧的过期了）。
         *
         * 选择：
         *    - 重要任务 → AbortPolicy（明确失败，调用方重试/告警）
         *    - 可降速 → CallerRunsPolicy（背压保护）
         *    - 可丢弃 → Discard/DiscardOldest
         *    - 也可自定义 RejectedExecutionHandler
         *
         * ⚠️ AbortPolicy 是默认，但生产常被忽略——任务被拒抛异常，
         *    若没 try-catch 会导致提交线程异常。要根据场景选策略。
         *
         * 💡 高级：拒绝时记录日志+告警，而非默默丢弃。
         */


        // ==================== 练习4：submit vs execute ====================
        System.out.println("\n========== 练习4 ==========");
        ExecutorService p2 = Executors.newFixedThreadPool(2);

        // execute：Runnable，无返回值，异常直接抛出（未捕获会导致线程终止）
        p2.execute(() -> { System.out.println("execute 任务"); });

        // submit Runnable：返回 Future，异常被封装
        Future<?> f1 = p2.submit(() -> { throw new RuntimeException("submit Runnable 异常"); });
        try {
            f1.get();   // 抛 ExecutionException，getCause 取原始异常
        } catch (ExecutionException e) {
            System.out.println("捕获: " + e.getCause().getMessage());
        }

        // submit Callable：有返回值
        Future<Integer> f2 = p2.submit(() -> 42);
        System.out.println("Callable 返回: " + f2.get());

        p2.shutdown();

        /*
         * 📚 submit vs execute：
         *
         * execute(Runnable)：
         *    - 无返回值
         *    - 任务异常未捕获 → 抛到线程 UncaughtExceptionHandler，线程可能终止
         *    - 适合"发后不管"的 fire-and-forget
         *
         * submit(Runnable/Callable)：
         *    - 返回 Future
         *    - 异常被封装在 Future 中，get() 时抛 ExecutionException（getCause 取原始）
         *    - Callable 可有返回值
         *
         * 为什么优先 submit？
         *    1. 异常可控：get() 时能拿到异常，便于处理
         *    2. 有返回值：Callable + Future
         *    3. 可取消：future.cancel()
         *    4. 可超时：future.get(timeout)
         *
         * ⚠️ 陷阱：
         *    - submit 的异常若不调 get()，可能"丢失"（不被发现）。
         *      建议封装统一异常处理，或用 Future.get 检查。
         *    - execute 的异常若不处理，线程终止后线程池会新建线程（有开销）。
         *
         * 💡 健壮做法：
         *    - 自定义 ThreadFactory 设置 UncaughtExceptionHandler
         *    - 用 submit + 统一异常回调
         *    - CompletableFuture（JDK 8+）异常处理更优雅（29课）
         */


        // ==================== 练习5：定时任务 ====================
        System.out.println("\n========== 练习5 ==========");
        ScheduledExecutorService sched = Executors.newScheduledThreadPool(2);

        // 延迟 100ms 执行一次
        sched.schedule(() -> System.out.println("schedule 一次性，延迟后执行"), 100, TimeUnit.MILLISECONDS);

        // 固定频率：初始延迟100ms，每50ms一次
        ScheduledFuture<?> sf = sched.scheduleAtFixedRate(
                () -> System.out.println("fixedRate " + System.currentTimeMillis() % 1000),
                100, 50, TimeUnit.MILLISECONDS);
        Thread.sleep(350);
        sf.cancel(false);   // 取消（false=不中断正在执行的）
        sched.shutdown();
        sched.awaitTermination(1, TimeUnit.SECONDS);

        /*
         * 📚 ScheduledExecutorService：
         *
         * 1. schedule(task, delay, unit)：延迟执行一次。
         * 2. scheduleAtFixedRate(task, initDelay, period, unit)：固定频率。
         *    理想：每 period 执行一次（不管上次多久）。
         *    若任务执行 > period：会"串行化"（上次没完下次不开始），不会并发。
         * 3. scheduleWithFixedDelay(task, initDelay, delay, unit)：固定延迟。
         *    上次结束 → 等 delay → 下次开始（相邻结束-开始间隔固定）。
         *
         * 区别：
         *    AtFixedRate：相邻"开始"时间间隔固定（理想）。
         *    WithFixedDelay：相邻"结束-开始"间隔固定。
         *    任务耗时不一时，两者行为不同。
         *
         * vs Timer：
         *    Timer 单线程，一个任务异常会影响其他任务；ScheduledExecutor 多线程，任务独立。
         *    Timer 已过时，用 ScheduledExecutor 替代。
         *
         * ⚠️ 陷阱：
         *    - scheduleAtFixedRate 任务异常会终止后续调度（异常未捕获）！
         *      务必 try-catch 包住任务体，否则定时任务静默停止。
         *    - shutdown 才能停止定时任务（cancel 只取消单个）。
         *    - 任务执行时间 > period 时，AtFixedRate 退化为串行（不会并发）。
         *
         * 💡 复杂调度用 Quartz/XXL-Job（企业开发篇 68 课）。
         */


        // ==================== 练习6：合理配置线程数 ====================
        System.out.println("\n========== 练习6 ==========");
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("CPU 核心数: " + cores);

        // CPU 密集：线程数 = 核心数（+1 应对偶发停顿）
        int cpuThreads = cores;
        // IO 密集：线程数 = 核心数 * 2（或更多，等待时不占 CPU）
        int ioThreads = cores * 2;

        long t1 = testCpuIntensive(cpuThreads, cores);
        long t2 = testCpuIntensive(cpuThreads * 4, cores);   // 过多线程，反而慢
        System.out.printf("CPU密集: %d线程=%.2fms, %d线程=%.2fms%n",
                cpuThreads, t1 / 1e6, cpuThreads * 4, t2 / 1e6);

        /*
         * 📚 线程数配置（Brian Goetz 公式）：
         *
         *    线程数 = 核心数 × (1 + 等待时间/计算时间)
         *         = 核心数 × (1 + 阻塞系数)
         *
         * 1. CPU 密集型（纯计算，几乎不等待）：
         *    阻塞系数 ≈ 0，线程数 ≈ 核心数（+1 应对偶发停顿如页缺失）。
         *    线程过多反而慢：频繁切换开销 > 并行收益。
         *
         * 2. IO 密集型（大量等待：网络/磁盘/数据库）：
         *    阻塞系数高（等待远大于计算），线程数 = 核心数 × 2 或更多。
         *    等待时 CPU 空闲，多线程可让其他任务用 CPU。
         *
         * 3. 混合型：按主要瓶颈配置，或拆分不同线程池。
         *
         * 为什么 IO 密集要更多线程？
         *    线程在等 IO 时 CPU 空闲，更多线程能让 CPU 在一个线程等待时跑别的任务，
         *    提高吞吐量。但线程过多 → 上下文切换开销、内存占用、锁竞争。
         *
         * 实际配置：
         *    - 先按公式估算，再压测调优
         *    - 监控线程池（活跃数、队列长度、拒绝次数）
         *    - 用动态配置（如美团动态线程池，运行时调整 corePoolSize）
         *
         * ⚠️ 常见错误：
         *    - CPU 密集任务配几十个线程 → 切换开销，反而慢
         *    - 所有任务用同一个池 → 相互影响（如慢任务拖垮快任务）
         *    建议：不同类型任务用不同线程池（隔离）
         *
         * 💡 动态调参：setCorePoolSize/setMaximumPoolSize 运行时可改，
         *    结合配置中心实现动态线程池。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习6 CPU 密集测试 ====================
    static long testCpuIntensive(int threads, int cores) throws InterruptedException {
        ExecutorService p = Executors.newFixedThreadPool(threads);
        int tasks = cores * 10;   // 总工作量固定
        long s = System.nanoTime();
        CountDownLatch latch = new CountDownLatch(tasks);
        for (int i = 0; i < tasks; i++) {
            p.submit(() -> {
                long sum = 0;
                for (int j = 0; j < 1_000_000; j++) sum += j;   // CPU 计算
                latch.countDown();
            });
        }
        latch.await();
        p.shutdown();
        return System.nanoTime() - s;
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
