/**
 * 答案与详细讲解：网络编程 - HTTP
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 * 说明：实网请求用 try-catch 包裹（网络/证书/可达性可能失败），保证程序可编译运行
 */

import java.net.URI;
import java.net.http.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class Sol41 {

    // 复用 HttpClient（连接池，别每次新建）
    static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：HttpClient GET ====================
        System.out.println("========== 练习1 ==========");
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/get"))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        try {
            HttpResponse<String> resp = CLIENT.send(req, HttpResponse.BodyHandlers.ofString());
            System.out.println("状态码: " + resp.statusCode());
            String body = resp.body();
            System.out.println("body 前100字符: " + (body.length() > 100 ? body.substring(0, 100) : body));
        } catch (Exception e) {
            System.out.println("请求失败（网络不可达等）: " + e.getClass().getSimpleName());
        }

        /*
         * 📚 HttpClient GET（JDK 11+）：
         *
         * 三步：
         *    1. HttpClient.newBuilder()...build()：构建客户端（版本、超时、连接池）。
         *    2. HttpRequest.newBuilder()...build()：构建请求（URI、头、方法、超时）。
         *    3. client.send(request, BodyHandler)：发送，返回 HttpResponse。
         *
         * BodyHandlers.ofString()：把响应体转 String。
         *    还有 ofByteArray/ofFile/ofInputStream（流式，大响应）。
         *
         * 状态码：resp.statusCode()（200/404/500 等）。
         * 响应体：resp.body()。
         *
         * 复用 HttpClient：
         *    HttpClient 内部有连接池，复用避免重复建连接。
         *    别每次请求 new HttpClient（浪费）。
         *    全局一个，或按配置分组。
         *
         * 超时：
         *    connectTimeout（HttpClient 级）：连接超时。
         *    timeout（HttpRequest 级）：请求超时（含读）。
         *    必设，防永久阻塞。
         *
         * ⚠️ 本例实网请求用 try-catch，网络不可达时友好提示，保证程序可运行。
         *    生产应有重试、熔断、降级（如返回缓存）。
         *
         * 💡 HttpClient 是 JDK 11+ 现代替代 HttpURLConnection，
         *    支持 HTTP/2、异步、连接池、清晰 API。
         *
         * 扩展：
         *    - HTTP/2 多路复用（一个连接多请求）。
         *    - HTTPS 自动（https:// 自动 TLS）。
         *    - 代理：HttpClient.proxy(ProxySelector)。
         *    - 认证：HttpClient.authenticator()。
         */


        // ==================== 练习2：POST JSON ====================
        System.out.println("\n========== 练习2 ==========");
        String json = "{\"name\":\"Alice\",\"age\":25}";
        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/post"))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .timeout(Duration.ofSeconds(5))
                .build();
        try {
            HttpResponse<String> resp = CLIENT.send(postReq, HttpResponse.BodyHandlers.ofString());
            System.out.println("POST 状态码: " + resp.statusCode());
            // httpbin 回显请求，能看到我们发的 json
            String body = resp.body();
            System.out.println("响应含发送数据? " + body.contains("Alice"));
        } catch (Exception e) {
            System.out.println("POST 失败: " + e.getClass().getSimpleName());
        }

        /*
         * 📚 HttpClient POST JSON：
         *
         * BodyPublishers.ofString(json, charset)：把字符串作为请求体。
         *    还有 ofByteArray/ofFile/ofInputStream。
         *
         * Content-Type: application/json：
         *    告诉服务器 body 是 JSON。
         *    charset=UTF-8 指定编码（中文重要）。
         *
         * POST 方法：.POST(BodyPublisher) 或 .method("POST", BodyPublisher)。
         *    GET 无 body：.GET() 或 .method("GET", noBody)。
         *
         * JSON 构造：
         *    本例手拼字符串（演示）。
         *    生产用 Jackson/Gson 序列化对象（见企业篇 50 课 Json）：
         *       String json = objectMapper.writeValueAsString(user);
         *    手拼易错（转义、嵌套），别用于生产。
         *
         * PUT/DELETE：
         *    .PUT(BodyPublisher) / .DELETE() / .method("PATCH", body)
         *
         * httpbin.org：测试用 API，回显请求数据，便于验证。
         *
         * ⚠️ 注意：
         *    - body 编码与 Content-Type charset 一致。
         *    - 大 body 用 ofFile/ofInputStream 流式，避免占内存。
         *    - multipart/form-data（文件上传）需 BoundaryBodyPublisher（HttpClient 无内置，用第三方或手拼）。
         *
         * 💡 RESTful 调用：
         *    GET 查、POST 增、PUT 改、DELETE 删。
         *    对应 CRUD，URL 表资源，方法表操作。
         *
         * 扩展：表单提交
         *    application/x-www-form-urlencoded：key=value&key2=value2，BodyPublishers.ofString(formEncoded)。
         *    或用 BodyPublishers.ofString + URLEncoder.encode。
         */


        // ==================== 练习3：状态码与响应头 ====================
        System.out.println("\n========== 练习3 ==========");
        HttpRequest notFoundReq = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/status/404"))
                .timeout(Duration.ofSeconds(5))
                .GET().build();
        try {
            HttpResponse<String> resp = CLIENT.send(notFoundReq, HttpResponse.BodyHandlers.ofString());
            System.out.println("状态码: " + resp.statusCode());   // 404
            // 遍历响应头
            resp.headers().map().forEach((k, v) -> System.out.println("  " + k + ": " + v));
            System.out.println("body: " + resp.body());
        } catch (Exception e) {
            System.out.println("请求失败: " + e.getClass().getSimpleName());
        }

        /*
         * 📚 状态码与响应头：
         *
         * 状态码：
         *    1xx 信息、2xx 成功(200)、3xx 重定向(301/302/304)、
         *    4xx 客户端错误(400/401/403/404)、5xx 服务端错误(500/502/503)
         *
         * 响应头：resp.headers().map() 返回 Map<String,List<String>>。
         *    常见头：
         *    - Content-Type：body 类型（application/json、text/html）
         *    - Content-Length：body 长度
         *    - Set-Cookie：设置 Cookie
         *    - Cache-Control：缓存策略
         *    - Location：重定向目标（3xx）
         *
         * 4xx 时 body 在哪？
         *    HttpClient：无论状态码，body 都在 resp.body()（ofString 处理所有响应）。
         *    HttpURLConnection：4xx/5xx 时 getInputStream 抛异常，要用 getErrorStream 读 body。
         *    这是 HttpClient 优于 HttpURLConnection 的一点——统一处理。
         *
         * 处理非 2xx：
         *    HttpClient 默认不抛异常（返回响应，含错误码）。
         *    需手动检查 statusCode()，按需抛业务异常或重试。
         *    （RestTemplate/WebClient 可配默认抛异常）
         *
         * ⚠️ 注意：
         *    - 别只看 body 不看状态码，错误响应 body 可能误导。
         *    - 重定向 3xx：HttpClient 默认自动跟随（followRedirects）。
         *    - Set-Cookie 多个同头，map 的 value 是 List。
         *
         * 💡 错误处理最佳实践：
         *    - 检查状态码，2xx 才算成功。
         *    - 4xx：客户端错误（参数/认证），重试无意义。
         *    - 5xx：服务端错误，可重试。
         *    - 超时/连接失败：网络问题，可重试+退避。
         *
         * 扩展：HTTP 重试
         *    幂等方法（GET/PUT/DELETE）可重试。
         *    POST 非幂等，重试需小心（可能重复创建）——加幂等键。
         *    Resilience4j/Spring Retry 提供重试+退避。
         */


        // ==================== 练习4：异步请求 ====================
        System.out.println("\n========== 练习4 ==========");
        HttpRequest asyncReq = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/get"))
                .timeout(Duration.ofSeconds(5)).GET().build();
        try {
            String body = CLIENT.sendAsync(asyncReq, HttpResponse.BodyHandlers.ofString())
                    .thenApply(HttpResponse::body)        // 响应 → body
                    .thenApply(b -> b.length() > 80 ? b.substring(0, 80) : b)  // 截断
                    .exceptionally(e -> "异常: " + e.getMessage())  // 异常处理
                    .join();   // 阻塞取结果（演示用，生产用回调）
            System.out.println("异步结果: " + body);
        } catch (Exception e) {
            System.out.println("异步失败: " + e.getClass().getSimpleName());
        }

        /*
         * 📚 异步请求 sendAsync：
         *
         * client.sendAsync(req, handler)：返回 CompletableFuture<HttpResponse>，非阻塞。
         *    thenApply：转换（响应→body）
         *    thenAccept：消费（打印）
         *    exceptionally：异常处理（返回恢复值）
         *    join/get：阻塞取结果（最后需要时）
         *
         * 异步优势：
         *    - 非阻塞：调用线程不等响应，能做别的。
         *    - 可组合：thenCompose 串联多请求、allOf 并发多请求。
         *    - 适合高并发：少量线程处理大量请求。
         *
         * 同步 vs 异步：
         *    同步 send：阻塞当前线程直到响应，简单但线程占用。
         *    异步 sendAsync：返回 CF，线程不阻塞，回调处理。
         *
         * 生产异步用法：
         *    - 不调 join（那又变阻塞），用 thenAccept 回调。
         *    - 多请求并发：allOf(cf1,cf2).thenAccept(...)
         *    - 串联依赖请求：cf1.thenCompose(r1 -> callApi2(r1))
         *
         * 详见 29 课 CompletableFuture（异步编排）。
         *
         * HttpClient 异步底层：
         *    用 NIO（非阻塞 IO），少量线程处理大量请求。
         *    比 BIO 每请求一线程高效。
         *
         * ⚠️ 注意：
         *    - exceptionally 捕获异常返回恢复值，避免 CF 静默失败。
         *    - join 抛 CompletionException（非受检），get 抛受检。
         *    - 异步链要设超时（orTimeout，JDK9+），避免永久挂起。
         *
         * 💡 微服务场景：
         *    一个接口需调多个下游，用 sendAsync + allOf 并行，
         *    总耗时≈最慢者而非累加（见 29 课综合）。
         *
         * 扩展：响应式 WebClient（Spring）
         *    Spring WebClient 基于 Reactor（Mono/Flux），比 CompletableFuture 更强大：
         *    - 背压、流式、操作符丰富
         *    - 适合响应式全栈（WebFlux）
         *    见框架篇 63 课 WebFlux。
         */


        // ==================== 练习5：HttpURLConnection（旧API） ====================
        System.out.println("\n========== 练习5 ==========");
        // HttpURLConnection 用法（注释为主，可选实网）
        // URL url = new URL("https://httpbin.org/get");
        // HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        // conn.setRequestMethod("GET");
        // conn.setRequestProperty("Accept", "application/json");
        // conn.setConnectTimeout(5000);
        // conn.setReadTimeout(5000);
        // int code = conn.getResponseCode();
        // InputStream is = (code < 400) ? conn.getInputStream() : conn.getErrorStream();
        // String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        // conn.disconnect();
        System.out.println("(HttpURLConnection 用法见注释，JDK 11+ 推荐用 HttpClient)");

        /*
         * 📚 HttpURLConnection（旧 API）：
         *
         * 用法：
         *    URL url = new URL("...");
         *    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
         *    conn.setRequestMethod("GET");
         *    conn.setRequestProperty("头", "值");
         *    conn.setConnectTimeout(ms);
         *    conn.setReadTimeout(ms);
         *    int code = conn.getResponseCode();
         *    InputStream is = conn.getInputStream();   // 2xx
         *    // 4xx/5xx 用 conn.getErrorStream()
         *    conn.disconnect();
         *
         * 为什么 HttpClient 优于 HttpURLConnection？
         *    1. API 笨重：URL.openConnection + 强转，构建器更清晰。
         *    2. 无连接池：每次新连接（或手动复用 keep-alive），HttpClient 内置连接池。
         *    3. 错误处理：4xx 时 getInputStream 抛异常，要 getErrorStream，麻烦；
         *       HttpClient 统一 body。
         *    4. 无 HTTP/2：HttpURLConnection 仅 HTTP/1.1。
         *    5. 无异步：HttpURLConnection 同步阻塞，HttpClient 支持 sendAsync。
         *    6. 无超时统一：connect/read 分开设，HttpClient 构建器统一。
         *
         * HttpURLConnection 适用：
         *    - JDK 11 之前（老项目）。
         *    - 极简场景不需 HTTP/2/异步。
         *
         * 现代选择：
         *    - JDK 11+：HttpClient（内置，推荐）。
         *    - Spring：RestTemplate（同步，较老）/ WebClient（异步，推荐）。
         *    - 通用：OkHttp（Android 常用）/ Apache HttpClient（企业常见）。
         *
         * ⚠️ HttpURLConnection 陷阱：
         *    - 4xx/5xx getInputStream 抛 IOException，要 getErrorStream 读错误 body。
         *    - POST 需 conn.setDoOutput(true) + 写 OutputStream。
         *    - 不 disconnect 可能连接泄漏。
         *
         * 💡 新项目 JDK 11+ 一律 HttpClient，别用 HttpURLConnection。
         *
         * 扩展：第三方库优势
         *    OkHttp：连接池、拦截器、gzip、缓存、HTTP/2，API 简洁。
         *    Apache HttpClient：成熟、功能全（连接池、重试、拦截器）。
         *    Spring WebClient：响应式、与 Spring 集成。
         *    选型看生态和需求，JDK 内置 HttpClient 够多数场景。
         */


        // ==================== 练习6：综合 - 调API解析JSON ====================
        System.out.println("\n========== 练习6 ==========");
        // 调 GitHub API 获取用户信息，提取 login 字段
        HttpRequest ghReq = HttpRequest.newBuilder()
                .uri(URI.create("https://api.github.com/users/octocat"))
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Java-Learning")   // GitHub API 要求 User-Agent
                .timeout(Duration.ofSeconds(5)).GET().build();
        try {
            HttpResponse<String> resp = CLIENT.send(ghReq, HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            // 简易提取 login 字段（生产用 Jackson）
            String login = extractJsonField(body, "login");
            System.out.println("GitHub 用户 login: " + login);
        } catch (Exception e) {
            System.out.println("GitHub API 调用失败: " + e.getClass().getSimpleName());
        }

        /*
         * 📚 综合：调 API + 解析 JSON：
         *
         * 步骤：
         *    1. HttpClient GET API。
         *    2. 检查状态码（2xx 成功）。
         *    3. 解析 JSON body 提取字段。
         *
         * 简易 JSON 字段提取（本例）：
         *    手写 indexOf + substring 找 "login":"value"。
         *    仅演示，生产绝不用（脆弱、不支持嵌套/转义）。
         *
         * 生产用 Jackson/Gson 解析：
         *    // Jackson
         *    ObjectMapper mapper = new ObjectMapper();
         *    JsonNode root = mapper.readTree(body);
         *    String login = root.get("login").asText();
         *
         *    // 或映射到对象
         *    GitHubUser user = mapper.readValue(body, GitHubUser.class);
         *    String login = user.getLogin();
         *
         *    Gson 类似：fromJson(body, GitHubUser.class)。
         *
         * Jackson vs Gson：
         *    Jackson：功能全、性能好、生态广（Spring 默认）、API 稍复杂。
         *    Gson：Google 出品、API 简洁、小项目好用。
         *    企业多用 Jackson（与 Spring 集成）。
         *
         * 完整调用封装：
         *    1. 构造请求（URL、方法、头、body）。
         *    2. 设超时、重试。
         *    3. 发送（同步/异步）。
         *    4. 检查状态码，处理错误。
         *    5. 解析 JSON 到对象。
         *    6. 异常处理（超时、4xx、5xx、JSON 解析）。
         *
         * 生产框架：
         *    - Spring RestTemplate/WebClient：封装 HTTP + JSON，声明式。
         *    - OpenFeign：接口式 HTTP 客户端（写接口，框架生成调用）。
         *    - Retrofit（OkHttp 生态）：类似 Feign。
         *    这些把 HttpClient + JSON 封装成业务友好的 API。
         *
         * ⚠️ 注意：
         *    - GitHub API 要求 User-Agent 头（否则 403）。
         *    - 限流：API 有速率限制，超限 429，需退避。
         *    - 认证：私有 API 需 Token（Authorization 头）。
         *    - 实网请求失败时 try-catch 友好提示（本例）。
         *
         * 💡 调外部 API 是微服务/集成的核心能力：
         *    - 调第三方 API（支付、地图、AI）。
         *    - 微服务间调用（RestTemplate/Feign）。
         *    - 爬虫/数据采集。
         *    理解 HTTP + JSON 是分布式开发基础。
         *
         * 扩展：API 网关
         *    微服务用网关统一鉴权、限流、监控（Spring Cloud Gateway）。
         *    服务间调用经网关或直连（服务发现 Nacos/Eureka + Feign）。
         *    见框架篇 64/65 课 Spring Cloud。
         *
         * 扩展：GraphQL/gRPC
         *    GraphQL：客户端指定要的字段，灵活查询。
         *    gRPC：基于 HTTP/2 + Protobuf，高性能 RPC。
         *    REST 仍是主流，gRPC 适合内部微服务高性能调用。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // 简易 JSON 字段提取（仅演示，生产用 Jackson/Gson）
    static String extractJsonField(String json, String field) {
        String key = "\"" + field + "\":\"";
        int start = json.indexOf(key);
        if (start < 0) return null;
        start += key.length();
        int end = json.indexOf("\"", start);
        return end > start ? json.substring(start, end) : null;
    }
}
