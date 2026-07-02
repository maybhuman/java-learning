/**
 * 答案与详细讲解：IO流 - 字符流
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class Sol20 {

    public static void main(String[] args) throws IOException {

        // ==================== 练习1 ====================
        System.out.println("========== 练习1 ==========");
        try (FileWriter fw = new FileWriter("ex20.txt")) {
            fw.write("你好，世界\nHello");
        }
        try (FileReader fr = new FileReader("ex20.txt")) {
            int ch;
            while ((ch = fr.read()) != -1) {   // read 返回 char（0-65535），不是 byte
                System.out.print((char) ch);
            }
        }
        System.out.println();

        /*
         * 📚 FileWriter/FileReader：
         * 1. 字符流，以 char 为单位（16位 Unicode），自动处理多字节字符。
         * 2. read() 返回 0-65535（char）或 -1（末尾），区别于字节流的 0-255。
         * 3. FileWriter/FileReader 用平台默认编码（Windows 中文版通常是 GBK）。
         *
         * 字符流 vs 字节流读中文：
         *    字节流 (char)b 把单字节强转 char → 中文（3字节）被拆碎 → 乱码
         *    字符流 read() 按编码组合字节为完整字符 → 正确
         *
         * ⚠️ 陷阱：FileReader 用平台默认编码，跨平台可能乱码（见练习3）。
         */


        // ==================== 练习2 ====================
        System.out.println("\n========== 练习2 ==========");
        try (BufferedReader br = new BufferedReader(new FileReader("ex20.txt"))) {
            String line;
            int lineCount = 0;
            while ((line = br.readLine()) != null) {
                lineCount++;
                System.out.println("第" + lineCount + "行: " + line);
            }
            System.out.println("总行数: " + lineCount);
        }

        /*
         * 📚 BufferedReader：
         * 1. 处理流，包装 Reader 加缓冲 + 提供 readLine。
         * 2. readLine()：读一行，返回不含换行符的 String，到末尾返回 null。
         *    比单字符 read() 高效（缓冲）且方便（直接得行）。
         * 3. 行数 = readLine 返回非 null 的次数。
         *
         * ⚠️ readLine 丢失换行符：
         *    返回的 String 不含 \n。若需原样保留，要手动加 System.lineSeparator()。
         *
         * 装饰器：BufferedReader 包装 FileReader，对外仍是 Reader，
         *    但加了缓冲和 readLine 能力。
         */


        // ==================== 练习3 ====================
        System.out.println("\n========== 练习3 ==========");
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream("ex20_utf8.txt"), StandardCharsets.UTF_8))) {
            bw.write("UTF-8 编码测试");
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream("ex20_utf8.txt"), StandardCharsets.UTF_8))) {
            System.out.println("读回: " + br.readLine());
        }

        /*
         * 📚 为什么用 InputStreamReader/Writer 而非 FileReader/Writer？
         *
         * FileReader/Writer 用平台默认编码：
         *    - Windows 中文版：GBK
         *    - Linux/Mac：UTF-8
         *    同一份代码在不同平台读写可能用不同编码 → 跨平台乱码。
         *
         * InputStreamReader/Writer 显式指定 Charset：
         *    - 编码固定，跨平台一致
         *    - 读文件的编码必须 = 写文件的编码，否则乱码
         *
         * 这里写和读都用 UTF_8，保证一致。
         *
         * JDK 11+ FileReader 新增带 Charset 构造器：
         *    new FileReader("f.txt", StandardCharsets.UTF_8)
         *    等价于 InputStreamReader + FileInputStream，更简洁。
         *    但旧代码或需精细控制时仍用 InputStreamReader。
         *
         * 💡 最佳实践：文本读写一律显式指定 UTF-8，不依赖平台默认。
         */


        // ==================== 练习4 ====================
        System.out.println("\n========== 练习4 ==========");
        copyText("ex20_utf8.txt", "ex20_copy.txt", StandardCharsets.UTF_8);
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream("ex20_copy.txt"), StandardCharsets.UTF_8))) {
            System.out.println("复制后内容: " + br.readLine());
        }

        /*
         * 📚 文本复制（字符流）：
         * 1. 读用与写相同的编码（保证一致）。
         * 2. 用 char[] 缓冲批量读写，或 BufferedReader/Writer。
         * 3. 字符流复制只适合文本，二进制用字节流。
         *
         * 对比字节流复制：
         *    字节流复制任何文件（文本/二进制都行）。
         *    字符流复制会"解码再编码"，若读写编码一致则无损；
         *    但二进制用字符流会被当字符解码而损坏。
         *
         * 💡 通用文件复制用字节流或 Files.copy()；明确是文本才用字符流。
         */


        // ==================== 练习5 ====================
        System.out.println("\n========== 练习5 ==========");
        // 用 GBK 写
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream("ex20_gbk.txt"), Charset.forName("GBK")))) {
            bw.write("中文内容");
        }
        // GBK 读 → UTF-8 写（编码转换）
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream("ex20_gbk.txt"), Charset.forName("GBK")));
             BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream("ex20_converted.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                bw.write(line);
                bw.newLine();
            }
        }
        // UTF-8 读回验证
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream("ex20_converted.txt"), StandardCharsets.UTF_8))) {
            System.out.println("转换后(UTF-8读): " + br.readLine());
        }

        /*
         * 📚 编码转换：
         *
         * 原理：字符在内存中是 Unicode（char）。读时按源编码字节→Unicode字符，
         *       写时按目标编码 Unicode字符→字节。
         *    GBK读 → Unicode → UTF-8写
         *
         * 关键：读的编码 = 源文件编码，写的编码 = 目标编码。
         *    搞反会乱码：用 UTF-8 读 GBK 文件 → 字节被错误切分 → 乱码。
         *
         * 应用：旧系统 GBK 文件迁移到 UTF-8、读取外部接口返回的指定编码数据。
         *
         * ⚠️ 注意：
         *    - Charset.forName("GBK") 可能抛 UnsupportedCharsetException（罕见）
         *    - GBK 是中文 Windows 默认，Linux 可能没有 GBK 编码支持（需确认）
         *    - 转换后文件字节大小会变（GBK 中文2字节，UTF-8 中文3字节）
         */


        // ==================== 练习6 ====================
        System.out.println("\n========== 练习6 ==========");
        // 先确保 ex20.txt 有多行（练习1写了2行）
        int[] result = stats("ex20.txt");
        System.out.println("行数: " + result[0] + ", 单词数: " + result[1] + ", 字符数: " + result[2]);

        /*
         * 📚 文件统计：
         *
         * 行数：readLine 调用次数（不含末尾空行的话，注意最后无换行的行也算）。
         *    注意：readLine 对"有内容但无换行"的最后一行也返回非 null。
         *
         * 单词数：每行 split("\\s+") 按空白分割，长度累加。
         *    split 的正则 \\s+ 匹配一个或多个空白。
         *    注意空行 split 会得到 [""]（长度1，但无实际单词），需过滤空串。
         *
         * 字符数：每行 length() 累加（不含换行符）。
         *    若要含换行符，加行数。
         *
         * 💡 这类统计 Unix 的 wc 命令做的事。Java 实现：
         *    - 小文件：读全部再统计
         *    - 大文件：逐行流式统计（本方案），内存友好
         *
         * ⚠️ split("\\s+") 对开头是空白的行会产生一个空串元素，count 时要过滤。
         *    更稳妥：line.trim().isEmpty() ? 0 : line.trim().split("\\s+").length
         *
         * 扩展：JDK 8+ 用 Stream 更简洁：
         *    Files.lines(path).mapToInt(line -> ...).sum()
         *    且 Files.lines 返回 Stream<String>，懒加载，适合大文件。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习4 文本复制 ====================
    static void copyText(String src, String dst, Charset charset) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(src), charset));
             BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dst), charset))) {
            char[] buf = new char[1024];
            int len;
            while ((len = br.read(buf)) != -1) {
                bw.write(buf, 0, len);
            }
        }
    }

    // ==================== 练习6 统计 [行数, 单词数, 字符数] ====================
    static int[] stats(String path) throws IOException {
        int lines = 0, words = 0, chars = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines++;
                chars += line.length();
                if (!line.trim().isEmpty()) {
                    String[] ws = line.trim().split("\\s+");
                    words += ws.length;
                }
            }
        }
        return new int[]{lines, words, chars};
    }
}
