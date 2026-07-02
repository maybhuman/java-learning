/**
 * 答案与详细讲解：NIO
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

public class Sol22 {

    public static void main(String[] args) throws IOException {

        // ==================== 练习1：Buffer 基本操作 ====================
        System.out.println("========== 练习1 ==========");
        ByteBuffer buf = ByteBuffer.allocate(1024);
        buf.put("Hello NIO".getBytes(StandardCharsets.UTF_8));
        System.out.println("写入后: cap=" + buf.capacity() + " pos=" + buf.position() + " limit=" + buf.limit());

        buf.flip();   // 写→读：limit=position, position=0
        System.out.println("flip后: cap=" + buf.capacity() + " pos=" + buf.position() + " limit=" + buf.limit());

        StringBuilder sb = new StringBuilder();
        while (buf.hasRemaining()) {
            sb.append((char) buf.get());
        }
        System.out.println("读出: " + sb);   // Hello NIO

        buf.clear();   // 读→写：position=0, limit=capacity
        System.out.println("clear后: cap=" + buf.capacity() + " pos=" + buf.position() + " limit=" + buf.limit());

        /*
         * 📚 Buffer 核心属性与状态转换：
         *
         * capacity：容量，不变。
         * position：当前读写位置。
         * limit：读写上限。
         *
         * 状态：
         *    写模式：pos=0, limit=cap。put 时 pos 前进。
         *    flip（写→读）：limit=原pos, pos=0。get 从头读到 limit。
         *    clear（读→写）：pos=0, limit=cap。回到初始写模式。
         *    compact（读→写但保留未读）：把未读数据移到开头，pos=未读数, limit=cap。
         *
         * ⚠️ 不 flip 直接读会怎样？
         *    position 在末尾（已写完），hasRemaining=false，读不到任何数据！
         *    这是 NIO 最易错点：写完要读必须 flip。
         *
         * 对比传统 IO：
         *    传统 IO 流直接读写，无"模式切换"概念。
         *    Buffer 引入"模式"是为一块内存复用（先写后读），需显式切换。
         *
         * 💡 口诀：写→读 flip，读→写 clear（或 compact 保留未读）。
         */


        // ==================== 练习2：FileChannel + Buffer 复制 ====================
        System.out.println("\n========== 练习2 ==========");
        Files.write(Paths.get("ex22_src.txt"), "FileChannel 复制测试".getBytes(StandardCharsets.UTF_8));

        try (FileChannel in = FileChannel.open(Paths.get("ex22_src.txt"), StandardOpenOption.READ);
             FileChannel out = FileChannel.open(Paths.get("ex22_dst.txt"),
                     StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            ByteBuffer b = ByteBuffer.allocate(1024);
            while (in.read(b) != -1) {   // Channel → Buffer
                b.flip();                // 切读模式
                out.write(b);             // Buffer → Channel
                b.clear();                // 切回写模式
            }
        }
        System.out.println("复制后内容: " + Files.readString(Paths.get("ex22_dst.txt")));

        /*
         * 📚 Channel + Buffer 模式：
         *
         * 1. in.read(buf)：从 Channel 读数据到 Buffer，返回读取字节数，-1 表示末尾。
         * 2. 每次循环：read → flip → write → clear。
         *    - read 后 position 在末尾，flip 切到读模式才能 write。
         *    - write 后 position 移动，clear 重置为写模式供下次 read。
         *
         * 3. 这里 flip/clear 是必须的，少一个就读不到或写不进。
         *
         * 对比传统字节流复制：
         *    传统：while((len=fis.read(buf))!=-1) fos.write(buf,0,len);
         *    传统没有"模式"概念，用 len 记录实际读取长度。
         *    NIO 用 Buffer 的 position/limit 状态管理，需 flip/clear。
         *
         * ⚠️ 注意：write 后若未读完（buf 还有数据没写到 Channel），
         *    用 compact 而非 clear（clear 会丢未写数据）。
         *    通常循环里 write 会写完（Channel 写到阻塞），clear 即可。
         */


        // ==================== 练习3：transferTo 零拷贝 ====================
        System.out.println("\n========== 练习3 ==========");
        try (FileChannel in = FileChannel.open(Paths.get("ex22_src.txt"), StandardOpenOption.READ);
             FileChannel out = FileChannel.open(Paths.get("ex22_zero.txt"),
                     StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            long transferred = in.transferTo(0, in.size(), out);
            System.out.println("零拷贝传输字节数: " + transferred);
        }

        /*
         * 📚 transferTo 零拷贝：
         *
         * 1. transferTo(position, count, target)：把数据直接传到目标 Channel。
         * 2. 零拷贝原理：
         *    传统 read/write：磁盘→内核缓冲→用户空间Buffer→内核socket缓冲→网卡（4次拷贝，2次系统调用）
         *    transferTo/sendfile：磁盘→内核缓冲→网卡（2次拷贝，1次系统调用，甚至 DMA 直接传）
         *    数据不经用户态，省去"拷贝到用户Buffer"和"系统调用"开销。
         *
         * 3. 适用大文件复制/传输（如文件服务器、Kafka 发送消息）。
         *
         * 4. 限制：单次 transferTo 受操作系统限制（如 Linux 约 8MB），
         *    超大文件需循环 transferTo 偏移量。
         *
         * 💡 Kafka、Netty 都用 transferTo/sendfile 实现高性能传输。
         *
         * ⚠️ 注意：transferTo 是 Channel 到 Channel，不能直接到普通 OutputStream。
         *    对接到网络时用 SocketChannel。
         */


        // ==================== 练习4：Files/Path 简洁 API ====================
        System.out.println("\n========== 练习4 ==========");
        Path p = Paths.get("ex22_lines.txt");
        Files.write(p, List.of("第一行", "第二行 abc", "第三行"));

        List<String> lines = Files.readAllLines(p);
        System.out.println("读取: " + lines);

        Path copy = Paths.get("ex22_copy.txt");
        Files.copy(p, copy, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("复制后大小: " + Files.size(copy) + " 字节");
        Files.delete(copy);
        System.out.println("已删除 copy, 存在? " + Files.exists(copy));

        /*
         * 📚 NIO.2 Path/Files：
         *
         * Path：替代 String 路径，提供 resolve/normalize/relativize 等安全操作。
         *    Paths.get("a.txt") 创建 Path。
         *
         * Files：全静态方法，一行完成传统 IO 几十行：
         *    write/readAllBytes/readAllLines：一行读写
         *    copy/move/delete：文件操作
         *    size/exists/isDirectory：信息查询
         *    list/walk：遍历目录
         *
         * 对比传统 File 类：
         *    File 类 API 繁琐、错误处理差（返回 boolean 而非抛异常）、不支持符号链接。
         *    NIO.2 Files 抛异常、API 简洁、功能完整。新代码一律用 Path/Files。
         *
         * ⚠️ readAllLines 把整个文件读入内存，大文件用 Files.lines（流式，见练习5）。
         */


        // ==================== 练习5：Files.lines 流式读 ====================
        System.out.println("\n========== 练习5 ==========");
        try (Stream<String> s = Files.lines(p, StandardCharsets.UTF_8)) {
            long count = s.filter(l -> l.length() > 1).count();
            System.out.println("长度>1 的行数: " + count);
        }

        /*
         * 📚 Files.lines vs readAllLines：
         *
         * readAllLines：一次性读全部行到 List，大文件占满内存。
         * Files.lines：返回 Stream<String>，懒加载，逐行处理，内存友好。
         *
         * Stream 优势：
         *    - 懒求值：filter/map 不立即执行，终端操作（count/forEach）才触发
         *    - 可链式：filter().map().collect()
         *    - 并行：.parallel() 可并行处理（注意线程安全）
         *
         * ⚠️ Files.lines 返回的 Stream 持有文件句柄，必须 try-with-resources 关闭！
         *    否则资源泄漏。这是常见坑。
         *
         * 💡 大文件处理首选 Files.lines + Stream，避免 OOM。
         */


        // ==================== 练习6：综合 - 文件信息统计 ====================
        System.out.println("\n========== 练习6 ==========");
        long[] info = fileInfo("ex22_lines.txt");
        System.out.println("字节数: " + info[0] + ", 行数: " + info[1] + ", 字符数: " + info[2]);

        /*
         * 📚 综合：NIO 文件信息统计
         *
         * 1. Files.size：字节数，O(1)（查文件系统元数据）。
         * 2. Files.lines + Stream：流式统计行数、字符数，大文件不占内存。
         * 3. 字符数 = 每行 length 累加（String.length 是 char 数，非字节数）。
         *
         * 对比：
         *    字节数（Files.size）：磁盘占用，与编码无关。
         *    字符数（char 数）：内存中 char 数，与编码无关。
         *    两者不同：UTF-8 中文 3 字节但 1 字符。
         *
         * 💡 这类统计是 wc 命令的功能。NIO.2 + Stream 让 Java 实现简洁高效。
         *
         * 扩展：
         *    - 并行统计大文件：Files.lines().parallel()（注意顺序性操作如 count 安全）
         *    - 遍历目录树：Files.walk(dir) 递归遍历
         *    - 监听目录变化：WatchService
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习6 ====================
    static long[] fileInfo(String path) throws IOException {
        long bytes = Files.size(Paths.get(path));
        long lines = 0, chars = 0;
        try (Stream<String> s = Files.lines(Paths.get(path), StandardCharsets.UTF_8)) {
            // 用数组在 lambda 中累加（lambda 要求 effectively final，数组绕过）
            // 或用 mutable counter，这里用 AtomicLong
            java.util.concurrent.atomic.AtomicLong lc = new java.util.concurrent.atomic.AtomicLong();
            java.util.concurrent.atomic.AtomicLong cc = new java.util.concurrent.atomic.AtomicLong();
            s.forEach(line -> { lc.incrementAndGet(); cc.addAndGet(line.length()); });
            lines = lc.get();
            chars = cc.get();
        }
        return new long[]{bytes, lines, chars};
    }
}
