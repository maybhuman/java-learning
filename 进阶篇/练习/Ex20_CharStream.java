/**
 * 练习20：IO流 - 字符流
 *
 * 难度：★★★☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 掌握 Reader/Writer 读写文本
 * 2. 理解字符编码，能指定 UTF-8 读写
 * 3. 用 BufferedReader 逐行处理
 * 4. 实现编码转换与文本统计
 *
 * 提示：完成后对比 答案/Sol20.java，查看逐行讲解与多解法
 */

import java.io.*;
import java.nio.charset.StandardCharsets;

public class Ex20_CharStream {

    public static void main(String[] args) throws IOException {

        // ==================== 练习1：写读中文 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 用 FileWriter 写 "你好，世界\nHello" 到 ex20.txt
        // 2. 用 FileReader 读回并打印（确认中文不乱码）
        //
        // 提示：FileWriter/FileReader 用平台默认编码

        // TODO: 在这里完成



        // ==================== 练习2：逐行读 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 用 BufferedReader 读 ex20.txt，readLine 逐行打印
        // 2. 同时统计行数
        //
        // 提示：while((line=br.readLine())!=null)

        // TODO: 在这里完成



        // ==================== 练习3：指定 UTF-8 编码 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 用 OutputStreamWriter(..., UTF_8) 写 "UTF-8 编码测试" 到 ex20_utf8.txt
        // 2. 用 InputStreamReader(..., UTF_8) 读回验证
        // 3. 思考（写注释）：为什么不用 FileReader 而要指定编码？
        //
        // 提示：包在 BufferedWriter/Reader 里更高效

        // TODO: 在这里完成



        // ==================== 练习4：文本文件复制 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 写方法 copyText(String src, String dst, Charset) 用字符流复制
        // 2. 复制 ex20_utf8.txt 到 ex20_copy.txt
        //
        // 提示：InputStreamReader 读 + OutputStreamWriter 写，指定同编码

        // TODO: 在这里完成



        // ==================== 练习5：编码转换 GBK→UTF-8 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 用 GBK 写 "中文内容" 到 ex20_gbk.txt（模拟旧文件）
        // 2. 读 GBK 文件，转写为 UTF-8 的 ex20_converted.txt
        // 3. 用 UTF-8 读回验证
        //
        // 提示：Charset.forName("GBK")；读用 GBK，写用 UTF_8

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 文件统计 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：统计文本文件的行数、单词数、字符数
        // 要求：
        // 1. 写方法 stats(String path)：返回 行数/单词数/字符数
        // 2. 在 ex20.txt 上测试（先确保有多行多词）
        // 3. 打印统计结果
        //
        // 提示：行数=readLine 次数；单词数=split("\\s+").length；字符数=每行 length 累加

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol20.java 查看逐行讲解与多解法");
    }
}
