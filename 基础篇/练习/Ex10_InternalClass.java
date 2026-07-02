/**
 * 练习10：内部类
 *
 * 难度：★★☆☆☆
 * 预计用时：45分钟
 *
 * 学习目标：
 * 1. 掌握 4 种内部类（成员/静态/局部/匿名）的语法与使用场景
 * 2. 理解内部类访问外部私有成员的机制
 * 3. 识别 effectively final 等常见陷阱
 * 4. 用内部类实现迭代器等真实场景
 *
 * 提示：完成后对比 答案/Sol10.java，查看逐行讲解与多解法
 */

public class Ex10_InternalClass {

    public static void main(String[] args) {

        // ==================== 练习1：成员内部类访问外部私有 ====================
        System.out.println("========== 练习1 ==========");
        // 要求：
        // 1. 定义外部类 Outer1，含 private String secret = "我是私有秘密"
        // 2. 在 Outer1 内定义成员内部类 Inner，方法 reveal() 打印 secret
        // 3. 在 main 中创建外部实例，再创建内部实例，调用 reveal()
        //
        // 提示：创建成员内部类实例用 outer.new Inner()

        // TODO: 在这里完成



        // ==================== 练习2：静态内部类 ====================
        System.out.println("\n========== 练习2 ==========");
        // 要求：
        // 1. 定义外部类 Outer2，含 static int count = 5 和 int instanceField = 9
        // 2. 在 Outer2 内定义静态内部类 StaticInner，方法 show() 打印 count
        // 3. 在 main 中直接创建 StaticInner 实例（不需要 Outer2 实例），调用 show()
        // 4. 思考：为什么静态内部类不能访问 instanceField？
        //
        // 提示：创建静态内部类用 new Outer2.StaticInner()

        // TODO: 在这里完成



        // ==================== 练习3：匿名内部类实现接口 ====================
        System.out.println("\n========== 练习3 ==========");
        // 要求：
        // 1. 定义接口 Greeting { void greet(String name); }
        // 2. 用匿名内部类创建 Greeting 实例，greet 打印 "你好, " + name
        // 3. 调用 greet("张三")
        // 4. 额外：用 Lambda 实现同样的功能（对比写法）
        //
        // 提示：匿名内部类 new Greeting() { ... }；函数式接口可用 Lambda

        // TODO: 在这里完成



        // ==================== 练习4：局部内部类与变量捕获 ====================
        System.out.println("\n========== 练习4 ==========");
        // 要求：
        // 1. 写方法 createCounter()，返回 Runnable
        // 2. 方法内定义局部变量 int start = 100
        // 3. 方法内定义局部内部类 Counter，run() 打印 start
        // 4. 返回 new Counter()，在 main 中调用其 run()
        //
        // 提示：局部内部类定义在方法体内，能捕获方法的局部变量

        // TODO: 在这里完成



        // ==================== 练习5：effectively final 陷阱识别 ====================
        System.out.println("\n========== 练习5 ==========");
        // 要求：以下代码有问题吗？如果有，说明原因并修复
        //
        // int total = 0;
        // Runnable r = () -> {
        //     total = total + 1;   // 这行会怎样？
        // };
        //
        // 思考：为什么 Lambda/匿名内部类捕获的局部变量不能修改？
        //
        // 修复方案（任选其一）：
        //   方案A：用数组 int[] total = {0};  在 Lambda 内 total[0]++
        //   方案B：用 AtomicInteger
        //   方案C：把计数封装成对象字段
        // 请实现方案A和方案B，分别打印结果

        // TODO: 在这里完成（实现方案A和方案B）



        // ==================== 练习6：综合 - 自定义迭代器 ====================
        System.out.println("\n========== 练习6 ==========");
        // 场景：实现一个简单的字符串列表，用成员内部类实现 Iterator<String>
        //
        // 要求：
        // 1. 定义外部类 StringList：
        //    - private String[] data = {"Java","Python","C++","Go"};
        //    - private int size = 4;
        //    - public Iterator<String> iterator() 方法，返回内部类实例
        // 2. 在 StringList 内定义成员内部类（或静态内部类）StringListIterator
        //    implements Iterator<String>，实现 hasNext()/next()
        //    提示：内部类需要访问 data 和 size，思考该用成员内部类还是静态内部类？
        // 3. 在 main 中：用 iterator 遍历 StringList 并打印每个元素
        //
        // 思考题（写注释回答）：如果 StringListIterator 只访问实例字段 data/size，
        //    它应该是成员内部类还是静态内部类？为什么？

        // TODO: 在这里完成



        System.out.println("\n所有练习完成！对比 答案/Sol10.java 查看逐行讲解与多解法");
    }
}
