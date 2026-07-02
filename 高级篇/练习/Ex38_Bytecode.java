/**
 * 练习38：字节码
 *
 * 难度：★★★★☆
 * 预计用时：55分钟
 *
 * 学习目标：
 * 1. 用 javap 反汇编观察字节码
 * 2. 理解常见指令与栈式执行
 * 3. 理解 i++/Lambda/字符串拼接的底层
 * 4. 了解字节码增强原理
 *
 * 提示：完成后对比 答案/Sol38.java，查看逐行讲解与多解法
 * 注意：部分练习需用 javap 命令行查看，本练习用代码+注释说明
 */

public class Ex38_Bytecode {

    public static void main(String[] args) {

        // ==================== 练习1：javap 观察 ====================
        System.out.println("========== 练习1 ==========");
        // 要求（写注释）：
        // 1. javac 编译本类，javap -c Ex38_Bytecode 看字节码
        // 2. 找到 main 方法的字节码，记录前几条指令
        // 3. 思考：System.out.println 对应什么 invoke？
        //
        // 命令：javap -c -p Ex38_Bytecode

        // TODO: 在这里写注释记录观察



        // ==================== 练习2：常见指令识别 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求（写注释）：
        // int add(int a,int b){return a+b;} 的字节码是 iload_1 iload_2 iadd ireturn
        // 说明每个指令作用
        // 写一个 add 方法并打印调用结果

        // TODO: 在这里完成



        // ==================== 练习3：i++ 的字节码 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 写方法 inc(int i){ i++; return i; }
        // 2. 注释说明 i++ 字节码（iload + iinc + ... ）
        // 3. 思考：为什么 i++ 非原子？

        // TODO: 在这里完成



        // ==================== 练习4：Lambda 的 invokedynamic ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求（写注释+代码）：
        // 1. Runnable r = () -> System.out.println("lambda");
        // 2. javap 看到这条用 invokedynamic
        // 3. 思考：Lambda 没有生成匿名类（不像匿名内部类），运行时怎么实现？

        // TODO: 在这里完成



        // ==================== 练习5：字符串拼接 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：
        // 1. String s = "a" + "b" + c; （c 是变量）
        // 2. javap 看到编译器生成 StringBuilder.append
        // 3. 思考：循环里 += 为什么慢？（每次 new StringBuilder）

        // TODO: 在这里完成



        // ==================== 练习6：综合 - AOP/CGLIB 原理 ====================
        System.out.println("\n========== 练习6 ==========");
        // 要求（写注释）：
        // 1. 说明 JDK 动态代理（Proxy.newProxyInstance）只代理接口
        // 2. 说明 CGLIB 生成子类代理普通类的字节码原理
        // 3. 思考：final 方法为什么不能被 CGLIB 代理？

        // TODO: 在这里写注释



        System.out.println("\n所有练习完成！对比 答案/Sol38.java 查看逐行讲解与多解法");
    }
}
