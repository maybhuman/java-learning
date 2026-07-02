/**
 * 答案与详细讲解：内部类
 *
 * 本文件包含：
 * - 所有练习的标准答案
 * - 详细的逐行注释讲解（含"为什么"）
 * - 多种解法对比
 * - 常见错误分析
 * - 扩展知识点
 *
 * 建议：先独立完成练习，再查看本答案
 */

import java.util.Iterator;

public class Sol10 {

    // ==================== 练习1 相关类型定义 ====================

    /** 外部类：演示成员内部类访问外部私有 */
    static class Outer1 {
        private String secret = "我是私有秘密";

        /** 成员内部类：持有 Outer1 实例引用，可直接访问 secret */
        class Inner {
            void reveal() {
                // 直接访问外部类私有成员——这是内部类的特权
                System.out.println("秘密是: " + secret);
            }
        }
    }

    /** 外部类：演示静态内部类 */
    static class Outer2 {
        static int count = 5;
        int instanceField = 9;

        /** 静态内部类：不持有 Outer2 实例引用 */
        static class StaticInner {
            void show() {
                System.out.println("count = " + count);   // ✅ 静态成员可访问
                // System.out.println(instanceField);       // ❌ 不能访问实例成员
            }
        }
    }

    /** 练习3 的接口 */
    interface Greeting {
        void greet(String name);
    }

    public static void main(String[] args) {

        // ==================== 练习1：成员内部类访问外部私有 ====================
        System.out.println("========== 练习1 ==========");

        Outer1 outer = new Outer1();
        Outer1.Inner inner = outer.new Inner();   // 必须用 outer.new 创建成员内部类实例
        inner.reveal();

        /*
         * 📚 知识点讲解：
         *
         * 1. 为什么成员内部类能访问外部私有成员？
         *    编译后，内部类是独立类 Outer1$Inner.class。JVM 层面私有成员不能跨类访问。
         *    编译器为此生成一个「合成访问方法」(如 access$0)，内部类调用它来间接读取 secret。
         *    所以「访问私有」是编译期的语法糖。
         *
         * 2. 为什么创建成员内部类实例需要外部实例 (outer.new Inner())？
         *    成员内部类隐含持有一个外部实例引用（编译器加字段 this$0）。
         *    没有外部实例，内部实例就无法构造。
         *
         * 3. 内存关系：
         *    outer(栈引用) → Outer1对象(堆) ←── this$0 ── Inner对象(堆)
         *    Inner 通过 this$0 访问 outer 的字段。
         */


        // ==================== 练习2：静态内部类 ====================
        System.out.println("\n========== 练习2 ==========");

        // 静态内部类不需要外部实例
        Outer2.StaticInner si = new Outer2.StaticInner();
        si.show();

        /*
         * 📚 为什么静态内部类不能访问 instanceField？
         *
         * instanceField 是实例字段——属于某个 Outer2 对象。
         * 静态内部类不持有任何 Outer2 实例（没有 this$0），所以无从得知该访问哪个对象的 instanceField。
         *
         * 对比成员内部类：
         *    成员内部类 → 有 this$0 → 可访问 outer 实例的 instanceField
         *    静态内部类 → 无 this$0 → 只能访问 outer 的 static 成员
         *
         * 💡 最佳实践：不需要访问外部实例时，优先用静态内部类。
         *    它不持有外部引用，避免内存泄漏，也不强制外部实例存在。
         *    JDK 集合中 HashMap.Node、ArrayList.Itr 都是静态内部类。
         */


        // ==================== 练习3：匿名内部类实现接口 ====================
        System.out.println("\n========== 练习3 ==========");

        // 解法1：匿名内部类
        Greeting g1 = new Greeting() {
            @Override
            public void greet(String name) {
                System.out.println("你好, " + name);
            }
        };
        g1.greet("张三");

        // 解法2：Lambda（函数式接口才能用，更简洁）
        Greeting g2 = (name) -> System.out.println("你好, " + name);
        g2.greet("李四");

        // 解法3：方法引用 + 标准输出（扩展）
        Greeting g3 = name -> System.out.println("嗨, " + name);
        g3.greet("王五");

        /*
         * 📚 匿名内部类 vs Lambda：
         *
         * 1. 匿名内部类会生成独立的 .class（Outer$1.class），创建新对象、有完整类结构。
         * 2. Lambda 使用 invokedynamic，JDK 8+ 不生成额外类，更轻量。
         * 3. this 指向不同：
         *    匿名内部类里 this = 匿名类实例
         *    Lambda 里 this = 外围类实例（不引入新作用域）
         * 4. Lambda 只能用于函数式接口（只有一个抽象方法的接口）。
         *    匿名内部类可用于任意接口/类，还能定义额外方法、字段。
         *
         * ⚠️ 选择原则：
         *    - 函数式接口 + 简单逻辑 → Lambda
         *    - 需要多个方法/状态/this 指向自身 → 匿名内部类
         */


        // ==================== 练习4：局部内部类与变量捕获 ====================
        System.out.println("\n========== 练习4 ==========");

        Runnable r = createCounter();
        r.run();   // 打印 start

        /*
         * 📚 变量捕获机制：
         *
         * 局部内部类/匿名内部类访问方法局部变量时，变量必须是 final 或 effectively final。
         *
         * 为什么？
         * 方法返回后栈帧销毁，局部变量不复存在，但返回的内部类实例可能稍后才被调用。
         * 编译器把捕获的变量「拷贝」一份存到内部类实例的字段里。
         * 若允许修改，会出现「外部变量」与「内部类拷贝」不一致的歧义。
         * 所以要求不可变，保证拷贝语义清晰。
         *
         * 这就是「闭包」——内部类捕获了定义时的环境变量。
         */


        // ==================== 练习5：effectively final 陷阱 ====================
        System.out.println("\n========== 练习5 ==========");

        /*
         * ❌ 错误代码：
         *    int total = 0;
         *    Runnable r = () -> { total = total + 1; };   // 编译错误
         *
         * 原因：total 被 Lambda 捕获，必须是 effectively final，不能在 Lambda 内修改。
         */

        // 方案A：用数组（数组本身是对象，final 只是引用不可变，元素可变）
        int[] totalA = {0};
        Runnable rA = () -> {
            totalA[0]++;   // 修改的是数组元素，不是数组引用本身
        };
        rA.run(); rA.run();
        System.out.println("方案A 计数: " + totalA[0]);   // 2

        // 方案B：用 AtomicInteger（线程安全的可变计数器）
        java.util.concurrent.atomic.AtomicInteger totalB = new java.util.concurrent.atomic.AtomicInteger(0);
        Runnable rB = () -> totalB.incrementAndGet();
        rB.run(); rB.run(); rB.run();
        System.out.println("方案B 计数: " + totalB.get());   // 3

        /*
         * 📚 为什么这些方案可行？
         *
         * 方案A：int[] totalA 是 effectively final（引用不再改变），Lambda 捕获的是引用。
         *        改 totalA[0] 改的是数组元素，不是引用本身，不违反 final 语义。
         * 方案B：AtomicInteger 引用不变，调用其方法改变内部状态，同理。
         *
         * 💡 最佳实践：
         *    - 单线程计数 → 用 long[] 或自定义包装类
         *    - 多线程计数 → 用 AtomicInteger/LongAdder
         *    - 更复杂状态 → 把状态封装成对象字段（最清晰）
         *
         * ⚠️ 这类「用数组绕过 final」是常见技巧，但可读性差，仅在简单场景使用。
         */


        // ==================== 练习6：综合 - 自定义迭代器 ====================
        System.out.println("\n========== 练习6 ==========");

        StringList list = new StringList();
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }

