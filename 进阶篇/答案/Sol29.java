/**
 * 答案与详细讲解：CompletableFuture
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.concurrent.*;

public class Sol29 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：创建与取值 ====================
        System.out.println("========== 练习1 ==========");
        CompletableFuture<String> f = CompletableFuture.supplyAsync(() -> {
            sleep(50);
            return "Hello CF";
        });
        System.out.println("任务已提交（未阻塞）");
        String result = f.join();   // 阻塞直到完成
        System.out.println("结果: " + result);

        /*
         * 📚 CompletableFuture 创建与取值：
         *
         * supplyAsync(supplier)：异步执行 supplier，返回 CompletableFuture<T>。
         *    提交后立即返回（不阻塞），任务在 ForkJoinPool.commonPool 跑。
         * join()：阻塞直到完成，返回结果。
         *    异常时抛 CompletionException（RuntimeException，非受检）。
         * get()：同 join，但抛 InterruptedException + ExecutionException（受检）。
         *
         * join vs get：
         *    join 抛非受检异常，适合流式链（不用 try-catch）。
         *    get 抛受检异常，必须 try-catch 或声明。
         *    流式编排优先 join。
         *
         * ⚠️ 但 join/get 都是阻塞，违背异步初衷——
         *    生产应尽量用回调（thenAccept 等），仅在最后必要处阻塞。
         *
         * 💡 runAsync：无返回值（Runnable），supplyAsync：有返回值（Supplier）。
         */


        // ==================== 练习2：转换链 ====================
        System.out.println("\n========== 练习2 ==========");
        CompletableFuture.supplyAsync(() -> "123")
                .thenApply(Integer::parseInt)      // String → Integer
                .thenApply(i -> i * 2)            // Integer → Integer
                .thenAccept(i -> System.out.println("结果: " + i))   // 消费（无返回）
                .join();

        /*
         * 📚 转换与消费链：
         *
         * thenApply(fn)：上一步结果 T → fn 返回 U，整体 CompletableFuture<U>。
         *    类似 Stream.map，转换值。可链式多次转换。
         * thenAccept(consumer)：上一步结果 → 消费（无返回值），CompletableFuture<Void>。
         *    链尾消费结果（打印、存储）。
         * thenRun(runnable)：不关心结果，执行动作。
         *
         * 链式调用是 CompletableFuture 的精髓：
         *    上一步完成 → 自动触发下一步（回调，不阻塞）。
         *    整条链是异步流水线，join 之前不阻塞主线程。
         *
         * ⚠️ 注意：
         *    - thenApply 的 fn 若抛异常，异常沿链传播（到 exceptionally/handle 处理，否则 get/join 抛）。
         *    - 默认 thenApply 在上一步完成的线程执行（同线程），
         *      怕阻塞上游用 thenApplyAsync（换线程池）。
         *
         * 💡 对比 Stream：
         *    Stream 是同步流式（同线程，立即执行）。
         *    CompletableFuture 是异步流式（不同线程，完成才触发）。
         */


        // ==================== 练习3：thenCompose 扁平化 ====================
        System.out.println("\n========== 练习3 ==========");
        fetchUserId(1)
            .thenCompose(Sol29::fetchUserName)   // 扁平化：CF<Integer> → CF<String>
            .thenAccept(name -> System.out.println("用户名: " + name))
            .join();

        /*
         * 📚 thenCompose（扁平化）：
         *
         * 场景：第一步返回 CF<T>，第二步基于 T 又返回 CF<U>。
         *
         * 用 thenApply（错误）：
         *    CF<Integer> → thenApply(id -> fetchUserName(id))
         *    得到 CF<CF<String>>（嵌套！），因为 thenApply 包装返回值。
         *
         * 用 thenCompose（正确）：
         *    CF<Integer> → thenCompose(id -> fetchUserName(id))
         *    得到 CF<String>（扁平），因为 thenCompose 拆包。
         *
         * 类比：
         *    Stream: map 会嵌套 Stream<Stream>，flatMap 拆平。
         *    CF: thenApply 嵌套 CF<CF>，thenCompose 拆平。
         *
         * 选择：
         *    返回普通值 → thenApply
         *    返回 CompletableFuture → thenCompose（避免嵌套）
         *
         * 💡 多步异步串联都用 thenCompose（如：查ID→查用户→查订单→查积分）。
         */


        // ==================== 练习4：组合 ====================
        System.out.println("\n========== 练习4 ==========");
        CompletableFuture<String> nameF = CompletableFuture.supplyAsync(() -> { sleep(30); return "张三"; });
        CompletableFuture<Integer> ageF = CompletableFuture.supplyAsync(() -> { sleep(40); return 25; });

        // thenCombine：两者完成后合并
        String combined = nameF.thenCombine(ageF, (name, age) -> name + "(" + age + "岁)").join();
        System.out.println("合并: " + combined);

        // allOf：等全部完成
        CompletableFuture<String> n1 = CompletableFuture.supplyAsync(() -> { sleep(20); return "A"; });
        CompletableFuture<String> n2 = CompletableFuture.supplyAsync(() -> { sleep(30); return "B"; });
        CompletableFuture<String> n3 = CompletableFuture.supplyAsync(() -> { sleep(10); return "C"; });
        CompletableFuture.allOf(n1, n2, n3).join();   // 等全部完成
        System.out.println("全部完成: " + n1.join() + "," + n2.join() + "," + n3.join());

        // anyOf：任一完成
        Object first = CompletableFuture.anyOf(
            CompletableFuture.supplyAsync(() -> { sleep(50); return "慢"; }),
            CompletableFuture.supplyAsync(() -> { sleep(10); return "快"; })
        ).join();
        System.out.println("最先完成: " + first);   // 快

        /*
         * 📚 组合：
         *
         * thenCombine(other, fn)：
         *    两个独立 future 完成后，用 fn 合并结果。
         *    适合"两个异步结果合成一个"。
         *
         * allOf(cf1, cf2, ...)：
         *    等全部完成，返回 CompletableFuture<Void>（无结果）。
         *    完成后需各自 join 取结果（allOf 本身不返回结果）。
         *    适合"等多个任务都完成再处理"。
         *
         * anyOf(cf1, cf2, ...)：
         *    任一完成即返回，返回最先完成的结果（Object）。
         *    适合"多源查询取最快者"（如多 CDN 取最快响应）。
         *
         * 💡 allOf 对比 CountDownLatch：
         *    allOf 是异步的（可继续链 thenApply），更声明式。
         *    CountDownLatch 是阻塞 await。
         *    异步编排优先 allOf。
         *
         * ⚠️ 注意：
         *    - allOf 一个失败 → allOf 异常完成（fast-fail）。
         *    - anyOf 一个完成即返回，其他继续跑（可能浪费）。
         *    - anyOf 返回 Object，需强转（类型不安全）。
         */


        // ==================== 练习5：异常处理 ====================
        System.out.println("\n========== 练习5 ==========");
        // exceptionally：仅异常时处理，返回恢复值
        String r1 = CompletableFuture.<String>supplyAsync(() -> { throw new RuntimeException("失败1"); })
                .exceptionally(e -> { System.out.println("捕获: " + e.getMessage()); return "恢复值"; })
                .join();
        System.out.println("结果1: " + r1);

        // handle：正常和异常都处理
        String r2 = CompletableFuture.<String>supplyAsync(() -> { throw new RuntimeException("失败2"); })
                .handle((val, ex) -> ex != null ? "异常恢复(" + ex.getMessage() + ")" : val)
                .join();
        System.out.println("结果2: " + r2);

        // whenComplete：正常和异常都触发，但不改变结果（用于日志）
        CompletableFuture.supplyAsync(() -> "正常值")
                .whenComplete((val, ex) -> {
                    if (ex != null) System.out.println("记录异常: " + ex);
                    else System.out.println("记录成功: " + val);
                })
                .join();

        /*
         * 📚 异常处理三种方式：
         *
         * exceptionally(fn)：
         *    仅上一步异常时触发，fn 返回恢复值。
         *    正常时不触发，值原样传递。
         *    适合"异常时给默认值"。
         *
         * handle((result, ex) -> ...)：
         *    正常和异常都触发。
         *    异常时 result=null, ex=异常；正常时 result=值, ex=null。
         *    能根据情况返回新值（可改变结果）。
         *    适合"正常和异常都需处理逻辑"。
         *
         * whenComplete((result, ex) -> ...)：
         *    正常和异常都触发（类似 handle）。
         *    但不能改变结果（返回值被忽略，原值传递）。
         *    适合"副作用"（日志、清理、监控），不影响后续。
         *
         * 选择：
         *    仅异常恢复 → exceptionally
         *    正常异常都处理并可能改值 → handle
         *    只记录不影响 → whenComplete
         *
         * ⚠️ 陷阱：
         *    - 不加异常处理，异常被吞，直到 join/get 才暴露（CompletionException）。
         *    - 链中任一步异常都沿链传播，到第一个异常处理器为止。
         *    - 建议链尾加 exceptionally 或 handle，避免异常丢失。
         *
         * 💡 异常传播：
         *    step1(抛异常) → step2(thenApply，不执行) → exceptionally(捕获)
         *    异常从 step1 跳过 step2，直接到 exceptionally。
         */


        // ==================== 练习6：综合 - 并行查询聚合 ====================
        System.out.println("\n========== 练习6 ==========");
        ExecutorService pool = Executors.newFixedThreadPool(3);

        long start = System.currentTimeMillis();
        CompletableFuture<String> userF = CompletableFuture.supplyAsync(() -> {
            sleep(100); return "用户:张三";
        }, pool);
        CompletableFuture<String> orderF = CompletableFuture.supplyAsync(() -> {
            sleep(150); return "订单:3笔";
        }, pool);
        CompletableFuture<String> pointsF = CompletableFuture.supplyAsync(() -> {
            sleep(80); return "积分:1200";
        }, pool);

        CompletableFuture.allOf(userF, orderF, pointsF).join();   // 并行等全部
        long elapsed = System.currentTimeMillis() - start;
        String summary = userF.join() + " | " + orderF.join() + " | " + pointsF.join();
        System.out.println(summary);
        System.out.println("并行总耗时: " + elapsed + "ms（理论≈max(100,150,80)=150ms）");

        // 对比串行
        long s2 = System.currentTimeMillis();
        String u = fetch(100, "用户:张三");
        String o = fetch(150, "订单:3笔");
        String p = fetch(80, "积分:1200");
        long serial = System.currentTimeMillis() - s2;
        System.out.println("串行总耗时: " + serial + "ms（≈100+150+80=330ms）");
        System.out.println("并行比串行快: " + (serial - elapsed) + "ms");

        pool.shutdown();

        /*
         * 📚 综合：并行查询聚合
         *
         * 场景：用户详情页需查用户、订单、积分三个独立服务。
         *    串行：100+150+80=330ms。
         *    并行：max(100,150,80)=150ms（三个同时跑，等最慢的）。
         *    节省近一半时间。
         *
         * 实现：
         *    1. 三个 supplyAsync 并行启动（指定线程池，pool 有3线程才能真并行）。
         *    2. allOf 等全部完成。
         *    3. 各自 join 取结果合并。
         *
         * 为什么指定线程池？
         *    默认 commonPool 线程数=CPU核数-1，任务可能排队而非真并行。
         *    独立线程池保证并发度，且隔离（不污染公共池）。
         *
         * 为什么并行快？
         *    三个任务相互独立（IO 等待为主），并行执行时 CPU 在一个任务等待时跑别的，
         *    总耗时≈最慢任务，而非累加。
         *
         * 实际应用：
         *    - 微服务聚合：一个接口调多个下游，并行查后聚合（BFF 模式）。
         *    - 列表页：并行查商品、评论、推荐。
         *
         * ⚠️ 注意：
         *    - allOf 一个失败 → 整体异常（fast-fail），用 handle 处理部分失败。
         *    - 线程池要关闭（shutdown），否则 JVM 不退出。
         *    - 并行任务数受线程池大小限制（IO 密集可多些，注意下游限流）。
         *
         * 💡 进阶：
         *    - 超时：orTimeout(timeout)（JDK 9+）或 completeOnTimeout 给默认值。
         *    - 熔断/降级：失败时返回降级数据（handle 实现）。
         *    - 响应式：WebFlux 用 Reactor（Mono/Flux），比 CompletableFuture 更强大。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习3 辅助方法（返回 CF）====================
    static CompletableFuture<Integer> fetchUserId(int id) {
        return CompletableFuture.supplyAsync(() -> { sleep(30); return id; });
    }
    static CompletableFuture<String> fetchUserName(int id) {
        return CompletableFuture.supplyAsync(() -> { sleep(40); return "用户" + id; });
    }

    // ==================== 练习6 串行辅助 ====================
    static String fetch(long ms, String result) { sleep(ms); return result; }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
