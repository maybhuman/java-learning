/**
 * 练习1：变量与数据类型
 *
 * 难度：★☆☆☆☆
 * 预计用时：30分钟
 *
 * 学习目标：
 * 1. 掌握基本数据类型的声明和初始化
 * 2. 理解类型转换规则
 * 3. 避免常见的类型陷阱
 *
 * 提示：完成后对比 答案/Sol01_Variables.java，查看详细讲解
 */

public class Ex01_Variables {

    public static void main(String[] args) {

        // ==================== 练习1：基础声明与赋值 ====================
        // 要求：声明以下变量并赋值，然后打印输出
        // 1. 你的年龄（使用 byte 类型）
        // 2. 当前年份（使用 short 类型）
        // 3. 中国人口数量（使用 int 类型，约14亿）
        // 4. 地球到太阳的距离（使用 long 类型，约1.5亿公里）
        // 5. 圆周率（使用 double 类型，保留6位小数）
        // 6. 你的姓名（使用 String 类型）
        // 7. 是否是学生（使用 boolean 类型）

        // TODO: 在这里声明并赋值
        byte age=22;
        short year=2026;
        int population=14_0000_0000;
        long earthToMars=1_5000_0000L;
        double pi=3.141593;
        String name="张三";
        boolean isStudent=true;




        System.out.println("========== 练习1输出 ==========");
        // TODO: 打印所有变量
        // 略




        // ==================== 练习2：类型转换 ====================
        // 要求：观察以下代码，思考并修复问题

        // 问题1：以下代码会报错，请修复
        // byte b1 = 10;
        // byte b2 = 20;
        // byte b3 = b1 + b2;  // 编译错误，为什么？

        System.out.println("========== 练习2输出 ==========");
        // TODO: 修复上述代码并打印 b3
        byte b1=10;
        byte b2=20;
        byte b3=(byte)(b1+b2);

        System.out.println("b3:"+b3);
        System.out.printf("b3:%d\n",b3);


        // 问题2：以下代码结果是什么？请先预测再运行
        int x = 130;
        byte y = (byte) x;
        System.out.println("130 转换为 byte: " + y);  // 预测结果：_-126___


        // 问题3：整数除法陷阱
        int a = 5;
        int b = 2;
        // TODO: 计算 a / b，要求结果为 2.5（提示：需要类型转换）
        System.out.println("a/b="+(double)a/b);



        // ==================== 练习3：常量的使用 ====================
        // 要求：定义常量并使用
        // 1. 定义一个常量 PI，值为 3.14159
        // 2. 定义一个常量 MAX_SCORE，值为 100
        // 3. 计算半径为5的圆的面积（公式：π * r²）
        // 4. 判断分数95是否超过最高分

        System.out.println("========== 练习3输出 ==========");
        // TODO: 在这里完成
        final double PI=3.14159;
        final int MAX_SCORE=100;

        int radius=5;
        double size=PI*radius*radius;

        boolean isExceed=95>MAX_SCORE;






        // ==================== 练习4：表达式计算 ====================
        // 要求：计算以下表达式，观察结果

        System.out.println("========== 练习4输出 ==========");

        // 1. 整数运算
        System.out.println("10 / 3 = " + (10 / 3));        // 预测：____
        System.out.println("10 % 3 = " + (10 % 3));        // 预测：____

        // 2. 浮点数运算
        System.out.println("0.1 + 0.2 = " + (0.1 + 0.2)); // 预测：____

        // 3. 混合运算
        System.out.println("10 / 3.0 = " + (10 / 3.0));   // 预测：____

        // 4. 字符运算
        char c = 'A';
        System.out.println("'A' + 1 = " + (c + 1));       // 预测：____
        System.out.println("'A' + 1 = " + (char)(c + 1)); // 预测：____


        // ==================== 练习5：类型陷阱识别 ====================
        // 要求：以下代码有问题吗？如果有，请说明原因并修复

        System.out.println("========== 练习5输出 ==========");

        // 问题1：long 字面量
        // long bigNum = 3000000000;  // 这行代码有问题吗？
        // TODO: 如果有问题，请修复



        // 问题2：浮点数比较
        double d1 = 0.1 + 0.2;
        double d2 = 0.3;
        // TODO: 正确比较 d1 和 d2 是否相等（提示：使用 Math.abs）
        double espilon=1e-9;
        boolean isEqual=Math.abs(d1-d2)<espilon;
        System.out.printf("d1==d2?:%b\n",isEqual);


        // 问题3：字符串拼接陷阱
        System.out.println("Result: " + 10 + 20);    // 预测输出：____
        System.out.println("Result: " + (10 + 20));  // 预测输出：____


        // ==================== 练习6：综合应用 ====================
        // 场景：计算BMI（身体质量指数）
        // 公式：BMI = 体重(kg) / (身高(m) * 身高(m))
        //
        // 要求：
        // 1. 定义变量：体重70kg，身高175cm
        // 2. 将身高转换为米（注意：整数除法陷阱）
        // 3. 计算BMI并保留2位小数（提示：使用 String.format）
        // 4. 根据BMI判断健康状态：
        //    < 18.5: 偏瘦
        //    18.5 - 24: 正常
        //    24 - 28: 偏胖
        //    >= 28: 肥胖

        System.out.println("========== 练习6输出 ==========");
        // TODO: 在这里完成








        System.out.println("\n所有练习完成！对比 答案/Sol01_Variables.java 查看详细讲解");
    }
}