        /*
         * 📚 成员内部类 vs 静态内部类的选择：
         *
         * StringListIterator 需要访问 StringList 实例的 data 和 size 字段（实例成员）。
         * 因此它必须是「成员内部类」——持有 StringList 实例引用，才能访问实例字段。
         *
         * 若改为静态内部类，则需手动传入 StringList 引用：
         *    static class Itr implements Iterator<String> {
         *        private final StringList owner;
         *        Itr(StringList owner) { this.owner = owner; }
         *        // 通过 owner.data / owner.size 访问
         *    }
         * 这正是 JDK 中 ArrayList.Itr 的做法（静态内部类 + 手动持有外部引用），
         * 因为 JDK 源码风格偏好静态内部类以避免隐式引用。
         *
         * 两种都正确，区别在「自动持有引用」还是「显式传引用」。
         */

        System.out.println("\n✅ 所有答案与讲解完成！对比你的答案，理解差异。");
    }

    // ==================== 练习4 的方法 ====================

    static Runnable createCounter() {
        int start = 100;   // effectively final（只赋值一次，不再修改）

        // 局部内部类：定义在方法内，作用域限于本方法
        class Counter implements Runnable {
            @Override
            public void run() {
                System.out.println("captured start = " + start);   // 捕获 start
            }
        }
        return new Counter();   // 返回时栈帧销毁，但 start 已被拷贝带走
    }

    /*
     * 📚 扩展：如果想在局部内部类里「修改」start 呢？
     *
     * 不能直接改（effectively final）。可以用包装：
     *    int[] start = {100};
     *    class Counter implements Runnable {
     *        public void run() { start[0]++; System.out.println(start[0]); }
     *    }
     * 这与练习5的方案A同理——捕获引用，修改元素。
     */
}


// ==================== 练习6 的类型（外部类，因 Sol10 已占用 public class） ====================

class StringList {
    private String[] data = {"Java", "Python", "C++", "Go"};
    private int size = 4;

    public Iterator<String> iterator() {
        return new StringListIterator();   // 成员内部类自动持有 StringList 引用
    }

    /** 成员内部类：实现迭代器，可访问外部实例的 data/size */
    private class StringListIterator implements Iterator<String> {
        private int cursor = 0;

        @Override
        public boolean hasNext() {
            return cursor < size;          // 直接访问外部实例的 size
        }

        @Override
        public String next() {
            return data[cursor++];         // 直接访问外部实例的 data
        }
    }
}
