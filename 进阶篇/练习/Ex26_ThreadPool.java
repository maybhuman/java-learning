/**
 * 练习26：线程池
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握 ExecutorService（submit/execute/shutdown）
 * 2. 理解 ThreadPoolExecutor 的 7 个参数与工作流程
 * 3. 掌握四种拒绝策略
 * 4. 理解线程数合理配置（CPU密集/IO密集）
 *
 * 提示：完成后对比 答案/Sol26.java，查看逐行讲解与多解法
 */

import java.util.concurrent.*;

public class Ex26_ThreadPool {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：ExecutorService 基本使用 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 用 Executors.newFixedThreadPool(3) 创建池
        // 2. submit 提交 5 个任务（打印线程名+任务号）
        // 3. shutdown + awaitTermination 等待完成
        //
        // 提示：pool.submit(() -> ...); pool.shutdown()

        // TODO: 在这里完成



        // ==================== 练习2：ThreadPoolExecutor 手动构造 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 用 ThreadPoolExecutor 手动构造（不推荐 Executors 工厂）
        //    参数：core=2, max=4, queue=ArrayBlockingQueue(10), 拒绝=CallerRuns
        // 2. 提交 20 个任务（每个 sleep 50ms），观察线程创建与排队
        // 3. 思考：为什么推荐手动构造而非 Executors 工厂方法？
        //
        // 提示：new ThreadPoolExecutor(core, max, keepAlive, unit, workQueue, handler)

        // TODO: 在这里完成



        // ==================== 练习3：四种拒绝策略 ====================
        System.out.println("\n========== 练习3 ==========");
        // 场景：核心1/最大1/队列1，提交5个任务触发拒绝
        // 要求：
        // 1. 分别用 AbortPolicy / CallerRunsPolicy / DiscardPolicy / DiscardOldestPolicy
        // 2. 观察每种策略的行为（打印哪些任务被处理）
        // 3. 思考：什么场景用哪种策略？
        //
        // 提示：拒绝策略是 ThreadPoolExecutor 的构造参数

        // TODO: 在这里完成



        // ==================== 练习4：submit vs execute ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. execute 提交 Runnable，无返回值，异常直接抛出
        // 2. submit 提交 Callable，返回 Future，异常被封装
        // 3. 演示：submit 任务抛异常，future.get() 抛 ExecutionException
        // 4. 思考：为什么实际开发优先 submit？
        //
        // 提示：future.get() 抛 ExecutionException，getCause 取原始异常

        // TODO: 在这里完成



        // ==================== 练习5：定时任务 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 用 ScheduledExecutorService，schedule 延迟 100ms 执行一次
        // 2. scheduleAtFixedRate：初始延迟100ms，每50ms执行一次
        // 3. 跑一段时间后 shutdown，观察输出
        //
        // 提示：pool.schedule / pool.scheduleAtFixedRate

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 合理配置线程数 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：CPU 密集 vs IO 密集，配置不同线程数
        // 要求：
        // 1. 写 CPU 密集任务（计算）和 IO 密集任务（sleep 模拟）
        // 2. CPU 密集：线程数 = CPU 核心数（Runtime.availableProcessors）
        // 3. IO 密集：线程数 = 核心数 * 2（或更多）
        // 4. 各跑并计时对比
        // 5. 思考：为什么 IO 密集要更多线程？
        //
        // 提示：Runtime.getRuntime().availableProcessors()

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol26.java 查看逐行讲解与多解法");
    }
}
