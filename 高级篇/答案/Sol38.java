/**
 * 答案与详细讲解：字节码
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 * 说明：字节码需 javap 命令行查看，本答案用代码+注释还原关键指令
 */

public class Sol38 {

    public static void main(String[] args) {

        // ==================== 练习1：javap 观察 ====================
        System.out.println("========== 练习1 ==========");
        // 命令：先 javac Sol38.java，再 javap -c -p Sol38
        // main 方法字节码大致：
        //   0: getstatic     #2   // Field java/lang/System.out:Ljava/io/PrintStream;
        //   3: ldc           #3   // String ========== 练习1 ==========
        //   5: invokevirtual #4   // Method PrintStream.println
        //   8: return
        System.out.println("(字节码观察见注释，运行无特殊输出)");

        /*
         * 📚 javap -c 反汇编：
         *
         * System.out.println("...") 的字节码：
         *    getstatic #2    // 读静态字段 System.out（PrintStream）
         *    ldc #3           // 把字符串常量压栈
         *    invokevirtual #4 // 调用 println 实例方法
         *
         * 每条指令：
         *    操作码（1字节）+ 操作数（可选）
         *    #2/#3/#4 是常量池索引（常量池存字段/方法/字面量引用）。
         *
         * System.out.println 对应：
         *    invokevirtual（PrintStream.println 是实例方法，运行时分派）。
         *
         * 三种 invoke 对比：
         *    invokevirtual：实例方法（动态分派，按实际类型找方法）
         *    invokestatic：静态方法（编译期确定）
         *    invokespecial：构造器/super/private（静态分派）
         *
         * 常用 javap 选项：
         *    -c 反汇编字节码
         *    -p 显示私有成员
         *    -v 完整（含常量池、版本号）
         *    -l 行号表+局部变量表
         *
         * 💡 排查技巧：看不懂的行为反汇编字节码，如泛型擦除、自动装箱、Lambda 实现。
         *
         * ⚠️ 注意：字节码指令可能因编译器优化与源码不一一对应。
         *    如 String + 可能优化为 StringBuilder。
         */


        // ==================== 练习2：常见指令识别 ====================
        System.out.println("\n========== 练习2 ==========");
        System.out.println("add(3,5) = " + add(3, 5));

        /*
         * 📚 add 方法的字节码：
         *    int add(int a, int b) { return a + b; }
         *
         * 字节码：
         *    iload_1    // 第1个参数 a（局部变量表槽1，槽0是this）入操作数栈
         *    iload_2    // 第2个参数 b（槽2）入栈
         *    iadd       // 弹出栈顶两 int 相加，结果入栈
         *    ireturn    // 返回栈顶 int
         *
         * 指令作用：
         *    iload_n：把局部变量表第 n 槽的 int 压入操作数栈。
         *      n=0 是 this（实例方法），n=1,2 是参数 a,b。
         *    iadd：栈式运算——弹出两个操作数相加，结果压回栈。
         *    ireturn：返回栈顶 int 给调用者。
         *
         * 栈式执行（vs 寄存器式）：
         *    JVM 字节码是栈式——操作数通过操作数栈传递。
         *    如 a+b：a 入栈、b 入栈、iadd 弹出相加结果入栈。
         *    x86 是寄存器式——直接对寄存器运算。
         *    栈式更紧凑（指令短）但指令多（要入栈出栈）。
         *
         * 局部变量表槽：
         *    实例方法槽0=this，槽1+是参数和局部变量。
         *    静态方法无 this，槽0 起是参数。
         *    long/double 占2槽。
         *
         * 💡 看字节码能理解：
         *    - 方法参数传递（值拷贝进局部变量表）
         *    - 运算通过操作数栈
         *    - 返回值压栈后 ireturn
         */


        // ==================== 练习3：i++ 的字节码 ====================
        System.out.println("\n========== 练习3 ==========");
        System.out.println("inc(5) = " + inc(5));   // 6

        /*
         * 📚 i++ 的字节码（理解非原子）：
         *
         * int inc(int i) { i++; return i; }
         *
         * 字节码：
         *    iload_1     // 读 i 入栈
         *    iinc 1, 1   // 局部变量表槽1 自增1（直接改局部变量，不经栈）
         *    iload_1     // 再读 i（已+1）入栈
         *    ireturn
         *
         * 为什么 i++ 非原子？
         *    看似 iinc 是一条指令，但"读-改-写"对共享变量非原子：
         *
         *    i++ 实际是：
         *    1. 读 i 到寄存器/栈（iload）
         *    2. 加1（iinc 或 iadd）
         *    3. 写回 i（istore）
         *
         *    多线程并发 i++：
         *    线程A 读 i=0，线程B 读 i=0（都读到旧值），
         *    A 写 i=1，B 写 i=1（丢失一次自增，应为2）。
         *
         *    局部变量 iinc 是原子的（单条指令改局部变量表），
         *    但对共享字段/数组元素，i++ 仍是读-改-写多步，非原子。
         *
         *    字段 i++：getfield + iinc + putfield，三步，并发不安全。
         *
         * 解决（见 24/28 课）：
         *    - synchronized
         *    - AtomicInteger（CAS 原子）
         *    - volatile 不够（只保证可见性，不保证 i++ 原子）
         *
         * 💡 字节码揭示"i++ 非原子"的本质：
         *    getfield（读）+ iadd（加）+ putfield（写），多步操作，
         *    中间可被其他线程插入。
         *
         * ⚠️ 误区：以为 iinc 单指令就原子。iinc 对局部变量原子，对字段非原子。
         *    字段的 i++ 要拆成 getfield/iadd/putfield。
         *
         * 扩展：i++ vs ++i 字节码
         *    i++ 先用旧值后加；++i 先加后用。
         *    在表达式里行为不同，但单独语句 i++; ++i; 字节码可能相同（编译优化）。
         */


        // ==================== 练习4：Lambda 的 invokedynamic ====================
        System.out.println("\n========== 练习4 ==========");
        Runnable r = () -> System.out.println("lambda");
        r.run();

        /*
         * 📚 Lambda 与 invokedynamic：
         *
         * Runnable r = () -> System.out.println("lambda");
         *
         * 字节码：
         *    invokedynamic #5   // Lambda 元工厂（运行时生成调用点）
         *
         * Lambda 没有匿名类，运行时怎么实现？
         *
         * 匿名内部类（JDK 7-）：
         *    new Runnable(){...} 编译生成 Sol38$1.class（独立类）。
         *    每次创建匿名类实例，有类加载和对象开销。
         *
         * Lambda（JDK 8+）用 invokedynamic：
         *    1. 编译期不生成类，只记录 Lambda 的"元信息"（方法体、签名）。
         *    2. 首次执行时，引导方法（LambdaMetafactory）运行时生成适配器类。
         *    3. 适配器实现函数式接口，调用 Lambda 方法体。
         *    4. 后续直接调用缓存的适配器。
         *
         * invokedynamic 优势：
         *    - 无需编译期生成类（匿名类生成 Sol38$1.class）
         *    - 运行时按需生成，更轻量
         *    - 实现策略可优化（JVM 可选用内部类、方法句柄等）
         *
         * 与匿名内部类区别：
         *    - 匿名类：编译期生成 .class，有类加载开销。
         *    - Lambda：运行时 invokedynamic，首次稍慢但后续快，不污染类空间。
         *    - this 指向：匿名类 this=匿名类实例；Lambda this=外部类实例。
         *
         * 💡 验证：javap 看 Lambda 是 invokedynamic，匿名内部类是 new+invokespecial。
         *    Lambda 的适配器类名形如 Sol38$$Lambda$1（运行时生成，javap 看不到源）。
         *
         * 字符串拼接也用 invokedynamic（JDK 9+，StringFactory）：
         *    "a"+b 编译为 invokedynamic makeConcatWithConstants，比 StringBuilder 更优。
         *    JDK 8 仍是 StringBuilder.append。
         *
         * ⚠️ 注意：Lambda 捕获变量需 effectively final（见 32 课），
         *    底层是捕获值拷贝到适配器字段。
         *
         * 扩展：方法引用（String::length）也用 invokedynamic，
         *    指向已有方法而非生成新方法体。
         */


        // ==================== 练习5：字符串拼接 ====================
        System.out.println("\n========== 练习5 ==========");
        String c = "c";
        String s = "a" + "b" + c;   // 含变量的拼接
        System.out.println(s);

        // 循环拼接（慢）
        String result = "";
        for (int i = 0; i < 3; i++) result += i;   // ❌ 每次 new StringBuilder
        System.out.println(result);

        /*
         * 📚 字符串拼接的字节码：
         *
         * "a" + "b" + c（c 是变量）：
         *    JDK 8：编译为 StringBuilder.append
         *       new StringBuilder
         *       append("a").append("b").append(c)
         *       toString
         *    JDK 9+：invokedynamic makeConcatWithConstants（更优）
         *
         *    全字面量 "a"+"b"：编译期折叠为 "ab"（常量池），不生成 StringBuilder。
         *
         * 循环里 += 为什么慢？
         *    result += i 等价 result = new StringBuilder().append(result).append(i).toString();
         *    每次循环：
         *    1. new StringBuilder（创建对象）
         *    2. append(result)（复制旧 result 全部内容）
         *    3. append(i)
         *    4. toString（创建新 String）
         *    n 次循环是 O(n²) 复制量（1+2+...+n）。
         *
         * 优化：循环外创建一个 StringBuilder
         *    StringBuilder sb = new StringBuilder();
         *    for(...) sb.append(i);
         *    String result = sb.toString();
         *    O(n)，无重复创建。
         *
         * 为什么编译器不自动优化循环 +=？
         *    编译器只能做局部优化，跨循环的 StringBuilder 复用需程序语义判断，
         *    保守起见每次 += 都 new（保证正确性）。
         *
         * 💡 字节码揭示性能：
         *    - 单次拼接 "a"+b：编译器用 StringBuilder/invokedynamic，没问题。
         *    - 循环拼接：每次 new StringBuilder，O(n²)，必须手动用 StringBuilder。
         *
         * ⚠️ 现代 JDK（9+）invokedynamic 优化了单次拼接，
         *    但循环里 += 仍每次生成新调用，手动 StringBuilder 仍必要。
         *
         * 扩展：
         *    - String.concat 也创建新对象（不可变）。
         *    - String.join("/","a","b") 内部用 StringJoiner（JDK 8+）。
         *    - 大量拼接考虑 StringJoiner 或预分配 StringBuilder 容量。
         *
         * 💡 字节码让"为什么循环 += 慢"有了客观证据（new StringBuilder 在循环内）。
         *    见基础篇 12 课常用类、进阶篇性能优化。
         */


        // ==================== 练习6：AOP/CGLIB 原理 ====================
        System.out.println("\n========== 练习6 ==========");

        /*
         * 📚 JDK 动态代理 vs CGLIB（字节码增强）：
         *
         * JDK 动态代理（Proxy.newProxyInstance）：
         *    只能代理接口。
         *    原理：运行时生成实现指定接口的代理类（字节码），
         *          方法调用转发到 InvocationHandler.invoke。
         *    代理类 implements 接口，是接口的实例。
         *    局限：目标类无接口则无法代理。
         *
         * CGLIB（Code Generation Library）：
         *    代理普通类（无需接口）。
         *    原理：运行时生成被代理类的子类（字节码），重写方法织入增强逻辑。
         *    代理类 extends 目标类，是子类实例。
         *    用 ASM 生成字节码。
         *
         *    Enhancer enhancer = new Enhancer();
         *    enhancer.setSuperclass(Target.class);   // 父类=目标类
         *    enhancer.setCallback(interceptor);       // 方法拦截器
         *    Target proxy = (Target) enhancer.create();
         *
         * final 方法为什么不能被 CGLIB 代理？
         *    CGLIB 靠生成子类+重写方法织入逻辑。
         *    final 方法不能被重写（Java 语义），CGLIB 无法代理它——
         *    调用 final 方法直接走父类，不经过拦截器。
         *    同理 final 类不能被 CGLIB 代理（不能继承）。
         *
         * Spring AOP 选择：
         *    - 目标类有接口 → JDK 动态代理（默认）
         *    - 目标类无接口 → CGLIB（生成子类）
         *    - 可强制用 CGLIB（proxyTargetClass=true）
         *
         * 字节码增强应用：
         *    - AOP（Spring/AspectJ）：事务、日志、权限等横切
         *    - ORM 延迟加载：Hibernate 代理实体
         *    - Mock 框架：Mockito 代理被测对象
         *    - 性能监控：APM agent（SkyWalking/Pinpoint）
         *    - 代码覆盖率：JaCoCo 注入统计代码
         *
         * 原理总结：
         *    字节码增强 = 运行时生成/修改 .class 字节码。
         *    ASM（底层）→ CGLIB/Javassist（高层）→ Spring AOP（应用）。
         *    理解字节码是看懂这些框架"魔法"的钥匙。
         *
         * ⚠️ 注意：
         *    - CGLIB 代理需目标类非 final、方法非 final。
         *    - JDK 9 模块系统对反射/字节码增强有限制（--add-opens）。
         *    - 字节码增强有性能开销（首次生成类），适合框架级使用。
         *
         * 💡 这就是"面向切面编程"的底层——
         *    不改业务代码，通过代理/字节码织入横切逻辑。
         *    事务、日志、缓存等声明式功能都建立在此之上。
         *
         * 扩展：AspectJ 编译时织入（CTW）比运行时代理更彻底，
         *    可对构造器、字段访问等织入，但需编译器支持。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    static int add(int a, int b) { return a + b; }
    static int inc(int i) { i++; return i; }
}
