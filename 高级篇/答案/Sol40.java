/**
 * 答案与详细讲解：网络编程 - Socket
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 * 说明：服务器-客户端在同进程用线程模拟，端口用 0 自动分配避免冲突
 */

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class Sol40 {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：TCP 回显服务器 ====================
        System.out.println("========== 练习1 ==========");
        try (ServerSocket server = new ServerSocket(0)) {   // 0=自动分配端口
            int port = server.getLocalPort();
            System.out.println("服务器监听端口: " + port);

            // 服务器线程：accept 并回显
            Thread serverThread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    OutputStream out = client.getOutputStream();
                    String line = reader.readLine();   // 读一行请求
                    System.out.println("服务器收到: " + line);
                    out.write(("ECHO: " + line + "\n").getBytes(StandardCharsets.UTF_8));
                    out.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            serverThread.start();

            // 客户端：连接并发送
            try (Socket socket = new Socket("127.0.0.1", port)) {
                OutputStream out = socket.getOutputStream();
                out.write("Hello\n".getBytes(StandardCharsets.UTF_8));
                out.flush();
                socket.shutdownOutput();   // 告诉服务器发送完毕

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                System.out.println("客户端收到: " + reader.readLine());
            }
            serverThread.join();
        }

        /*
         * 📚 TCP Socket 编程：
         *
         * 服务器端：
         *    1. ServerSocket(port)：绑定端口监听（port=0 自动分配可用端口）。
         *    2. accept()：阻塞，等待客户端连接，返回 Socket。
         *    3. 通过 Socket 的 InputStream/OutputStream 读写。
         *
         * 客户端：
         *    1. new Socket(host, port)：发起连接（三次握手）。
         *    2. getOutputStream/getInputStream 读写。
         *    3. shutdownOutput：告诉对方"我发送完毕"（半关闭）。
         *
         * 端口 0：让 OS 自动分配可用端口，避免冲突（本例演示用）。
         *    生产指定固定端口（如 8080）。
         *
         * shutdownOutput 的作用：
         *    TCP 是双向的。客户端写完不 shutdownOutput，服务器 read 会阻塞
         *    （以为还有数据）。shutdownOutput 发 FIN，服务器 read 返回（EOF）。
         *    客户端仍可读服务器响应（半关闭：写关闭，读开放）。
         *
         * 流的编码：
         *    网络传字节，文本用 InputStreamReader/Writer 指定 UTF-8。
         *    BufferedReader.readLine 按行读（直到 \n）。
         *
         * try-with-resources：
         *    Socket/ServerSocket 都 AutoCloseable，自动关闭（含底层流）。
         *    不用 finally 手动 close。
         *
         * ⚠️ 注意：
         *    - 本例服务器处理一个客户端就结束（演示）。
         *    - 真实服务器循环 accept 处理多个客户端（见练习2）。
         *    - 客户端发送要 flush（流可能缓冲）。
         *
         * 💡 客户端-服务器在同进程用线程模拟，便于演示。
         *    真实部署服务器和客户端在不同进程/机器。
         */


        // ==================== 练习2：多线程服务器 ====================
        System.out.println("\n========== 练习2 ==========");
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            ExecutorService pool = Executors.newFixedThreadPool(3);

            // 服务器：循环 accept，线程池处理
            Thread serverThread = new Thread(() -> {
                for (int i = 0; i < 3; i++) {
                    try {
                        Socket client = server.accept();
                        pool.submit(() -> handleClient(client));
                    } catch (IOException e) { e.printStackTrace(); }
                }
            });
            serverThread.start();

            // 3 个客户端并发连接
            for (int i = 0; i < 3; i++) {
                final int id = i;
                new Thread(() -> {
                    try (Socket socket = new Socket("127.0.0.1", port)) {
                        socket.getOutputStream().write(("Client" + id + "\n").getBytes(StandardCharsets.UTF_8));
                        socket.getOutputStream().flush();
                        socket.shutdownOutput();
                        // 读响应
                        BufferedReader r = new BufferedReader(
                                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                        System.out.println("Client" + id + " 收到: " + r.readLine());
                    } catch (IOException e) { e.printStackTrace(); }
                }).start();
            }
            serverThread.join();
            pool.shutdown();
            pool.awaitTermination(2, TimeUnit.SECONDS);
        }

        /*
         * 📚 多线程服务器：
         *
         * 单线程服务器一次处理一个客户端（accept 后处理完才接下一个），
         *    多客户端排队，效率低。
         *
         * 多线程方案：每个连接用线程处理。
         *    while(true){
         *        Socket client = server.accept();
         *        new Thread(()->handle(client)).start();   // 每连接一线程
         *    }
         *
         * 用线程池（推荐）：
         *    pool.submit(()->handle(client))，控制线程数，复用线程。
         *
         * BIO 多线程的局限：
         *    每连接一线程，连接数多时线程爆炸（每线程约1MB栈，1万连接=10GB）。
         *    这就是 C10K 问题——BIO 难以应对万级连接。
         *
         * 解决：NIO（Selector 多路复用，一个线程管多个连接）。
         *    Netty 基于 NIO，高并发首选。
         *
         * 线程池大小：
         *    CPU 密集：核心数+1
         *    IO 密集（如网络等待）：核心数×2 或更多（等待时不占CPU）
         *    本例 pool=3 处理3客户端。
         *
         * ⚠️ 注意：
         *    - accept 循环要能退出（本例固定3次，生产用 while(true)+优雅关闭）。
         *    - 线程池用完 shutdown，否则 JVM 不退出。
         *    - handleClient 要正确关闭 client socket。
         *
         * 💡 高并发演进：BIO 多线程 → 线程池 BIO → NIO 多路复用 → Reactor（Netty）。
         *    见 22 课 NIO、29 课 CompletableFuture 异步。
         *
         * 扩展：Reactor 模式
         *    Netty 用 Reactor：主线程 accept，工作线程处理 IO。
         *    单线程 Reactor（一个线程全做）→ 多线程 Reactor（工作线程池）→ 主从 Reactor。
         *    这些都是 NIO 多路复用的演进。
         *
         * handleClient 见下方方法。
         */


        // ==================== 练习3：发送接收多行 ====================
        System.out.println("\n========== 练习3 ==========");
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread st = new Thread(() -> {
                try (Socket client = server.accept()) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    int lines = 0;
                    String line;
                    while ((line = reader.readLine()) != null) lines++;   // 读到 EOF（客户端 shutdownOutput）
                    client.getOutputStream().write(("行数: " + lines + "\n").getBytes(StandardCharsets.UTF_8));
                    client.getOutputStream().flush();
                } catch (IOException e) { e.printStackTrace(); }
            });
            st.start();

            try (Socket socket = new Socket("127.0.0.1", port)) {
                OutputStream out = socket.getOutputStream();
                out.write("第一行\n第二行\n第三行\n".getBytes(StandardCharsets.UTF_8));
                out.flush();
                socket.shutdownOutput();   // 结束发送，服务器 readLine 读到 null(EOF)
                BufferedReader r = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                System.out.println("服务器返回: " + r.readLine());
            }
            st.join();
        }

        /*
         * 📚 多行传输与 EOF：
         *
         * readLine 循环读直到 null：
         *    while((line=reader.readLine())!=null) ...
         *    readLine 返回 null 表示流结束（对端 shutdownOutput 或 close）。
         *
         * 客户端 shutdownOutput：
         *    发送完多行后 shutdownOutput，服务器 readLine 读到 null(EOF)，知道发送结束。
         *    若不 shutdownOutput，服务器 readLine 阻塞等待更多数据（死锁）。
         *
         * 粘包/半包问题：
         *    TCP 是字节流，无消息边界。发 "A\nB\n" 和 "A\n"+"B\n" 服务器收到可能一样。
         *    多次 send 可能合并（粘包），一次 send 可能被拆（半包）。
         *
         *    解决消息边界：
         *    1. 固定长度：每消息固定字节。
         *    2. 分隔符：用 \n 等特殊字符分隔（本例）。
         *    3. 长度前缀：先发长度 N，再发 N 字节（最通用，如 protobuf/HTTP chunked）。
         *
         *    readLine 用 \n 分隔，天然解决行边界（但消息内不能有 \n）。
         *    生产协议用长度前缀（如 Netty LengthFieldBasedFrameDecoder）。
         *
         * ⚠️ 注意：
         *    - readLine 阻塞，必须有 EOF 或换行才能返回。
         *    - 客户端不 shutdownOutput 会导致服务器死等。
         *    - 大数据流式处理，避免一次性读入内存。
         *
         * 💡 自定义协议设计要考虑边界、编解码、版本、扩展。
         *    或直接用现成协议（HTTP/gRPC/MQTT）省心。
         *
         * 扩展：对象传输
         *    序列化对象→字节→Socket 传输→反序列化（见 21 课序列化）。
         *    或用 JSON/Protobuf 编码。
         */


        // ==================== 练习4：超时设置 ====================
        System.out.println("\n========== 练习4 ==========");
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            // 服务器 accept 但不回复（模拟卡住）
            Thread st = new Thread(() -> {
                try (Socket client = server.accept()) {
                    Thread.sleep(2000);   // 不回复，模拟卡住
                } catch (Exception e) { e.printStackTrace(); }
            });
            st.start();

            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress("127.0.0.1", port), 1000);   // 连接超时1s
                socket.setSoTimeout(500);   // 读超时500ms
                try {
                    socket.getInputStream().read();   // 服务器不回复
                } catch (SocketTimeoutException e) {
                    System.out.println("读超时（预期）: " + e.getMessage());
                }
            }
            st.join();
        }

        /*
         * 📚 超时设置：
         *
         * 1. 连接超时（connect timeout）：
         *    socket.connect(new InetSocketAddress(host, port), timeoutMs)
         *    超时未连上抛 SocketTimeoutException。
         *    避免连接慢的服务器永久阻塞。
         *
         * 2. 读超时（SO_TIMEOUT）：
         *    socket.setSoTimeout(timeoutMs)
         *    read 阻塞超时抛 SocketTimeoutException。
         *    避免服务器不回复时永久等待。
         *
         * 为什么必须设超时？
         *    网络不可靠——服务器可能宕机、网络拥塞、对方不回复。
         *    不设超时，read/connect 永久阻塞，线程卡死，资源泄漏。
         *    设超时让调用方能感知异常、重试或放弃。
         *
         * 超时选择：
         *    连接超时：几秒（如3s），连接慢通常有问题。
         *    读超时：根据业务（如HTTP 30s，长连接可更长）。
         *    太短误判，太长卡住。
         *
         * ⚠️ SocketTimeoutException 是可恢复的（连接还活着，只是这次超时），
         *    可重试或放弃，不一定 close。
         *
         * 💡 生产：
         *    - HTTP 客户端设连接+读超时（HttpClient/JDK11+ 内置）。
         *    - 数据库连接池设超时。
         *    - RPC 框架（gRPC/Dubbo）设调用超时。
         *    超时是分布式系统健壮性的基础（防止级联故障）。
         *
         * 扩展：熔断器
         *    超时多后熔断（暂停调用），防止雪崩。
         *    Sentinel/Hystrix/Resilience4j。
         *
         * ⚠️ 本例服务器 sleep 2s 不回复，客户端读超时 500ms 触发。
         *    生产服务器应正常响应，超时是异常保护。
         *
         * 注意：connect(timeout) 是 Socket 空参构造 + connect 方法。
         *    new Socket(host,port) 会阻塞连接（无超时参数），不推荐。
         *    用 new Socket()+connect(addr,timeout) 设连接超时。
         */


        // ==================== 练习5：UDP 数据报 ====================
        System.out.println("\n========== 练习5 ==========");
        try (DatagramSocket server = new DatagramSocket(0)) {
            int port = server.getLocalPort();
            Thread st = new Thread(() -> {
                try {
                    byte[] buf = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    server.receive(packet);   // 阻塞接收
                    String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                    System.out.println("UDP 服务器收到: " + msg + " 来自 " + packet.getSocketAddress());
                } catch (IOException e) { e.printStackTrace(); }
            });
            st.start();

            // 客户端发送
            try (DatagramSocket client = new DatagramSocket()) {
                byte[] data = "Hello UDP".getBytes(StandardCharsets.UTF_8);
                DatagramPacket packet = new DatagramPacket(data, data.length,
                        new InetSocketAddress("127.0.0.1", port));
                client.send(packet);
                System.out.println("UDP 客户端已发送");
            }
            st.join();
        }

        /*
         * 📚 UDP 数据报（DatagramSocket）：
         *
         * UDP 无连接，直接发送数据报（DatagramPacket）。
         *
         * 服务器：
         *    DatagramSocket server = new DatagramSocket(port);   // 绑定端口
         *    DatagramPacket packet = new DatagramPacket(buf, buf.length);
         *    server.receive(packet);   // 阻塞接收数据报
         *    packet.getData() / getLength() / getSocketAddress() 获取数据和来源
         *
         * 客户端：
         *    DatagramSocket client = new DatagramSocket();   // 不需绑定端口（自动）
         *    DatagramPacket packet = new DatagramPacket(data, data.length, addr);
         *    client.send(packet);   // 发送
         *
         * DatagramPacket：数据 + 目标地址（IP+端口）。
         *    接收时填入来源地址，发送时指定目标地址。
         *
         * TCP vs UDP 编程：
         *    TCP：Socket/ServerSocket，流式（InputStream/OutputStream），可靠有序。
         *    UDP：DatagramSocket，数据报（DatagramPacket），无连接不保证。
         *
         * UDP 适用：
         *    - DNS 查询（小数据、快）
         *    - 视频/语音流（丢包可容忍）
         *    - 游戏同步（实时性 > 可靠性）
         *    - 广播/多播（一对多）
         *
         * UDP 不可靠：
         *    - 可能丢包（不重传）
         *    - 可能乱序（不排序）
         *    - 可能重复
         *    需要可靠性的应用自己实现（如 QUIC 在 UDP 上实现可靠传输）。
         *
         * ⚠️ 注意：
         *    - UDP 数据报有大小限制（一般 < 64KB，建议 MTU 1500 内）。
         *    - receive 阻塞，设超时 setSoTimeout。
         *    - 大数据用 TCP 分片，UDP 适合小数据报。
         *
         * 💡 DNS、DHCP、SNMP 等用 UDP（小请求快响应）。
         *    HTTP/3 (QUIC) 基于 UDP 实现可靠+多路复用。
         *
         * 扩展：多播（MulticastSocket）
         *    一对多发送，组播地址 224.0.0.0~239.255.255.255。
         *    用于流媒体、服务发现。
         *
         * BIO 同理：receive 阻塞。
         *    高并发 UDP 也可用 NIO 的 DatagramChannel + Selector。
         */


        // ==================== 练习6：简易 HTTP 服务器 ====================
        System.out.println("\n========== 练习6 ==========");
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread st = new Thread(() -> {
                try (Socket client = server.accept()) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    String requestLine = reader.readLine();   // "GET / HTTP/1.1"
                    System.out.println("HTTP 请求行: " + requestLine);
                    // 跳过请求头（读到空行）
                    while (reader.readLine() != null && !reader.readLine().isEmpty()) {}

                    // 返回 HTTP 响应
                    String body = "<h1>Hello from Java Server</h1>";
                    String response = "HTTP/1.1 200 OK\r\n" +
                            "Content-Type: text/html; charset=UTF-8\r\n" +
                            "Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length + "\r\n" +
                            "\r\n" + body;
                    client.getOutputStream().write(response.getBytes(StandardCharsets.UTF_8));
                    client.getOutputStream().flush();
                } catch (IOException e) { e.printStackTrace(); }
            });
            st.start();

            // 客户端发 HTTP 请求
            try (Socket socket = new Socket("127.0.0.1", port)) {
                String request = "GET / HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n";
                socket.getOutputStream().write(request.getBytes(StandardCharsets.UTF_8));
                socket.getOutputStream().flush();

                BufferedReader r = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                String line;
                while ((line = r.readLine()) != null) System.out.println(line);
            }
            st.join();
        }

        /*
         * 📚 简易 HTTP 服务器：
         *
         * HTTP 协议：
         *    请求：请求行（GET / HTTP/1.1）+ 请求头（Host: 等）+ 空行 + body
         *    响应：状态行（HTTP/1.1 200 OK）+ 响应头 + 空行 + body
         *    行分隔用 \r\n（HTTP 规范），头结束用空行 \r\n。
         *
         * 本例服务器：
         *    1. 读请求行（第一行）。
         *    2. 跳过请求头（读到空行）。
         *    3. 构造 HTTP 响应（状态行+头+body）。
         *    4. 注意 Content-Length 必须正确（body 字节数）。
         *
         * 客户端：
         *    发送 HTTP 请求（请求行+头+空行）。
         *    读取响应（状态行+头+body）。
         *
         * 真实 HTTP 服务器要处理：
         *    - 多种方法（GET/POST/PUT/DELETE）
         *    - 路由（/users /orders 等映射）
         *    - 请求参数（query/body）
         *    - 内容协商（Accept/Content-Type）
         *    - Cookie/Session/认证
         *    - 静态资源/模板渲染
         *    - 并发连接（线程池/NIO）
         *    - HTTPS（TLS）
         *    - Keep-Alive（连接复用）
         *
         *    这些 Tomcat/Jetty/Netty 等容器实现了。
         *    Spring Boot 内嵌 Tomcat，开发者只写 Controller。
         *
         * 💡 本例揭示了 HTTP 本质：基于 TCP 的文本协议。
         *    理解后看 Spring MVC（框架篇 56 课）就知它做了什么：
         *    解析 HTTP → 路由 → 参数绑定 → 调用 Controller → 序列化响应。
         *
         * Content-Length 重要性：
         *    客户端靠 Content-Length 知道 body 多长（否则不知何时读完）。
         *    或用 Transfer-Encoding: chunked（分块传输，长度未知时）。
         *
         * ⚠️ 注意：
         *    - HTTP 行用 \r\n（不是 \n），与 readLine 行为有关。
         *    - Content-Length 用字节长度（非字符长度，UTF-8 中文多字节）。
         *    - 真实 HTTP 用 HTTP 解析器（别手写解析）。
         *
         * 扩展：
         *    - JDK 18 内置简单 HTTP 服务器（com.sun.net.httpserver.HttpServer）。
         *    - 生产用 Spring Boot/Netty，不手写 HTTP 解析。
         *    - HTTPS 用 SSLSocket（TLS 加密）。
         *    - HTTP/2 多路复用、服务器推送（需 NIO/ALPN）。
         *
         * 💡 这就是 Web 服务器/框架的底层——
         *    Socket 接收 HTTP 文本，解析路由分发，返回 HTTP 响应。
         *    理解 Socket + HTTP 协议是看懂 Web 框架的基础。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习2 handleClient ====================
    static void handleClient(Socket client) {
        try (client;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            System.out.println(Thread.currentThread().getName() + " 处理: " + line);
            client.getOutputStream().write(("Hi " + line + "\n").getBytes(StandardCharsets.UTF_8));
            client.getOutputStream().flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
