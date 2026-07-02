/**
 * 答案与详细讲解：IO流 - 字节流
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Sol19 {

    public static void main(String[] args) throws IOException {

        // ==================== 练习1：写文件 ====================
        System.out.println("========== 练习1 ==========");
        try (FileOutputStream fos = new FileOutputStream("ex19_out.txt")) {
            fos.write("Hello IO\n第二行".getBytes(StandardCharsets.UTF_8));
        }
        System.out.println("已写入 ex19_out.txt");

        /*
         * 📚 FileOutputStream 写文件：
         * 1. new FileOutputStream(path)：覆盖模式（文件已存在则清空）
         *    new FileOutputStream(path, true)：追加模式
         * 2. write(byte[])：写整个字节数组
         *    write(int)：写低 8 位（单字节）
         * 3. getBytes(StandardCharsets.UTF_8)：显式指定编码，避免平台默认编码不一致
         *
         * try-with-resources：try 块结束自动 close，即使异常也关。
         * 等价于 try-finally + fis.close()，但更简洁、不会漏关。
         */


        // ==================== 练习2：读文件 ====================
        System.out.println("\n========== 练习2 ==========");
        try (FileInputStream fis = new FileInputStream("ex19_out.txt")) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = fis.read(buf)) != -1) {
                System.out.print(new String(buf, 0, len, StandardCharsets.UTF_8));
            }
        }

        /*
         * 📚 FileInputStream 读文件：
         * 1. read(byte[])：读入缓冲，返回实际读取字节数，到末尾返回 -1
         * 2. new String(buf, 0, len, UTF_8)：把读到的字节按指定编码转字符串
         *    必须用实际读取长度 len，不能用 buf.length（末尾可能含上次的残留字节）
         *
         * ⚠️ 为什么用 byte[] 而非单字节 read()？
         *    单字节 read() 每次都系统调用，慢。byte[] 批量读减少系统调用次数。
         *    但 FileInputStream 本身无内部缓冲，最佳实践是包 BufferedInputStream。
         *
         * ⚠️ 字节流读中文：
         *    若一次读不满整字符（UTF-8 中文 3 字节），buf 边界可能切断字符 → 乱码。
         *    纯文本建议用字符流 Reader（下节课）。字节流适合二进制或配合完整读取。
         */


        // ==================== 练习3：文件复制 ====================
        System.out.println("\n========== 练习3 ==========");
        copyFile("ex19_out.txt", "ex19_copy.txt");
        System.out.println("复制完成，验证:");
        try (FileInputStream fis = new FileInputStream("ex19_copy.txt")) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = fis.read(buf)) != -1) {
                System.out.print(new String(buf, 0, len, StandardCharsets.UTF_8));
            }
        }

        /*
         * 📚 文件复制：边读边写
         * 1. 用 byte[1024] 缓冲：每次最多读 1024 字节，立即写出。
         * 2. 循环直到 read 返回 -1。
         * 3. 两个流都用 try-with-resources 自动关闭。
         *
         * 这是最基础的字节流复制。生产环境推荐：
         *    - 用 Buffered 包装（见练习4）
         *    - 或用 NIO FileChannel.transferTo（零拷贝，更快，见 NIO 课）
         *    - 或 Files.copy()（一行搞定）
         *
         * ⚠️ 陷阱：用 fis.read(buf) 后必须用 fos.write(buf, 0, len)，
         *    不能 write(buf)（最后一次可能写多余字节）。
         */


        // ==================== 练习4：缓冲流性能 ====================
        System.out.println("\n========== 练习4 ==========");
        int n = 100_000;

        long t1 = System.nanoTime();
        try (FileOutputStream fos = new FileOutputStream("ex19_raw.txt")) {
            for (int i = 0; i < n; i++) fos.write(i % 256);   // 裸流，每次系统调用
        }
        long t2 = System.nanoTime();
        System.out.println("裸流: " + (t2 - t1) / 1_000_000.0 + " ms");

        long t3 = System.nanoTime();
        try (BufferedOutputStream bos = new BufferedOutputStream(
                new FileOutputStream("ex19_buf.txt"))) {
            for (int i = 0; i < n; i++) bos.write(i % 256);   // 写缓冲，批量刷盘
        }
        long t4 = System.nanoTime();
        System.out.println("缓冲流: " + (t4 - t3) / 1_000_000.0 + " ms");

        /*
         * 📚 Buffered 为什么快：
         *
         * 裸 FileOutputStream.write(int)：
         *    每次都调用系统调用 write()，100000 次 = 100000 次用户态↔内核态切换，极慢。
         *
         * BufferedOutputStream.write(int)：
         *    写到内部 8KB 字节数组（内存），不触发系统调用。
         *    缓冲满时才一次 write 8KB 到磁盘。
         *    100000 次 write → 约 13 次刷盘（100000/8192），系统调用减少 99%。
         *
         * 装饰器模式：
         *    BufferedOutputStream 包装 FileOutputStream，对外仍是 OutputStream 接口，
         *    但内部加了缓冲。这是"不改接口增强功能"的经典。
         *
         * ⚠️ 注意：缓冲流必须 flush 或 close 才保证数据落盘。
         *    try-with-resources 的 close 会自动 flush。
         *    若中途程序崩溃未 close，缓冲区数据可能丢失。
         */


        // ==================== 练习5：多资源 try-with-resources ====================
        System.out.println("\n========== 练习5 ==========");
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream("ex19_out.txt"));
             BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream("ex19_buf2.txt"))) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = bis.read(buf)) != -1) {
                bos.write(buf, 0, len);
            }
        }
        System.out.println("复制完成 ex19_buf2.txt");

        /*
         * 📚 多资源 try-with-resources：
         *
         * 1. 多个资源用分号声明在 try() 内。
         * 2. 关闭顺序：逆序（后声明的先关）。
         *    即先 bos.close()（会先 flush 缓冲），再 bis.close()。
         *    符合"栈"语义：后开的资源依赖先开的，先关依赖方。
         *
         * 3. 任一资源 close 抛异常不影响其他资源关闭。
         *    主异常保留，close 异常用 addSuppressed 附加（getSuppressed 取）。
         *
         * 4. 都用 Buffered 包装，性能最佳。
         *
         * ⚠️ 常见错误：把 Buffered 声明在 try 外面再传进去，可能漏关。
         *    应直接 new BufferedXxx(new FileXxx(...)) 放 try() 内。
         */


        // ==================== 练习6：文件分割与合并 ====================
        System.out.println("\n========== 练习6 ==========");

        // 准备测试文件（写一些数据）
        try (FileOutputStream fos = new FileOutputStream("ex19_big.txt")) {
            for (int i = 0; i < 1000; i++) fos.write((i % 26 + 'A'));
        }

        // 分割成 400 字节一分片
        List<String> parts = splitFile("ex19_big.txt", "ex19_part", 400);
        System.out.println("分割为: " + parts);

        // 合并
        mergeFiles(parts.toArray(new String[0]), "ex19_merged.txt");
        System.out.println("合并完成 ex19_merged.txt");

        // 验证：比较原文件与合并文件字节数
        long origLen = new File("ex19_big.txt").length();
        long mergedLen = new File("ex19_merged.txt").length();
        System.out.println("原文件: " + origLen + " 字节, 合并: " + mergedLen + " 字节, 一致? " + (origLen == mergedLen));

        /*
         * 📚 文件分割与合并：
         *
         * 分割 splitFile：
         *    1. 循环读源文件，累计读取字节数。
         *    2. 每达到 chunkSize，关闭当前分片，开新分片。
         *    3. 用计数器标记分片序号。
         *
         * 合并 mergeFiles：
         *    1. 按分片顺序依次读取。
         *    2. 边读边写到目标文件。
         *
         * 应用场景：
         *    - 大文件传输（如分片上传到云存储）
         *    - 分卷压缩
         *    - 分布式文件系统（进阶实战项目）
         *
         * ⚠️ 注意点：
         *    - 分片大小应能整除或用最后一片处理剩余字节（本例最后一片 < chunkSize 是正常的）
         *    - 合并必须按分片顺序，否则内容错乱
         *    - 大文件用 Buffered 包装提升性能
         *
         * 扩展：带校验的分割（每片加 MD5/序号头），支持断点续传——见实战项目5。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习3 文件复制 ====================
    static void copyFile(String src, String dst) throws IOException {
        try (FileInputStream fis = new FileInputStream(src);
             FileOutputStream fos = new FileOutputStream(dst)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = fis.read(buf)) != -1) {
                fos.write(buf, 0, len);   // 必须用 len，不能用 buf.length
            }
        }
    }

    // ==================== 练习6 分割 ====================
    static List<String> splitFile(String src, String prefix, long chunkSize) throws IOException {
        List<String> parts = new ArrayList<>();
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(src))) {
            byte[] buf = new byte[(int) Math.min(chunkSize, 8192)];
            int partIndex = 1;
            int partLen = 0;
            String currentPart = prefix + "_" + partIndex;
            BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(currentPart));
            parts.add(currentPart);
            int len;
            while ((len = bis.read(buf, 0, (int) Math.min(buf.length, chunkSize - partLen))) != -1) {
                bos.write(buf, 0, len);
                partLen += len;
                if (partLen >= chunkSize) {
                    bos.close();
                    partIndex++;
                    currentPart = prefix + "_" + partIndex;
                    bos = new BufferedOutputStream(new FileOutputStream(currentPart));
                    parts.add(currentPart);
                    partLen = 0;
                }
            }
            bos.close();   // 关闭最后一个分片
        }
        return parts;
    }

    // ==================== 练习6 合并 ====================
    static void mergeFiles(String[] parts, String dst) throws IOException {
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(dst))) {
            byte[] buf = new byte[1024];
            for (String part : parts) {
                try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(part))) {
                    int len;
                    while ((len = bis.read(buf)) != -1) {
                        bos.write(buf, 0, len);
                    }
                }
            }
        }
    }
}
