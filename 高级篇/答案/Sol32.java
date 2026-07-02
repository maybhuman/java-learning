/**
 * 答案与详细讲解：Lambda表达式
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.*;
import java.util.function.*;

public class Sol32 {

    // 练习2 自定义函数式接口
    @FunctionalInterface
    interface Calc {
        int apply(int a, int b);
    }

    public static void main(String[] args) {

        // ==================== 练习1：Lambda 基础 ====================
        System.out.println("========== 练习1 ==========");

        // 匿名内部类
        Runnable r1 = new Runnable() {
            @Override
            public void run() { System.out.println("匿名内部类"); }
        };
        r1.run();

        // Lambda（函数式接口才能用）
        Runnable r2 = () -> System.out.println("Lambda");
        r2.run();

        // Lambda 排序（降序）
        List<Integer> nums = new ArrayList<>(Arrays.asList(3, 1, 4, 1, 5, 9, 2, 6));
        nums.sort((a, b) -> b - a);
        System.out.println("降序: " + nums);

        /*
         * 📚 Lambda vs 匿名内部类：
         *
         * Lambda 是函数式接口（只有一个抽象方法）的实例简写。
         *    (参数) -> {方法体}  或  参数 -> 表达式
         *
         * 简洁在哪：
         *    匿名内部类要 new Runnable(){ public void run(){...} }，样板多。
         *    Lambda 只写核心逻辑 () -> ...，编译器推断类型和方法。
         *
         * Lambda 本质：
         *    - 函数式接口的实例
         *    - JDK 8 用 invokedynamic 实现，不生成额外类
         *    - this 指向外部类实例（匿名内部类 this 指向匿名类自身）
         *
         * 语法变体：() -> expr / x -> x*2 / (a,b) -> a+b / (a,b) -> {..; return;}
         *
         * ⚠️ 只能用于函数式接口（一个抽象方法）。@FunctionalInterface 校验（可选）。
         *
         * 💡 JDK 8 后，集合遍历/排序/转换多用 Lambda + Stream。
         */


        // ==================== 练习2：自定义函数式接口 ====================
        System.out.println("\n========== 练习2 ==========");
        Calc add = (a, b) -> a + b;
        Calc sub = (a, b) -> a - b;
        Calc mul = (a, b) -> a * b;
        System.out.println("10+3=" + add.apply(10, 3));
        System.out.println("10-3=" + sub.apply(10, 3));
        System.out.println("10*3=" + mul.apply(10, 3));

        /*
         * 📚 自定义函数式接口：
         *
         * @FunctionalInterface：标记并校验只有一个抽象方法。
         *    不加也能用 Lambda，但加了能防止误加方法破坏函数式。
         *
         * 函数式接口允许的非抽象方法（不影响判定）：
         *    - default 方法、static 方法、Object 的 public 方法（如 equals）
         *
         * 💡 优先用 JDK 内置函数式接口（Function/Consumer...），避免自定义泛滥。
         *    仅当语义明确时自定义（Calc 比 BiFunction 更语义化）。
         *
         * ⚠️ 两个抽象方法 → 不再函数式 → Lambda 编译错误。
         *    @FunctionalInterface 能编译期报错。
         */


        // ==================== 练习3：方法引用 ====================
        System.out.println("\n========== 练习3 ==========");
        List<String> words = Arrays.asList("Java", "Go", "C");
        List<Integer> lengths = words.stream().map(String::length).toList();
        System.out.println("长度: " + lengths);
        words.forEach(System.out::println);

        // 构造器引用：Supplier<ArrayList> = ArrayList::new
        Supplier<ArrayList<String>> factory = ArrayList::new;
        ArrayList<String> list = factory.get();
        list.add("构造器引用创建的列表");
        System.out.println(list);

        /*
         * 📚 方法引用（Method Reference）：
         *
         * 当 Lambda 体只是调用一个方法时，用方法引用简写：
         *    x -> String.valueOf(x)  →  String::valueOf
         *
         * 四种形式：
         *    1. 静态方法引用：类名::静态方法（String::valueOf）
         *    2. 实例方法引用：实例::方法（System.out::println）
         *    3. 类名实例方法：类名::实例方法（String::length，第一参当接收者）
         *       words.stream().map(String::length) 等价 s -> s.length()
         *    4. 构造器引用：类名::new（ArrayList::new）
         *       Supplier<ArrayList> s = ArrayList::new; s.get() → new ArrayList()
         *
         * 类名实例方法引用（第3种）易混：
         *    String::length 在 map(String) 中，等价 s -> s.length()。
         *    编译器据上下文推断：第一参数是接收者。
         *
         * ⚠️ 何时用方法引用：Lambda 只调用一个方法且参数顺序匹配时。
         *    复杂逻辑还是用 Lambda。可读性优先，不强求。
         *
         * 💡 构造器引用配合 map 可批量构造对象。
         *    常见：stream().map(String::toUpperCase).forEach(System.out::println)。
         */


        // ==================== 练习4：四大函数式接口 ====================
        System.out.println("\n========== 练习4 ==========");

        // Function<T,R>：T→R（转换）
        Function<String, Integer> str2len = String::length;
        System.out.println("长度: " + str2len.apply("hello"));

        // Consumer<T>：消费 T 无返回
        Consumer<String> printer = System.out::println;
        printer.accept("Consumer 打印");

        // Predicate<T>：T→boolean（判断）
        Predicate<String> isEmpty = String::isEmpty;
        System.out.println("空? " + isEmpty.test(""));

        // Supplier<T>：提供 T（无参生产）
        Supplier<String> defaultName = () -> "匿名";
        System.out.println("默认: " + defaultName.get());

        // BiFunction<T,U,R>：T,U→R
        BiFunction<Integer, Integer, Integer> sum = Integer::sum;
        System.out.println("和: " + sum.apply(3, 5));

        /*
         * 📚 JDK 内置函数式接口（java.util.function）：
         *
         * Function<T,R>     apply(T)→R           转换
         * Consumer<T>       accept(T)             消费（副作用）
         * Predicate<T>      test(T)→boolean        判断
         * Supplier<T>       get()→T               生产（无参）
         * BiFunction<T,U,R> apply(T,U)→R          双参转换
         *
         * 基本类型优化变体（避免装箱）：
         *    IntFunction/R/ToIntFunction、IntConsumer、IntPredicate、IntSupplier...
         *    频繁操作基本类型用 Int 版（避免 Integer 装箱开销）。
         *
         * 复合操作：
         *    Function<String,String> f = String::toUpperCase;
         *    f = f.andThen(s -> s + "!");   // 先 toUpperCase 再加!
         *    f.compose(g)                    // 先 g 再 this
         *
         * Predicate 组合：predicate.and(p2).or(p3).negate()
         *
         * 💡 Stream API 大量用这些：
         *    filter(Predicate)、map(Function)、forEach(Consumer)、collect(Supplier,...)
         *
         * ⚠️ 自定义前先查是否有内置。优先复用，减少类型爆炸。
         *
         * Consumer 的副作用：纯函数式避免副作用，但 Consumer 设计就是为副作用（打印、收集），
         *    用时注意线程安全（并行流里改共享状态有竞态）。
         */


        // ==================== 练习5：闭包 ====================
        System.out.println("\n========== 练习5 ==========");
        int base = 10;
        Function<Integer, Integer> addBase = x -> x + base;   // 捕获 base
        System.out.println(addBase.apply(5));   // 15
        // base = 20;  // ❌ 编译错误：base 被 Lambda 捕获后不能改（effectively final）

        /*
         * 📚 闭包与 effectively final：
         *
         * Lambda 捕获外部局部变量 base，形成闭包。
         *    即使方法返回、base 栈帧销毁，Lambda 仍持有 base 的拷贝。
         *
         * effectively final 要求：被捕获的局部变量必须只赋值一次（不再修改）。
         *    显式 final 或隐式（赋值后不改）都行。
         *
         * 为什么要求 effectively final？
         *    Lambda 捕获的是"值拷贝"（非引用）。
         *    若允许修改 base，"Lambda 内的拷贝"与"外部 base"会不一致。
         *    为保证拷贝语义清晰，要求不可变。（与内部类捕获同理，见基础篇 10 课）
         *
         * 变通（需可变）：
         *    - 数组 int[] base = {10}，改 base[0]（引用不变）
         *    - AtomicInteger
         *    - 把状态封装成对象字段
         *
         * 成员变量（实例字段）不受限制：Lambda 可自由读写外部类实例字段（通过 this 访问）。
         *
         * ⚠️ 循环里捕获循环变量 i，需拷贝：
         *    for (int i=0;i<n;i++){
         *        final int fi = i;   // 拷贝
         *        runnables.add(() -> use(fi));
         *    }
         *
         * 💡 对比 JS：JS 闭包捕获变量引用（可变），Java 选择不可变拷贝，避免并发和作用域问题。
         */


        // ==================== 练习6：数据处理管道 ====================
        System.out.println("\n========== 练习6 ==========");
        List<Integer> data = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        int result = data.stream()
                .filter(n -> n % 2 == 0)       // 过滤偶数
                .map(n -> n * n)               // 平方
                .sorted()                      // 排序
                .limit(3)                     // 取前3
                .mapToInt(Integer::intValue)   // 转 IntStream
                .sum();                        // 求和
        System.out.println("偶数平方前3和: " + result);   // 4+16+36=56

        /*
         * 📚 Stream + Lambda 数据管道：
         *
         * Stream 三类操作：
         *    中间操作（惰性）：filter/map/sorted/limit/distinct/flatMap
         *    终止操作（触发执行）：forEach/collect/reduce/count/sum
         *    短路操作：findFirst/findAny/anyMatch/limit
         *
         * 惰性求值：
         *    中间操作不立即执行，遇到终止操作才触发整个管道。
         *    这样能优化（如 limit 后不再处理后续元素）。
         *
         * 本例：偶数 2,4,6,8,10 → 平方 4,16,36,64,100 → 排序 → 前3: 4,16,36 → 和 56
         *
         * mapToInt：
         *    Stream<Integer> 装箱，sum 要 IntStream。
         *    mapToInt(Integer::intValue) 拆箱成 IntStream，sum 高效（避免装箱）。
         *
         * 为什么用 Stream：
         *    - 声明式：描述"做什么"而非"怎么做"
         *    - 可组合：链式易重构
         *    - 并行：.parallel() 自动并行（注意线程安全）
         *    - 惰性：短路操作高效
         *
         * ⚠️ 陷阱：
         *    - Stream 只能消费一次（终止后失效），复用用 Supplier<Stream>。
         *    - 并行流 .parallel() 用公共 ForkJoinPool，阻塞操作拖累全局（见 29 课）。
         *    - sorted 有状态中间操作，需缓冲全部元素，大数据注意。
         *
         * 💡 现代数据处理首选 Stream（类似 SQL 声明式查询）。
         *    下节课 33 Stream-API 详讲。
         *
         * 扩展：reduce 归约
         *    data.stream().filter(...).reduce(0, Integer::sum)   // 求和另一写法
         *    collect(Collectors.toList())   // 收集成 List
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }
}
