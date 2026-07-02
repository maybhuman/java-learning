/**
 * 答案与详细讲解：JVM内存模型
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.util.ArrayList;
import java.util.List;

public class Sol35 {

    // 练习5 内存分布演示类
    static class Box {
        static int count = 0;     // 静态变量 → 方法区/元空间
        int data;                  // 实例变量 → 堆（随对象）
        Box(int d) { data = d; count++; }
    }

    // 练习6 内存泄漏示例
    static class Cache35 {
        static final List<byte[]> cache = new ArrayList<>();   // 静态集合，永不清理
        static void add(byte[] data) { cache.add(data); }
    }

    public static void main(String[] args) {

        // ==================== 练习1：JVM 内存参数 ====================
        System.out.println("========== 练习1 ==========");
        Runtime rt = Runtime.getRuntime();
        long maxMB = rt.maxMemory() / 1024 / 1024;
        long totalMB = rt.totalMemory() / 1024 / 1024;
        long freeMB = rt.freeMemory() / 1024 / 1024;
        System.out.printf("最大堆: %dMB%n", maxMB);
        System.out.printf("当前堆: %dMB%n", totalMB);
        System.out.printf("空闲: %dMB%n", freeMB);

        /*
         * 📚 JVM 内存参数：
         *
         * rt.maxMemory()：JVM 最大可用堆（-Xmx 设置）。
         * rt.totalMemory()：当前已分配堆（-Xms 初始，可增长到 max）。
         * rt.freeMemory()：已分配堆中的空闲部分。
         * 已用 ≈ total - free。
         *
         * 关键参数：
         *    -Xms：初始堆大小（如 -Xms512m）
         *    -Xmx：最大堆大小（如 -Xmx2g），生产建议 Xms=Xmx 避免动态扩容
         *    -Xss：每个线程栈大小（如 -Xss256k）
         *    -XX:MetaspaceSize：元空间
         *
         * 生产建议：
         *    -Xms = -Xmx（避免堆动态调整开销）
         *    堆大小一般设物理内存 1/2 ~ 2/3
         *    大对象多用 G1/ZGC 收集器
         *
         * ⚠️ maxMemory 是 -Xmx（上限），totalMemory 是当前已申请（≤max）。
         *    堆用满 total 后会扩容（直到 max），扩容时可能有停顿。
         *
         * 💡 监控：jmap -heap <pid>、VisualVM、Arthas 看运行时内存。
         *    生产用 JMX/Prometheus 持续监控。
         */


        // ==================== 练习2：栈溢出 ====================
        System.out.println("\n========== 练习2 ==========");
        try {
            recurse();
        } catch (StackOverflowError e) {
            System.out.println("栈溢出！递归深度: " + depth);
        }

        /*
         * 📚 栈溢出（StackOverflowError）：
         *
         * 每个方法调用创建一个栈帧（局部变量表、操作数栈等）压入线程栈。
         * 无限递归 → 栈帧不断累积 → 栈空间耗尽 → StackOverflowError。
         *
         * 栈大小由 -Xss 控制（默认 1MB Linux/Mac，Windows 32 位 320KB）。
         *    -Xss256k 减小栈 → 每个线程更省内存但递归深度更浅。
         *    -Xss1m 增大栈 → 递归更深但线程占内存更多。
         *
         * 栈 vs 堆：
         *    栈：线程私有，存栈帧（方法调用、局部变量），自动随方法进出。
         *    堆：线程共享，存对象，由 GC 管理。
         *
         * 为什么递归易栈溢出：
         *    每层递归一个栈帧，深递归累积快。
         *    尾递归优化（Scala/函数式语言有）Java 不支持，深递归只能改循环。
         *
         * ⚠️ 常见原因：
         *    - 无限递归（无终止条件）
         *    - 递归太深（应改迭代）
         *    - 死循环互相调用
         *
         * 修复：改递归为迭代，或加递归深度限制。
         *
         * 💡 深度受 -Xss 影响，本机默认栈下深度约几千到几万层。
         *    生产代码避免深递归。
         */


        // ==================== 练习3：堆溢出 ====================
        System.out.println("\n========== 练习3 ==========");
        List<byte[]> list = new ArrayList<>();
        try {
            for (int i = 0; i < Integer.MAX_VALUE; i++) {
                list.add(new byte[1024 * 1024]);   // 每次1MB
            }
        } catch (OutOfMemoryError e) {
            System.out.println("堆溢出！信息: " + e.getMessage());
            System.out.println("已添加约 " + list.size() + " MB");
        }

        /*
         * 📚 堆溢出（OutOfMemoryError: Java heap space）：
         *
         * 持续创建对象且被引用（GC 无法回收）→ 堆耗尽 → OOM。
         *
         * 堆大小由 -Xmx 控制（如 -Xmx2g）。
         *    本机默认堆（通常 1/4 物理内存）。
         *
         * 触发原因：
         *    1. 内存泄漏（对象被引用无法回收，如静态集合、缓存不清理）
         *    2. 一次性加载大对象（如读超大文件到内存）
         *    3. 堆设置过小
         *    4. 并发创建过多对象
         *
         * 排查工具：
         *    - -XX:+HeapDumpOnOutOfMemoryError：OOM 时生成堆转储（.hprof）
         *    - jmap -dump：手动生成
         *    - MAT/VisualVM 分析堆转储，找大对象/泄漏
         *    - jcmd <pid> GC.heap_info 看堆情况
         *
         * ⚠️ 注意：
         *    - OOM 是 Error 不是 Exception，catch Error 能捕获但程序状态可能已异常。
         *    - 生产用监控预警（内存使用率），别等 OOM。
         *    - catch OOM 后通常应重启或降级，而非继续。
         *
         * 💡 本例用 byte[] 快速占满堆，实际泄漏更隐蔽（缓慢增长）。
         *    好习惯：加 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/tmp
         *    出问题时有堆转储可分析。
         */


        // ==================== 练习4：字符串常量池 ====================
        System.out.println("\n========== 练习4 ==========");
        String a = "ab";
        String b = "a" + "b";          // 编译期折叠为 "ab"（常量）
        System.out.println("a==b(字面量折叠): " + (a == b));    // true

        String c = "a";
        String d = c + "b";           // 运行期拼接，结果在堆（StringBuilder）
        System.out.println("a==d(运行拼接): " + (a == d));       // false

        String e = d.intern();        // d.intern() 返回常量池中的 "ab"
        System.out.println("a==e(intern后): " + (a == e));       // true

        /*
         * 📚 字符串常量池（String Pool）：
         *
         * 1. 字面量（"ab"）在常量池，相同字面量复用同一对象。
         * 2. "a"+"b" 编译期折叠为 "ab"（都是字面量，编译器优化）→ 常量池。
         * 3. c+"b" 中 c 是变量，运行期用 StringBuilder 拼接 → 结果在堆（新对象）。
         * 4. intern()：把字符串放入常量池（若不存在）并返回常量池对象。
         *    d.intern() 后，d 的内容 "ab" 已在常量池，返回常量池对象 → a==e。
         *
         * 常量池位置：
         *    JDK 6 及以前：永久代（PermGen）。
         *    JDK 7+：移到堆中（永久代易 OOM，堆里更灵活）。
         *    JDK 8+：永久代废弃，用元空间（Metaspace，本地内存）存类元数据；
         *           字符串常量池仍在堆中。
         *
         * intern 的用途：
         *    - 减少重复字符串内存（大量相同字符串时）
         *    - 实现字符串 == 比较（不推荐依赖，intern 有性能开销）
         *
         * ⚠️ 陷阱：
         *    - 别用 == 比较字符串内容！常量池折叠是优化，不可依赖。
         *      a==b 为 true 是巧合（编译器优化），c+"b" 的 d 是堆对象。
         *    - intern 滥用：常量池也在堆，占内存；大量 intern 可能 Full GC。
         *    - new String("ab") 创建堆对象 + 常量池（若没有），堆对象 ≠ 常量池对象。
         *
         * 💡 生产代码用 equals 比较内容，intern 仅在明确需要内存优化时用。
         *
         * 内存图：
         *    栈: a, b, c, d, e (引用)
         *    堆: d 指向的 StringBuilder 生成的对象
         *    堆中常量池: "ab", "a" (字面量)
         *    intern 后 d 的内容 "ab" 已在常量池，e 指向常量池对象。
         */


        // ==================== 练习5：对象内存分布 ====================
        System.out.println("\n========== 练习5 ==========");
        Box b1 = new Box(10);
        Box b2 = new Box(20);
        System.out.println("b1.data=" + b1.data + ", b2.data=" + b2.data);   // 独立
        System.out.println("Box.count=" + Box.count + " (共享)");             // 2
        int local = 30;   // 局部变量在栈

        /*
         * 📚 对象内存分布：
         *
         * 1. 静态变量（static）：方法区/元空间（JDK8+ 元空间，类级别，所有实例共享）。
         *    Box.count 是类变量，b1/b2 共享同一个 count。
         *
         * 2. 实例变量（非 static）：随对象在堆。
         *    b1.data 和 b2.data 各自独立，在各自的 Box 对象里。
         *
         * 3. 局部变量：在栈帧（方法调用时分配）。
         *    int local = 30 在 main 的栈帧。
         *    基本类型局部变量直接在栈；引用类型局部变量引用在栈，对象在堆。
         *
         * 4. 引用 vs 对象：
         *    Box b1 = new Box(10);
         *    b1（引用）在栈，指向的 Box 对象在堆。
         *    多个引用可指向同一堆对象。
         *
         * 内存分布示例：
         *    栈(main):
         *      b1(引用) ──┐
         *      b2(引用) ──┼──→ 堆: Box对象1(data=10), Box对象2(data=20)
         *      local=30   │
         *    方法区:        │
         *      Box 类信息    │
         *      count=2 ←───┘ (所有 Box 共享)
         *
         * ⚠️ 注意：
         *    - 实例变量有默认值（int=0, 引用=null），局部变量无默认值（必须初始化）。
         *    - 数组也是对象，在堆。
         *    - 方法代码在方法区/元空间（JIT 编译后的机器码可能在本机内存）。
         *
         * 💡 理解内存分布有助于优化：
         *    - 频繁创建的小对象 → 堆压力 + GC（考虑对象池）
         *    - 大量局部基本类型 → 栈（快，自动回收）
         *    - 共享状态 → static（但要考虑线程安全）
         */


        // ==================== 练习6：内存泄漏排查 ====================
        System.out.println("\n========== 练习6 ==========");
        long before = Runtime.getRuntime().freeMemory();
        for (int i = 0; i < 1000; i++) {
            Cache35.add(new byte[1024]);   // 每次1KB，共1MB
        }
        long after = Runtime.getRuntime().freeMemory();
        System.out.printf("泄漏前空闲 %dMB, 后 %dMB, 占用 %dMB%n",
                before/1024/1024, after/1024/1024, (before-after)/1024/1024);

        /*
         * 📚 内存泄漏示例：
         *
         * Cache35.cache 是 static final List，add 的对象被它引用，永不释放。
         *    即使创建者已不在使用，GC 也无法回收（cache 仍引用）。
         *    随时间内存持续增长，最终 OOM。
         *
         * 为什么是泄漏：
         *    对象"无用了但无法回收"=泄漏。
         *    这里 cache 持续增长，1MB 是演示，实际泄漏可能缓慢（每天涨一点）。
         *
         * 修复方式：
         *    1. 及时清理：cache.clear() 或 remove 用完的项
         *    2. 限制大小：cache 大小上限，超了淘汰（LRU）
         *    3. 弱引用：WeakReference/SoftReference，GC 可回收
         *       WeakHashMap：key 弱引用，key 无强引用时条目自动清除
         *    4. 用专业缓存库：Caffeine/Guava Cache（有淘汰策略）
         *
         * 常见内存泄漏场景：
         *    1. static 集合持有对象（本例）—— 类生命周期长
         *    2. 未关闭的资源：流/连接未 close
         *    3. 监听器/回调未注销：注册后没移除
         *    4. ThreadLocal 未 remove：线程池线程复用，ThreadLocal 累积
         *    5. 内部类持有外部类引用（非 static 内部类隐含持有）
         *    6. 缓存无淘汰策略
         *
         * 排查工具：
         *    - jmap -dump 生成堆转储
         *    - MAT 分析：找"支配路径"（谁持有大对象）
         *    - jcmd GC.class_histogram 看对象分布
         *    - 监控内存曲线：持续增长不回落=泄漏
         *
         * ⚠️ 内存泄漏在 Java 里不同于 C（C 是忘记 free）：
         *    Java 的泄漏是"对象被引用无法回收"。
         *    现象：内存持续增长，GC 后不回落，最终 OOM。
         *
         * 💡 预防：
         *    - 资源用 try-with-resources
         *    - 监听器配对注销
         *    - ThreadLocal 用完 remove
         *    - 缓存设淘汰策略
         *    - 内部类能 static 就 static
         *    - 加 -XX:+HeapDumpOnOutOfMemoryError 便于排查
         *
         * 扩展：WeakReference/SoftReference/PhantomReference（引用队列），
         *    用于实现缓存、资源清理。见 java.lang.ref 包。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    static int depth = 0;
    static void recurse() {
        depth++;
        recurse();   // 无限递归
    }
}
