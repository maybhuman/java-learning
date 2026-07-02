/**
 * 练习22：NIO
 *
 * 难度：★★★★☆
 * 预计用时：60分钟
 *
 * 学习目标：
 * 1. 掌握 Buffer 的 put/flip/get/clear
 * 2. 用 FileChannel + Buffer 读写文件
 * 3. 用 transferTo 零拷贝复制
 * 4. 用 Path/Files 简洁 API
 *
 * 提示：完成后对比 答案/Sol22.java，查看逐行讲解与多解法
 */

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class Ex22_NIO {

    public static void main(String[] args) throws IOException {

        // ==================== 练习1：Buffer 基本操作 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 分配 ByteBuffer(1024)
        // 2. put "Hello NIO".getBytes(UTF_8)
        // 3. flip 切换读模式，打印 capacity/position/limit
        // 4. 逐字节 get 打印字符
        // 5. clear 回到写模式
        //
        // 思考（写注释）：不 flip 直接读会怎样？

        // TODO: 在这里完成



        // ==================== 练习2：FileChannel + Buffer 复制 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 用 Files.write 先创建 src.txt 写 "FileChannel 复制测试"
        // 2. 用 FileChannel.open 打开 src(读) 和 dst(写)
        // 3. 用 ByteBuffer(1024) 循环：in.read(buf) → flip → out.write(buf) → clear
        // 4. 读回 dst.txt 验证
        //
        // 提示：StandardOpenOption.READ / CREATE / WRITE

        // TODO: 在这里完成



        // ==================== 练习3：transferTo 零拷贝 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 用 transferTo 把 src.txt 复制到 ex22_zero.txt
        // 2. 打印复制的字节数
        // 3. 思考：为什么 transferTo 比手写 read/write 快？

        // TODO: 在这里完成



        // ==================== 练习4：Files/Path 简洁 API ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. Files.write 写多行到 ex22_lines.txt（List<String>）
        // 2. Files.readAllLines 读回并打印
        // 3. Files.copy 复制到 ex22_copy.txt（REPLACE_EXISTING）
        // 4. Files.size 打印大小，Files.delete 删除 copy
        //
        // 提示：Files.write(path, List.of("a","b"))

        // TODO: 在这里完成



        // ==================== 练习5：Files.lines 流式读 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 用 Files.lines 读 ex22_lines.txt
        // 2. filter 出长度 >1 的行，count，打印
        // 3. 思考：为什么 Files.lines 比 readAllLines 更适合大文件？
        //
        // 提示：try-with-resources 关闭 Stream

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 文件信息统计 ====================
        System.out.println("\n========== 练习6 ==========");
        // 要求：
        // 1. 写方法 fileInfo(String path) 返回 [字节数, 行数, 字符数]
        // 2. 用 Files.size 取字节数，Files.lines 统计行数和字符数
        // 3. 在 ex22_lines.txt 上测试
        //
        // 提示：Files.lines 返回 Stream<String>，mapToInt 统计

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol22.java 查看逐行讲解与多解法");
    }
}
