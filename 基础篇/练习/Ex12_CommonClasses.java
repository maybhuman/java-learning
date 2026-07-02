/**
 * 练习12：常用类
 *
 * 难度：★★☆☆☆
 * 预计用时：50分钟
 *
 * 学习目标：
 * 1. 理解 String 不可变性与常量池
 * 2. 掌握 StringBuilder 拼接
 * 3. 识别 Integer 缓存陷阱
 * 4. 掌握 java.time 日期时间
 * 5. 理解 Random vs ThreadLocalRandom
 *
 * 提示：完成后对比 答案/Sol12.java，查看逐行讲解与多解法
 */

public class Ex12_CommonClasses {

    public static void main(String[] args) {

        // ==================== 练习1：String 反转 / 判回文 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 写方法 reverse(String s) 返回反转后的字符串（至少用两种方式：StringBuilder.reverse() 和 手动字符拼接）
        // 2. 写方法 isPalindrome(String s) 判断是否回文（忽略大小写，如 "RaceCar" 是回文）
        // 3. 测试 reverse("hello") 和 isPalindrome("RaceCar")
        //
        // 提示：StringBuilder 有 reverse()；手动方式可用 toCharArray 倒序拼接到 StringBuilder

        // TODO: 在这里完成



        // ==================== 练习2：StringBuilder 拼接性能对比 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 用 String 的 += 拼接 10000 次 "a"，计时
        // 2. 用 StringBuilder.append 拼接 10000 次 "a"，计时
        // 3. 打印两者耗时，观察差距
        //
        // 提示：用 System.nanoTime() 计时；String += 在循环里会创建大量临时对象

        // TODO: 在这里完成



        // ==================== 练习3：Integer 缓存陷阱 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：先预测结果，再运行验证
        //
        // Integer a = 100, b = 100;    a == b ?  预测：____
        // Integer c = 200, d = 200;    c == d ?  预测：____
        // Integer e = new Integer(100), f = new Integer(100);  e == f ?  预测：____
        //
        // 1. 打印上述三个 == 的结果
        // 2. 思考（写注释）：为什么 100 相等而 200 不等？Integer 缓存范围是多少？
        // 3. 给出 Integer 安全比较的正确写法

        // TODO: 在这里完成



        // ==================== 练习4：LocalDateTime 计算年龄 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 写方法 calcAge(LocalDate birthday) 返回当前年龄（用 Period）
        // 2. 测试生日 2000-01-15，打印年龄
        // 3. 用 DateTimeFormatter 把 "2000-01-15" 解析成 LocalDate
        //
        // 提示：Period.between(start, end).getYears()；LocalDate.parse(s, formatter)

        // TODO: 在这里完成



        // ==================== 练习5：Random vs ThreadLocalRandom ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. 用 Random 生成 5 个 [0,100) 随机数并打印
        // 2. 用 ThreadLocalRandom 生成 5 个 [0,100) 随机数并打印
        // 3. 思考（写注释）：多线程下为什么优先 ThreadLocalRandom？
        //
        // 提示：Random.nextInt(bound)；ThreadLocalRandom.current().nextInt(0, bound)

        // TODO: 在这里完成



        // ==================== 练习6：综合 - 身份证号解析 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：解析 18 位身份证号（示例用虚拟号，非真实信息）
        //   "11010519900101001X"
        //   - 前 6 位：地区码
        //   - 第 7-14 位：出生日期 yyyyMMdd
        //   - 第 17 位（倒数第二位）：奇数男、偶数女
        //   - 最后一位：校验位（X 或数字）
        //
        // 要求：
        // 1. 从身份证号提取地区码（前6位）
        // 2. 提取出生日期并解析为 LocalDate，格式化为 "yyyy年M月d日"
        // 3. 根据第17位判断性别
        // 4. 打印解析结果
        //
        // 提示：substring(6,14) 取生日；Character.getNumericValue 取数字；注意最后位是 X

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol12.java 查看逐行讲解与多解法");
    }
}
