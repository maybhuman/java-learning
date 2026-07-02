/**
 * 答案与详细讲解：变量与数据类型
 *
 * 本文件包含：
 * - 所有练习的标准答案
 * - 详细的逐行注释讲解
 * - 常见错误分析
 * - 多种解法对比
 * - 扩展知识点
 *
 * 建议：先独立完成练习，再查看本答案
 */

public class Sol01_Variables {

    public static void main(String[] args) {

        // ==================== 练习1：基础声明与赋值 ====================

        // 答案：
        byte age = 25;                          // byte: -128~127，适合年龄
        short year = 2024;                      // short: -32768~32767，适合年份
        int population = 1_400_000_000;         // int: 约±21亿，使用下划线增强可读性
        long distance = 150_000_000L;           // long: 必须加 L 后缀
        double pi = 3.141593;                   // double: 双精度浮点数
        String name = "张三";                    // String: 引用类型
        boolean isStudent = true;               // boolean: true 或 false

        System.out.println("========== 练习1输出 ==========");
        System.out.println("年龄: " + age);
        System.out.println("年份: " + year);
        System.out.println("人口: " + population);
        System.out.println("距离: " + distance + " 公里");
        System.out.println("圆周率: " + pi);
        System.out.println("姓名: " + name);
        System.out.println("是否学生: " + isStudent);

        /*
         * 📚 知识点讲解：
         *
         * 1. 为什么用 byte 而不是 int？
         *    - byte 占1字节，int 占4字节，节省内存
         *    - 但实际开发中，int 更常用（性能更好，不易溢出）
         *
         * 2. 下划线分隔数字（Java 7+）
         *    - 1_400_000_000 比 1400000000 更易读
         *    - 编译后下划线会被移除，不影响性能
         *
         * 3. long 必须加 L 后缀
         *    - long x = 3000000000;   // ❌ 编译错误！字面量默认是 int
         *    - long x = 3000000000L;  // ✅ 正确
         *
         * 4. String 是引用类型，不是基本类型
         *    - 存储的是对象的引用（地址），不是值本身
         */


        // ==================== 练习2：类型转换 ====================

        // 问题1答案：
        byte b1 = 10;
        byte b2 = 20;
        // byte b3 = b1 + b2;  // ❌ 编译错误

        // 解法1：使用 int 接收结果
        int b3 = b1 + b2;

        // 解法2：强制转换为 byte
        byte b3_v2 = (byte)(b1 + b2);

        System.out.println("\n========== 练习2输出 ==========");
        System.out.println("b1 + b2 = " + b3);
        System.out.println("b1 + b2 (强制转byte) = " + b3_v2);

        /*
         * 📚 原因分析：
         *
         * Java 规定：byte, short, char 在运算时会自动提升为 int
         *
         * 为什么这样设计？
         * - CPU 处理 int 类型最高效（32位系统的字长）
         * - 避免小类型运算溢出
         *
         * 例如：
         * byte a = 100, b = 100;
         * byte c = a + b;  // 如果不提升为 int，结果是 -56（溢出）
         */


        // 问题2答案：
        int x = 130;
        byte y = (byte) x;
        System.out.println("130 转换为 byte: " + y);  // 输出 -126

        /*
         * 📚 溢出原理：
         *
         * byte 范围：-128 ~ 127（8位，1字节）
         *
         * 130 的二进制：0000 0000 1000 0010（int，32位）
         * 截取低8位：     1000 0010
         *
         * 1000 0010 按 byte 解释（有符号）：
         * - 最高位是1，表示负数
         * - 补码转原码：1000 0010 → 取反加1 → 0111 1110 = 126
         * - 所以结果是 -126
         *
         * 规律：超出范围的值会"环绕"
         * 127 + 1 = -128
         * 127 + 2 = -127
         * 127 + 3 = -126
         */


        // 问题3答案：
        int a = 5;
        int b = 2;

        // 解法1：将其中一个操作数转为 double
        double result1 = (double) a / b;

        // 解法2：乘以 1.0 强制转为浮点运算
        double result2 = a * 1.0 / b;

        // 解法3：直接用 double 变量
        double result3 = 5.0 / 2;

        System.out.println("5 / 2 = " + result1);  // 2.5
        System.out.println("5 / 2 = " + result2);  // 2.5
        System.out.println("5 / 2 = " + result3);  // 2.5

        /*
         * ⚠️ 常见错误：
         *
         * double result = (double)(a / b);  // ❌ 错误！
         *
         * 原因：
         * 1. 先计算 a / b = 5 / 2 = 2（整数除法）
         * 2. 再将 2 转为 double = 2.0
         *
         * 正确做法：在除法之前转换
         * double result = (double)a / b;    // ✅ 正确
         */


        // ==================== 练习3：常量的使用 ====================

        final double PI = 3.14159;        // final 表示常量，不可修改
        final int MAX_SCORE = 100;

        // 计算圆的面积
        double radius = 5;
        double area = PI * radius * radius;

        // 判断分数
        int score = 95;
        boolean isExceeded = score > MAX_SCORE;

        System.out.println("\n========== 练习3输出 ==========");
        System.out.println("半径为 " + radius + " 的圆的面积: " + area);
        System.out.println("分数 " + score + " 是否超过最高分: " + isExceeded);

        /*
         * 📚 常量的好处：
         *
         * 1. 提高可读性
         *    if (status == 1)           // ❌ 1 是什么意思？
         *    if (status == STATUS_ACTIVE) // ✅ 一目了然
         *
         * 2. 易于维护
         *    假设圆周率精度提升，只需修改一处
         *
         * 3. 防止误修改
         *    PI = 3.14;  // ❌ 编译错误
         *
         * 4. 编译器优化
         *    常量在编译时直接替换，性能更好
         */


        // ==================== 练习4：表达式计算 ====================

        System.out.println("\n========== 练习4输出 ==========");

        // 1. 整数运算
        System.out.println("10 / 3 = " + (10 / 3));        // 3（整数除法，舍弃小数）
        System.out.println("10 % 3 = " + (10 % 3));        // 1（取余数）

        // 2. 浮点数运算
        System.out.println("0.1 + 0.2 = " + (0.1 + 0.2)); // 0.30000000000000004（精度问题）

        // 3. 混合运算
        System.out.println("10 / 3.0 = " + (10 / 3.0));   // 3.3333333333333335

        // 4. 字符运算
        char c = 'A';
        System.out.println("'A' + 1 = " + (c + 1));       // 66（ASCII 码）
        System.out.println("'A' + 1 = " + (char)(c + 1)); // 'B'（转回字符）

        /*
         * 📚 深入理解：
         *
         * 1. 为什么 0.1 + 0.2 != 0.3？
         *    - 计算机用二进制存储小数
         *    - 0.1 在二进制中是无限循环小数：0.0001100110011...
         *    - 存储时会截断，导致精度损失
         *
         * 2. 如何正确比较浮点数？
         *    double epsilon = 1e-9;  // 极小值
         *    boolean equal = Math.abs(d1 - d2) < epsilon;
         *
         * 3. 字符运算的本质
         *    char 本质上是 16 位无符号整数（Unicode 编码）
         *    'A' 的 Unicode 值是 65
         *    'A' + 1 = 65 + 1 = 66 = 'B'
         */


        // ==================== 练习5：类型陷阱识别 ====================

        System.out.println("\n========== 练习5输出 ==========");

        // 问题1答案：
        // long bigNum = 3000000000;   // ❌ 编译错误！
        long bigNum = 3000000000L;     // ✅ 加 L 后缀
        System.out.println("大数字: " + bigNum);

        /*
         * 原因：
         * 整数字面量默认是 int 类型
         * 3000000000 超出 int 范围（-2^31 ~ 2^31-1）
         * 必须加 L 表示这是 long 类型
         */


        // 问题2答案：
        double d1 = 0.1 + 0.2;
        double d2 = 0.3;

        // 错误的比较
        System.out.println("d1 == d2: " + (d1 == d2));  // false

        // 正确的比较
        double epsilon = 1e-9;  // 0.000000001
        boolean isEqual = Math.abs(d1 - d2) < epsilon;
        System.out.println("正确比较: " + isEqual);     // true

        /*
         * 📚 浮点数比较最佳实践：
         *
         * 1. 使用 epsilon（容差）
         *    Math.abs(a - b) < 1e-9
         *
         * 2. 使用 BigDecimal（精确计算）
         *    BigDecimal bd1 = new BigDecimal("0.1");
         *    BigDecimal bd2 = new BigDecimal("0.2");
         *    BigDecimal sum = bd1.add(bd2);  // 精确的 0.3
         *
         * 3. 金融计算必须用 BigDecimal
         *    double price = 0.1 * 3;  // ❌ 可能不精确
         *    BigDecimal price = new BigDecimal("0.1").multiply(new BigDecimal("3"));  // ✅
         */


        // 问题3答案：
        System.out.println("Result: " + 10 + 20);    // "Result: 1020"（字符串拼接）
        System.out.println("Result: " + (10 + 20));  // "Result: 30"（先算括号内）

        /*
         * 📚 字符串拼接规则：
         *
         * 从左到右依次计算
         *
         * "Result: " + 10 + 20
         * = ("Result: " + 10) + 20   // 字符串 + 数字 = 字符串
         * = "Result: 10" + 20
         * = "Result: 1020"
         *
         * "Result: " + (10 + 20)
         * = "Result: " + 30           // 先算括号
         * = "Result: 30"
         */


        // ==================== 练习6：综合应用（BMI计算器） ====================

        System.out.println("\n========== 练习6输出 ==========");

        // 定义变量
        int weightKg = 70;       // 体重（千克）
        int heightCm = 175;      // 身高（厘米）

        // 解法1：先转换单位再计算
        double heightM = heightCm / 100.0;  // 注意：必须除以 100.0，不是 100
        double bmi1 = weightKg / (heightM * heightM);

        // 解法2：直接计算（避免中间变量）
        double bmi2 = weightKg / Math.pow(heightCm / 100.0, 2);

        // 解法3：更高效的写法
        double bmi3 = weightKg * 10000.0 / (heightCm * heightCm);

        // 格式化输出（保留2位小数）
        String bmiFormatted = String.format("%.2f", bmi1);
        System.out.println("体重: " + weightKg + " kg");
        System.out.println("身高: " + heightCm + " cm");
        System.out.println("BMI: " + bmiFormatted);

        // 判断健康状态
        String status;
        if (bmi1 < 18.5) {
            status = "偏瘦";
        } else if (bmi1 < 24) {
            status = "正常";
        } else if (bmi1 < 28) {
            status = "偏胖";
        } else {
            status = "肥胖";
        }
        System.out.println("健康状态: " + status);

        /*
         * 📚 常见错误分析：
         *
         * 错误1：整数除法陷阱
         * double heightM = heightCm / 100;  // ❌ 结果是 1.0，不是 1.75
         * 原因：175 / 100 = 1（整数除法）
         *
         * 正确写法：
         * double heightM = heightCm / 100.0;  // ✅
         * double heightM = (double)heightCm / 100;  // ✅
         *
         * 错误2：格式化输出
         * System.out.println("BMI: " + bmi1);  // 输出太多小数位
         * 正确：String.format("%.2f", bmi1)
         *
         * 错误3：条件判断顺序
         * if (bmi1 < 24) { ... }      // 必须先判断小的范围
         * else if (bmi1 < 18.5) { ... }  // 这个永远不会执行！
         */


        // ==================== 扩展：多种解法对比 ====================

        System.out.println("\n========== 扩展知识 ==========");

        // 三种BMI计算方法的性能对比
        long startTime, endTime;
        double result = 0;

        // 方法1：两次除法
        startTime = System.nanoTime();
        for (int i = 0; i < 1000000; i++) {
            result = 70 / Math.pow(175 / 100.0, 2);
        }
        endTime = System.nanoTime();
        System.out.println("方法1（Math.pow）耗时: " + (endTime - startTime) / 1000000.0 + " ms");

        // 方法2：乘法代替除法
        startTime = System.nanoTime();
        for (int i = 0; i < 1000000; i++) {
            result = 70 * 10000.0 / (175 * 175);
        }
        endTime = System.nanoTime();
        System.out.println("方法2（纯乘除）耗时: " + (endTime - startTime) / 1000000.0 + " ms");

        /*
         * 📚 性能优化原则：
         *
         * 1. 乘法比除法快
         *    a / b / c  →  a / (b * c)
         *
         * 2. 整数运算比浮点运算快
         *    能用 int 就不用 double
         *
         * 3. 减少方法调用
         *    Math.pow(x, 2)  →  x * x（快很多）
         *
         * 4. 但要注意：过早优化是万恶之源
         *    先保证正确性和可读性，再考虑性能
         */


        System.out.println("\n✅ 所有答案和讲解完成！");
        System.out.println("💡 建议：对比你的答案，找出差异，理解原因");
        System.out.println("📖 下一步：学习 02-运算符.md");
    }
}
