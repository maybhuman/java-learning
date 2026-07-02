/**
 * 练习40：网络编程 - Socket
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握 ServerSocket/Socket 的 BIO 编程
 * 2. 实现客户端-服务器通信
 * 3. 理解多线程服务器与超时
 * 4. 了解 UDP 数据报
 *
 * 提示：完成后对比 答案/Sol40.java，查看逐行讲解与多解法
 * 注意：服务器-客户端在同进程用线程模拟，端口动态选取
 */

public class Ex40_Socket {

    public static void main(String[] args) throws Exception {

        // ==================== 练习1：TCP 回显服务器 ====================
        System.out.println("========== 练习1 ==========");
        // 场景：服务器接收客户端消息并回显
        // 要求：
        // 1. ServerSocket 监听（端口0自动分配）
        // 2. 线程启动服务器 accept，客户端连接发送 "Hello"
        // 3. 服务器收到回显，客户端打印响应
        //
        // 提示：server.getLocalPort() 取端口；shutdownOutput 结束发送

        // TODO: 在这里完成



        // ==================== 练习2：多线程服务器 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 服务器用线程池处理多客户端
        // 2. 模拟 3 个客户端并发连接
        // 3. 服务器为每个客户端打印处理线程名
        //
        // 提示：pool.submit(() -> handle(client))

        // TODO: 在这里完成



        // ==================== 练习3：客户端发送接收 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 客户端发送多行文本到服务器
        // 2. 服务器统计行数并返回
        // 3. 客户端打印服务器返回的统计
        //
        // 提示：用换行符分隔，BufferedReader readLine

        // TODO: 在这里完成



        // ==================== 练习4：超时设置 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. Socket 设置 connectTimeout（SO_TIMEOUT 读超时）
        // 2. 演示读超时抛 SocketTimeoutException
        // 3. 思考：为什么必须设超时？

        // TODO: 在这里完成



        // ==================== 练习5：UDP 数据报 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. DatagramSocket 服务端监听
        // 2. DatagramSocket 客户端发送 DatagramPacket
        // 3. 服务端接收并打印
        //
        // 提示：DatagramPacket 含数据+地址

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 简易 HTTP 服务器 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：解析 HTTP 请求行，返回简单响应
        // 要求：
        // 1. ServerSocket 监听
        // 2. 读取请求第一行（如 "GET / HTTP/1.1"）
        // 3. 返回 HTTP 响应（状态行+空行+body）
        // 4. 客户端用 Socket 发 HTTP 请求，打印响应
        //
        // 思考：真实 HTTP 服务器要处理什么？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol40.java 查看逐行讲解与多解法");
    }
}
