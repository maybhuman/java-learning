/**
 * 练习41：网络编程 - HTTP
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 掌握 HttpClient（JDK 11+）GET/POST
 * 2. 处理状态码、响应头、JSON
 * 3. 异步请求 sendAsync
 * 4. 了解 HttpURLConnection 旧 API
 *
 * 提示：完成后对比 答案/Sol41.java，查看逐行讲解与多解法
 * 注意：实网请求可能因网络/证书失败，答案含可编译的核心 + 真实调用示例（注释说明）
 */

import java.net.URI;
import java.net.http.*;

public class Ex41_HTTP {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：HttpClient GET ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. HttpClient 构建（HTTP2，超时5s）
        // 2. GET https://httpbin.org/get（或注释说明用其他可访问API）
        // 3. 打印状态码和 body 前100字符
        //
        // 提示：HttpResponse.BodyHandlers.ofString()

        // TODO: 在这里完成



        // ==================== 练习2：POST JSON ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. POST https://httpbin.org/post，body 是 JSON {"name":"Alice","age":25}
        // 2. Content-Type: application/json
        // 3. 打印响应
        //
        // 提示：BodyPublishers.ofString(json)

        // TODO: 在这里完成



        // ==================== 练习3：状态码与响应头 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 请求一个返回 404 的 URL（如 https://httpbin.org/status/404）
        // 2. 打印状态码
        // 3. 遍历响应头（headers().map()）
        // 4. 思考：4xx 时 body 在哪？

        // TODO: 在这里完成



        // ==================== 练习4：异步请求 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 用 sendAsync 发 GET，返回 CompletableFuture
        // 2. thenApply 取 body，thenAccept 打印
        // 3. join 等待完成
        //
        // 思考：异步相比同步的优势？

        // TODO: 在这里完成



        // ==================== 练习5：HttpURLConnection（旧API） ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求（写注释 + 可选实网）：
        // 1. 用 HttpURLConnection 发 GET
        // 2. 设 connectTimeout/readTimeout
        // 3. 思考：为什么 HttpClient 优于 HttpURLConnection？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 调API解析JSON ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：调用公开API获取数据并解析关键字段
        // 要求（写注释 + 可选实网）：
        // 1. GET 公开 JSON API（如 GitHub API 用户信息）
        // 2. 从 body 提取某字段（简易：用 indexOf/substring 或注释说明用 Jackson）
        // 3. 思考：生产怎么用 Jackson/Gson 解析？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol41.java 查看逐行讲解与多解法");
    }
}
