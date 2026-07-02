/**
 * 练习19：IO流 - 字节流
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 掌握 FileInputStream/FileOutputStream 读写
 * 2. 理解 Buffered 装饰器与性能
 * 3. 掌握 try-with-resources
 * 4. 实现文件复制/分割合并
 *
 * 提示：完成后对比 答案/Sol19.java，查看逐行讲解与多解法
 * 注意：练习会创建临时文件，可手动清理
 */

import java.io.*;
import java.nio.charset.StandardCharsets;

public class Ex19_ByteStream {

    public static void main(String[] args) throws IOException {

        // ==================== 练习1：写文件 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 用 FileOutputStream 写 "Hello IO\n第二行" 到 ex19_out.txt（UTF-8）
        // 2. 用 try-with-resources 自动关闭
        //
        // 提示：fos.write("...".getBytes(StandardCharsets.UTF_8))

        // TODO: 在这里完成



        // ==================== 练习2：读文件 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 用 FileInputStream 读 ex19_out.txt，用 byte[] 缓冲批量读
        // 2. 转成字符串打印（new String(buf, 0, len, UTF_8)）
        //
        // 提示：while((len=fis.read(buf))!=-1)

        // TODO: 在这里完成



        // ==================== 练习3：文件复制 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 写方法 copyFile(String src, String dst)，用 byte[] 缓冲复制
        // 2. 把 ex19_out.txt 复制到 ex19_copy.txt，验证内容一致
        //
        // 提示：边读边写，byte[1024] 缓冲

        // TODO: 在这里完成



        // ==================== 练习4：缓冲流 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 用 BufferedOutputStream 写 100000 个字节到 ex19_buf.txt，计时
        // 2. 对比不用 Buffered（裸 FileOutputStream）同样写 100000 字节，计时
        // 3. 思考：为什么缓冲快？
        //
        // 提示：new BufferedOutputStream(new FileOutputStream(...))

        // TODO: 在这里完成



        // ==================== 练习5：try-with-resources 多资源 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 在一个 try-with-resources 里同时打开 FileInputStream 和 FileOutputStream
        // 2. 边读边写，实现复制（用 Buffered 包装两个流）
        // 3. 思考（写注释）：多资源的关闭顺序是什么？为什么？

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 文件分割与合并 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：把大文件分割成若干小分片，再合并还原
        // 要求：
        // 1. 写方法 splitFile(String src, String prefix, long chunkSize)：
        //    把 src 按 chunkSize 分成 prefix_1, prefix_2, ... 文件
        // 2. 写方法 mergeFiles(String[] parts, String dst)：按顺序合并
        // 3. 测试：创建一个含若干字节的文件，分割成 2 个分片，再合并，验证与原文件一致
        //
        // 提示：split 时循环读 chunkSize 字节写到分片；merge 时依次读各分片写到 dst

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol19.java 查看逐行讲解与多解法");
    }
}
