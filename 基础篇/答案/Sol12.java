/**
 * 答案与详细讲解：常用类
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Sol12 {

    public static void main(String[] args) {

        // ==================== 练习1 ====================
        System.out.println("========== 练习1 ==========");
        System.out.println("反转 hello: " + reverse1("hello"));     // olleh
        System.out.println("反转 hello: " + reverse2("hello"));    // olleh
        System.out.println("RaceCar 是回文? " + isPalindrome("RaceCar"));   // true
        System.out.println("hello 是回文? " + isPalindrome("hello"));         // false

        /*
         * 📚 两种反转解法：
         * 1. StringBuilder.reverse()：JDK 内置，最快最简洁，底层是 char[] 原地反转
         * 2. 手动拼接：从后往前取字符 append，演示原理
         *
         * 为什么 String 没有 reverse？
         *    String 不可变，reverse 必须产生新对象，放在 StringBuilder 里更合理
         *    （reverse 改变自身内容，是可变对象的行为）
         *
         * ⚠️ 常见错误：试图用 s.toCharArray() 反转再 new String，多此一举，不如直接 StringBuilder.reverse()
         */


        // ==================== 练习2 ====================
        System.out.println("\n========== 练习2 ==========");
        int n = 10000;

        long t1 = System.nanoTime();
        String s1 = "";
        for (int i = 0; i < n; i++) s1 += "a";          // ❌ 每次新建 String + 临时 StringBuilder
        long t2 = System.nanoTime();
        System.out.println("String += 耗时: " + (t2 - t1) / 1_000_000.0 + " ms");

        long t3 = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append("a");     // ✅ 原地扩容
        String s2 = sb.toString();
        long t4 = System.nanoTime();
        System.out.println("StringBuilder 耗时: " + (t4 - t3) / 1_000_000.0 + " ms");

        /*
         * 📚 为什么 String += 慢？
         *
         * s1 += "a" 编译后等价于：
         *    s1 = new StringBuilder().append(s1).append("a").toString();
         * 每次循环都：
         *    1. 创建一个新 StringBuilder
         *    2. 复制 s1 全部内容进去
         *    3. 追加 "a"
         *    4. 创建新 String
         * 所以 n 次循环是 O(n²) 的复制量（1+2+3+...+n ≈ n²/2 次字符复制）。
         *
         * 而 StringBuilder 方案：同一个对象，append 在内部 char[] 追加，必要时扩容（均摊 O(1)），总 O(n)。
         *
         * 💡 结论：循环内拼接字符串 → StringBuilder；单次拼接 "a" + "b" → 直接 + 即可（编译器优化）。
         */


        // ==================== 练习3 ====================
        System.out.println("\n========== 练习3 ==========");
        Integer a = 100, b = 100;
        Integer c = 200, d = 200;
        Integer e = new Integer(100), f = new Integer(100);   // 注：new Integer 已废弃，仅演示
        System.out.println("100 == 100: " + (a == b));       // true（缓存）
        System.out.println("200 == 200: " + (c == d));        // false（超出缓存）
        System.out.println("new(100) == new(100): " + (e == f)); // false（new 强制新对象）

        // 正确的比较写法
        System.out.println("200 equals 200: " + c.equals(d));   // true ✅

        /*
         * 📚 Integer 缓存机制：
         *
         * Integer a = 100; 实际是 Integer a = Integer.valueOf(100);
         * valueOf 内部：对 -128~127 的值，返回 IntegerCache 中预创建的同一对象。
         *    → 所以 100 的两个 Integer 指向同一对象，== 为 true
         * 超出 -128~127：valueOf 直接 new Integer(...)，是不同对象
         *    → 200 的两个 Integer 是不同对象，== 为 false
         *
         * 缓存范围：-128~127（ByteCache/ShortCache/LongCache 同理；Boolean 缓存 TRUE/FALSE；
         *            Character 缓存 0~127）。
         * 上限可调：-XX:AutoBoxCacheMax=N（只影响 Integer）。
         *
         * new Integer(100)：绕过缓存，强制创建新对象，所以即使值在缓存范围，== 也为 false。
         *
         * ⚠️ 陷阱：Integer 之间 == 比较结果取决于值是否在缓存范围，不可靠！
         *    正确做法：Integer 比较用 equals（比较内容），或先拆箱成 int 再 ==。
         *
         * 现代写法：Integer.compare(a, b) 返回 -1/0/1，避免 == 和 equals 的歧义。
         */


        // ==================== 练习4 ====================
        System.out.println("\n========== 练习4 ==========");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate birthday = LocalDate.parse("2000-01-15", fmt);
        System.out.println("出生日期: " + birthday);
        System.out.println("年龄: " + calcAge(birthday));

        /*
         * 📚 Period 与 java.time：
         *
         * 1. LocalDate.parse(s, formatter)：用 DateTimeFormatter 解析（线程安全，可共享）
         * 2. Period.between(start, end)：计算两个日期间的"年月日"差
         *    Period.getYears() 取整年数 → 即年龄
         * 3. LocalDate 不可变，所有操作（plusDays 等）返回新对象
         *
         * 对比旧 API：
         *    旧：new Date() 年份从 1900 偏移、月份 0 起、SimpleDateFormat 线程不安全
         *    新：LocalDate 语义清晰、DateTimeFormatter 线程安全可 static
         *
         * ⚠️ 注意 Period 的语义：Period.between(a,b) 是"日历差"，
         *    如 2000-01-15 到 2026-06-21 是 26 年 5 月 6 天，getYears()=26。
         *    若要算"满 N 天"用 ChronoUnit.DAYS.between(a,b)。
         */


        // ==================== 练习5 ====================
        System.out.println("\n========== 练习5 ==========");
        Random random = new Random();
        System.out.print("Random: ");
        for (int i = 0; i < 5; i++) System.out.print(random.nextInt(100) + " ");
        System.out.println();

        System.out.print("ThreadLocalRandom: ");
        for (int i = 0; i < 5; i++) System.out.print(ThreadLocalRandom.current().nextInt(0, 100) + " ");
        System.out.println();

        /*
         * 📚 Random vs ThreadLocalRandom：
         *
         * Random：
         *    - 内部用 AtomicLong（CAS）保证线程安全
         *    - 多线程共享同一 Random 实例时，CAS 竞争导致性能下降
         *
         * ThreadLocalRandom：
         *    - 每个线程持有独立的随机数生成器（ThreadLocal 机制）
         *    - 无 CAS 竞争，多线程下性能更优
         *    - current() 获取当前线程的实例
         *
         * 💡 选择：
         *    - 单线程 → Random 或 ThreadLocalRandom 均可
         *    - 多线程 → ThreadLocalRandom
         *    - 安全敏感（密码、token）→ SecureRandom（用操作系统熵源，不可预测）
         *
         * ⚠️ 陷阱：Random 的种子相同 → 序列相同（可复现，但别用于安全场景）
         */


        // ==================== 练习6 ====================
        System.out.println("\n========== 练习6 ==========");
        String id = "11010519900101001X";
        System.out.println("身份证: " + id);

        // 1. 地区码（前6位）
        String region = id.substring(0, 6);
        System.out.println("地区码: " + region);

        // 2. 出生日期（第7-14位，即 index 6-13）
        String birthStr = id.substring(6, 14);   // "19900101"
        DateTimeFormatter inFmt = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter outFmt = DateTimeFormatter.ofPattern("yyyy年M月d日");
        LocalDate birth = LocalDate.parse(birthStr, inFmt);
        System.out.println("出生日期: " + birth.format(outFmt));   // 1990年1月1日

        // 3. 性别（第17位，即 index 16，倒数第二位）
        char genderDigit = id.charAt(16);   // '0'
        int genderNum = Character.getNumericValue(genderDigit);
        String gender = (genderNum % 2 == 1) ? "男" : "女";
        System.out.println("性别: " + gender);

        // 4. 校验位（最后一位，可能是 X）
        char check = id.charAt(17);
        System.out.println("校验位: " + check);

        /*
         * 📚 身份证解析用到的常用类：
         * 1. substring(begin, end)：[begin, end)，字符串切片
         * 2. charAt(index)：取字符；Character.getNumericValue('0')=0（比 c-'0' 更语义化）
         * 3. LocalDate.parse + DateTimeFormatter：解析日期，线程安全
         * 4. format：格式化输出
         *
         * ⚠️ 注意事项：
         *    - substring 的边界：6-14 取8位生日（不含14）
         *    - 最后一位是 X：Character.getNumericValue('X') 返回 33（非数字），所以校验位单独取字符处理
         *    - 真实身份证校验位有算法（ISO 7064 MOD 11-2），这里仅演示解析，未做校验
         *
         * 扩展：生产环境用正则 Pattern 验证身份证格式，再解析。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    // ==================== 练习1 方法 ====================

    /** 解法1：StringBuilder.reverse() */
    static String reverse1(String s) {
        return new StringBuilder(s).reverse().toString();
    }

    /** 解法2：手动倒序拼接 */
    static String reverse2(String s) {
        StringBuilder sb = new StringBuilder(s.length());   // 预设容量避免扩容
        for (int i = s.length() - 1; i >= 0; i--) {
            sb.append(s.charAt(i));
        }
        return sb.toString();
    }

    /** 回文判断：忽略大小写 */
    static boolean isPalindrome(String s) {
        String lower = s.toLowerCase();   // 忽略大小写
        int left = 0, right = lower.length() - 1;
        while (left < right) {
            if (lower.charAt(left) != lower.charAt(right)) return false;
            left++; right--;
        }
        return true;
        // 也可：return lower.equals(new StringBuilder(lower).reverse().toString());
        // 但双指针更高效（不创建反转副本，O(n/2) 比较）
    }

    // ==================== 练习4 方法 ====================

    static int calcAge(LocalDate birthday) {
        return Period.between(birthday, LocalDate.now()).getYears();
    }
}
