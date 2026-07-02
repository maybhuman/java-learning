/**
 * 答案与详细讲解：运算符
 */

public class Sol02_Operators {

    public static void main(String[] args) {

        // ==================== 练习1：算术运算 ====================
        System.out.println("========== 练习1答案 ==========");

        // 1. 计算 17 除以 5 的商和余数
        int dividend = 17;
        int divisor = 5;
        int quotient = dividend / divisor;  // 商
        int remainder = dividend % divisor;  // 余数

        System.out.println(dividend + " / " + divisor + " = " + quotient);
        System.out.println(dividend + " % " + divisor + " = " + remainder);
        // 输出：17 / 5 = 3
        //      17 % 5 = 2

        /*
         * 📚 知识点：
         * - / 是整数除法，结果只保留整数部分
         * - % 是取余运算，返回除法的余数
         * - 验证：3 * 5 + 2 = 17 ✓
         */

        // 2. 计算表达式：(10 + 5) * 3 - 20 / 4
        int result1 = (10 + 5) * 3 - 20 / 4;
        System.out.println("(10 + 5) * 3 - 20 / 4 = " + result1);
        // 输出：40

        /*
         * 📚 计算步骤：
         * 1. 括号优先：10 + 5 = 15
         * 2. 乘法：15 * 3 = 45
         * 3. 除法：20 / 4 = 5
         * 4. 减法：45 - 5 = 40
         */

        // 3. 华氏温度转摄氏温度：C = (F - 32) * 5 / 9
        int fahrenheit = 100;

        // 解法1：注意整数除法陷阱
        double celsius1 = (fahrenheit - 32) * 5 / 9;  // ❌ 错误：37.0
        System.out.println("错误的计算: " + celsius1);

        // 解法2：先转为 double
        double celsius2 = (fahrenheit - 32) * 5.0 / 9;  // ✅ 正确：37.77...
        System.out.println("正确的计算: " + celsius2);

        // 解法3：使用强制转换
        double celsius3 = (double)(fahrenheit - 32) * 5 / 9;  // ✅ 正确
        System.out.println("使用强制转换: " + celsius3);

        /*
         * ⚠️ 常见错误：
         * (fahrenheit - 32) * 5 / 9
         * = (100 - 32) * 5 / 9
         * = 68 * 5 / 9
         * = 340 / 9
         * = 37（整数除法！）
         *
         * 正确做法：至少一个操作数是 double
         */

        // ==================== 练习2：自增自减 ====================
        System.out.println("\n========== 练习2答案 ==========");

        int a = 5;
        int b = a++;  // b = 5, a = 6（先赋值，后自增）
        int c = ++a;  // c = 7, a = 7（先自增，后赋值）
        int d = --a;  // d = 6, a = 6（先自减，后赋值）
        int e = a--;  // e = 6, a = 5（先赋值，后自减）

        System.out.println("a = " + a);  // 5
        System.out.println("b = " + b);  // 5
        System.out.println("c = " + c);  // 7
        System.out.println("d = " + d);  // 6
        System.out.println("e = " + e);  // 6

        /*
         * 📚 执行过程：
         *
         * int a = 5;           // a = 5
         * int b = a++;         // b = 5 (先), a = 6 (后)
         * int c = ++a;         // a = 7 (先), c = 7 (后)
         * int d = --a;         // a = 6 (先), d = 6 (后)
         * int e = a--;         // e = 6 (先), a = 5 (后)
         *
         * 💡 记忆技巧：
         * - 前置（++a）：先执行，后使用
         * - 后置（a++）：先使用，后执行
         */

        // ==================== 练习3：逻辑运算与短路 ====================
        System.out.println("\n========== 练习3答案 ==========");

        int x = 10;
        int y = 5;

        // 使用 && （短路）
        System.out.println("测试 && 短路：");
        if (x > 15 && y++ > 3) {  // x > 15 为 false，y++ 不执行
            System.out.println("条件成立");
        }
        System.out.println("y = " + y);  // y = 5（未自增）

        // 重置
        y = 5;

        // 使用 & （不短路）
        System.out.println("测试 & 不短路：");
        if (x > 15 & y++ > 3) {  // x > 15 为 false，但 y++ 仍执行
            System.out.println("条件成立");
        }
        System.out.println("y = " + y);  // y = 6（已自增）

        /*
         * 📚 短路 vs 不短路：
         *
         * && (短路与)：
         * - 左侧为 false，右侧不执行
         * - 性能更好
         * - 常用场景：if (obj != null && obj.method())
         *
         * & (不短路与)：
         * - 两侧都执行
         * - 用于位运算
         * - 很少用于逻辑判断
         *
         * 同理：|| (短路或) vs | (不短路或)
         */

        // ==================== 练习4：位运算实战 ====================
        System.out.println("\n========== 练习4答案 ==========");

        // 1. 判断奇偶（用位运算）
        int number = 17;
        boolean isOdd = (number & 1) == 1;
        System.out.println(number + " 是奇数吗？" + isOdd);  // true

        /*
         * 📚 原理：
         * 任何数的二进制最后一位：
         * - 1 表示奇数
         * - 0 表示偶数
         *
         * 17 的二进制：10001
         * 17 & 1 = 10001 & 00001 = 00001 = 1（奇数）
         *
         * 16 的二进制：10000
         * 16 & 1 = 10000 & 00001 = 00000 = 0（偶数）
         *
         * ⚡ 比 n % 2 更快！
         */

        // 2. 计算 16 * 8（用位移运算）
        int num1 = 16;
        int result2 = num1 << 3;  // 左移3位 = 乘以 2^3 = 乘以 8
        System.out.println(num1 + " * 8 = " + result2);  // 128

        /*
         * 📚 位移运算：
         * - << (左移)：相当于乘以 2 的 n 次方
         *   16 << 3 = 16 * 2^3 = 16 * 8 = 128
         *
         * - >> (右移)：相当于除以 2 的 n 次方
         *   16 >> 2 = 16 / 2^2 = 16 / 4 = 4
         *
         * ⚡ 位移比乘除法快很多！
         */

        // 3. 交换两个变量（用异或，不用临时变量）
        int p = 100, q = 200;
        System.out.println("交换前: p = " + p + ", q = " + q);

        p = p ^ q;  // p = 100 ^ 200
        q = p ^ q;  // q = (100 ^ 200) ^ 200 = 100
        p = p ^ q;  // p = (100 ^ 200) ^ 100 = 200

        System.out.println("交换后: p = " + p + ", q = " + q);

        /*
         * 📚 异或交换原理：
         *
         * 异或性质：
         * 1. a ^ a = 0
         * 2. a ^ 0 = a
         * 3. a ^ b ^ b = a
         *
         * 交换过程：
         * 初始：p = 100, q = 200
         *
         * p = p ^ q;  // p = 100 ^ 200
         * q = p ^ q;  // q = (100 ^ 200) ^ 200 = 100 ^ (200 ^ 200) = 100 ^ 0 = 100
         * p = p ^ q;  // p = (100 ^ 200) ^ 100 = (100 ^ 100) ^ 200 = 0 ^ 200 = 200
         *
         * 结果：p = 200, q = 100
         *
         * ⚠️ 注意：
         * - 这只是技巧，实际开发中用临时变量更清晰
         * - 面试可能会问
         */

        // ==================== 练习5：三元运算符 ====================
        System.out.println("\n========== 练习5答案 ==========");

        int num1_ex5 = 45, num2_ex5 = 78, num3_ex5 = 56;

        // 找出三个数中的最大值
        int max = num1_ex5 > num2_ex5 ?
                  (num1_ex5 > num3_ex5 ? num1_ex5 : num3_ex5) :
                  (num2_ex5 > num3_ex5 ? num2_ex5 : num3_ex5);

        System.out.println("最大值: " + max);  // 78

        /*
         * 📚 三元运算符嵌套：
         *
         * 条件 ? 值1 : 值2
         *
         * 执行步骤：
         * 1. num1 > num2? (45 > 78? → false)
         * 2. 走 false 分支：num2 > num3? (78 > 56? → true)
         * 3. 返回 num2 = 78
         *
         * ⚠️ 注意：
         * - 嵌套太深会难读
         * - 建议用 Math.max() 或 if-else
         */

        // 更清晰的写法
        int max2 = Math.max(num1_ex5, Math.max(num2_ex5, num3_ex5));
        System.out.println("更清晰的写法: " + max2);

        // ==================== 练习6：简单计算器 ====================
        System.out.println("\n========== 练习6答案 ==========");

        double operand1 = 10;
        double operand2 = 3;
        char operator = '/';

        // 解法1：if-else
        double result3;
        if (operator == '+') {
            result3 = operand1 + operand2;
        } else if (operator == '-') {
            result3 = operand1 - operand2;
        } else if (operator == '*') {
            result3 = operand1 * operand2;
        } else if (operator == '/') {
            if (operand2 == 0) {
                System.out.println("错误：除数不能为0");
                result3 = 0;
            } else {
                result3 = operand1 / operand2;
            }
        } else if (operator == '%') {
            if (operand2 == 0) {
                System.out.println("错误：除数不能为0");
                result3 = 0;
            } else {
                result3 = operand1 % operand2;
            }
        } else {
            System.out.println("错误：不支持的运算符 " + operator);
            result3 = 0;
        }

        System.out.println(operand1 + " " + operator + " " + operand2 + " = " + result3);

        // 解法2：switch（更简洁）
        System.out.println("\n使用 switch 实现：");

        switch (operator) {
            case '+':
                System.out.println(operand1 + " + " + operand2 + " = " + (operand1 + operand2));
                break;
            case '-':
                System.out.println(operand1 + " - " + operand2 + " = " + (operand1 - operand2));
                break;
            case '*':
                System.out.println(operand1 + " * " + operand2 + " = " + (operand1 * operand2));
                break;
            case '/':
                if (operand2 != 0) {
                    System.out.println(operand1 + " / " + operand2 + " = " + (operand1 / operand2));
                } else {
                    System.out.println("错误：除数不能为0");
                }
                break;
            case '%':
                if (operand2 != 0) {
                    System.out.println(operand1 + " % " + operand2 + " = " + (operand1 % operand2));
                } else {
                    System.out.println("错误：除数不能为0");
                }
                break;
            default:
                System.out.println("错误：不支持的运算符 " + operator);
        }

        /*
         * 📚 设计考虑：
         *
         * 1. 除零检查：
         *    - 除法和取余必须检查除数是否为0
         *    - 不检查会抛 ArithmeticException
         *
         * 2. switch vs if-else：
         *    - switch 更清晰（值匹配）
         *    - if-else 更灵活（范围判断）
         *
         * 3. 扩展性：
         *    - 可以改为方法：calculate(double a, char op, double b)
         *    - 可以用 Map<Character, BiFunction<Double, Double, Double>>
         */

        System.out.println("\n✅ 所有答案和讲解完成！");
    }
}
