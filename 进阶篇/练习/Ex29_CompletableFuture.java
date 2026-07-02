/**
 * 练习29：CompletableFuture
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握 supplyAsync/runAsync 创建异步任务
 * 2. 掌握 thenApply/thenAccept/thenCompose 链式转换
 * 3. 掌握 thenCombine/allOf/anyOf 组合
 * 4. 掌握 exceptionally/handle 异常处理
 *
 * 提示：完成后对比 答案/Sol29.java，查看逐行讲解与多解法
 */

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Ex29_CompletableFuture {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：创建与取值 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. supplyAsync 异步返回 "Hello CF"，sleep 50ms 模拟耗时
        // 2. join 阻塞取值并打印
        // 3. 思考：join 和 get 区别？

        // TODO: 在这里完成



        // ==================== 练习2：转换链 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. supplyAsync 返回 "123"
        // 2. thenApply 转 Integer，再 thenApply ×2
        // 3. thenAccept 打印结果
        //
        // 提示：链式调用，一气呵成

        // TODO: 在这里完成



        // ==================== 练习3：thenCompose 扁平化 ====================
        System.out.println("\n========== 练习3 ==========");
        // 场景：先查用户ID，再按ID查用户名（两步都异步）
        // 要求：
        // 1. fetchUserId() 返回 CompletableFuture<Integer>
        // 2. fetchUserName(id) 返回 CompletableFuture<String>
        // 3. 用 thenCompose 串联，避免 CompletableFuture<CompletableFuture<String>>
        //
        // 思考：用 thenApply 会得到什么类型？

        // TODO: 在这里完成



        // ==================== 练习4：组合 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 两个独立任务：取用户名、取年龄
        // 2. thenCombine 合并成 "name(age岁)"
        // 3. 另：用 allOf 等两个任务都完成，join 后取各自结果
        //
        // 提示：thenCombine(f2, (r1,r2) -> ...)

        // TODO: 在这里完成



        // ==================== 练习5：异常处理 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. supplyAsync 抛 RuntimeException
        // 2. exceptionally 捕获，返回默认值 "恢复值"
        // 3. handle 演示正常+异常都处理
        // 4. 打印最终结果

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 并行查询聚合 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：并行查询用户信息、订单信息、积分信息，全部完成后合并展示
        // 要求：
        // 1. 三个异步任务：fetchUser/fetchOrders/fetchPoints（各 sleep 不同时间）
        // 2. 用 allOf 等全部完成
        // 3. join 后合并成一段展示文本
        // 4. 用自定义线程池（Executors.newFixedThreadPool）
        // 5. 打印总耗时，对比串行 vs 并行
        //
        // 提示：allOf(cf1,cf2,cf3).join() 后各自 join 取结果

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol29.java 查看逐行讲解与多解法");
    }
}
