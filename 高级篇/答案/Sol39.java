/**
 * 答案与详细讲解：JVM调优
 *
 * 含：标准答案 + 逐行注释 + "为什么"讲解 + 多解法 + 常见错误 + 扩展知识
 */

import java.lang.management.*;
import java.util.*;

public class Sol39 {

    public static void main(String[] args) {

        // ==================== 练习1：JVM 参数 ====================
        System.out.println("========== 练习1 ==========");
        Runtime rt = Runtime.getRuntime();
        System.out.printf("最大堆(-Xmx): %dMB%n", rt.maxMemory() / 1024 / 1024);
        System.out.printf("当前堆: %dMB%n", rt.totalMemory() / 1024 / 1024);
        System.out.printf("空闲: %dMB%n", rt.freeMemory() / 1024 / 1024);
        System.out.printf("CPU核心: %d%n", rt.availableProcessors());

        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();
        System.out.println("堆使用: " + mem.getHeapMemoryUsage());
        System.out.println("非堆使用: " + mem.getNonHeapMemoryUsage());

        /*
         * 📚 JVM 参数获取：
         *
         * Runtime：最简单的运行时信息。
         *    maxMemory = -Xmx（堆上限）
         *    totalMemory = 当前已分配堆（≤max，可增长）
         *    freeMemory = totalMemory 中空闲部分
         *    availableProcessors = -XX:ActiveProcessorCount 或系统 CPU 数
         *
         * ManagementFactory（JMX）：更丰富的管理信息。
         *    MemoryMXBean：堆/非堆使用详情（init/used/committed/max）。
         *    MemoryPoolMXBean：各内存池（Eden/Survivor/Old/Metaspace）。
         *    GarbageCollectorMXBean：GC 次数/时间。
         *    ThreadMXBean：线程信息、死锁检测。
         *
         * maxMemory 由 -Xmx 控制：
         *    是的。-Xmx 设最大堆，Runtime.maxMemory() 返回它。
         *    生产建议 -Xms = -Xmx，避免运行中堆动态扩容（有停顿）。
         *
         * ⚠️ 注意：
         *    - totalMemory 是已申请（committed），可能小于 max。
         *    - 堆用满 total 会扩容到 max（可能停顿）。
         *    - 容器环境（Docker）需注意 -XX:+UseContainerSupport（JDK10+）正确识别 cgroup 限制。
         *
         * 💡 监控：生产用 JMX 暴露这些指标给 Prometheus/Grafana，
         *    或 Micrometer 自动采集。
         */


        // ==================== 练习2：GC 观察 ====================
        System.out.println("\n========== 练习2 ==========");
        long free1 = rt.freeMemory();
        byte[] big = new byte[10 * 1024 * 1024];
        long free2 = rt.freeMemory();
        big = null;
        System.gc();
        long free3 = rt.freeMemory();
        System.out.printf("创建前 %dMB, 创建后 %dMB, GC后 %dMB%n",
                free1/1024/1024, free2/1024/1024, free3/1024/1024);

        List<GarbageCollectorMXBean> gcs = ManagementFactory.getGarbageCollectorMXBeans();
        for (GarbageCollectorMXBean gc : gcs) {
            System.out.printf("GC[%s] 次数=%d 耗时=%dms%n",
                    gc.getName(), gc.getCollectionCount(), gc.getCollectionTime());
        }

        /*
         * 📚 GC 观察与统计：
         *
         * 1. freeMemory 变化：创建对象占用内存，GC 后回收（free 回升）。
         *    System.gc() 是建议，不保证立即回收（见 36 课）。
         *
         * 2. GarbageCollectorMXBean：
         *    getName：收集器名（如 "G1 Young Generation"、"G1 Old Generation"）。
         *    getCollectionCount：GC 次数。
         *    getCollectionTime：GC 累计耗时（ms）。
         *
         * 监控要点：
         *    - Full GC 频率/耗时：频繁或耗时长是问题信号。
         *    - Young/Old GC 比例：新生代 GC 频繁正常，老年代 GC 才需关注。
         *    - 吞吐量 = 应用时间 / 总时间（越高越好）。
         *
         * 命令行：
         *    jstat -gc <pid> 1s：每秒看各代使用、GC 次数。
         *    -Xlog:gc*（JDK9+）：GC 日志。
         *
         * ⚠️ 注意：
         *    - freeMemory 不精确（不含各代细节），用 MemoryPoolMXBean 看分代。
         *    - GC 次数从 JVM 启动累计，需对比增量。
         *
         * 💡 生产监控：GC 日志 + GCViewer/GCEasy 分析停顿、吞吐，
         *    关注 P99 停顿、Full GC 频率。
         *
         * 扩展：MemoryPoolMXBean 看分代使用
         *    for (MemoryPoolMXBean p : ManagementFactory.getMemoryPoolMXBeans())
         *        System.out.println(p.getName() + ": " + p.getUsage());
         *    能看到 Eden/Survivor/Old/Metaspace 各池。
         */


        // ==================== 练习3：JIT 预热 ====================
        System.out.println("\n========== 练习3 ==========");
        long t1 = timeCompute(1);
        long t2 = timeCompute(1000);
        long t3 = timeCompute(100000);
        System.out.printf("1次: %dns, 1000次: %dns, 100000次: %dns%n", t1, t2, t3);
        System.out.printf("每次平均: 1次=%.2fns, 100000次=%.2fns%n", (double)t1/1, (double)t3/100000);

        /*
         * 📚 JIT 预热：
         *
         * 现象：
         *    首次执行慢（解释执行字节码）。
         *    多次执行后变快（JIT 编译热点为机器码，直接执行机器码）。
         *
         * 原理：
         *    JVM 先解释执行（启动快），监测热点代码（调用次数超阈值 -XX:CompileThreshold）。
         *    热点由 JIT（C1/C2）编译成机器码缓存，后续直接执行机器码（快）。
         *    C1 快速编译，C2 深度优化（逃逸分析、内联）。
         *
         * 本例：
         *    1 次：解释执行，慢。
         *    1000 次：可能未达编译阈值，仍偏慢。
         *    100000 次：达阈值，JIT 编译，后续执行机器码，每次平均快很多。
         *
         * 为什么 JMH 要预热？
         *    benchmark 必须先预热（多次执行让 JIT 编译热点），
         *    再测量，否则测的是"解释执行"的慢速，不代表稳态性能。
         *    JMH 自动预热（warmupIterations），并处理：
         *    - JIT 编译（预热让热点被编译）
         *    - GC（避免测量时 GC 干扰）
         *    - 死代码消除（用 Blackhole 防止编译器优化掉计算）
         *
         * 手写 benchmark 误区：
         *    - 不预热：测解释执行慢速。
         *    - System.currentTimeMillis 精度差（用 nanoTime）。
         *    - JIT 死代码消除：未用结果可能被优化掉（要 Blackhole）。
         *    - GC 干扰：测量时 GC 停顿。
         *
         * 💡 微基准测试务必用 JMH，避免手写 benchmark 误区。
         *
         * 逃逸分析（JIT 优化）：
         *    JIT 分析对象是否逃逸方法，未逃逸的可：
         *    - 栈上分配（不进堆，免 GC）
         *    - 标量替换（对象拆成基本类型）
         *    - 锁消除（无竞争锁去掉）
         *    写不逃逸的局部对象有助于 JIT 优化。
         *
         * ⚠️ 注意：本例数值受机器、JVM 版本影响，且可能被 JIT 优化。
         *    精确测量用 JMH。
         *
         * 扩展：-XX:+PrintCompilation 看 JIT 编译日志（哪些方法被编译）。
         */


        // ==================== 练习4：线程栈分析 ====================
        System.out.println("\n========== 练习4 ==========");

        /*
         * 📚 jstack 与线程分析：
         *
         * jstack <pid>：打印所有线程的调用栈。
         *    用途：
         *    - 死锁检测：jstack 末尾会提示 "Found one Java-level deadlock"。
         *    - 卡住定位：看线程在等什么（WAITING/BLOCKED）。
         *    - CPU 飙高：找 RUNNABLE 线程看在执行什么。
         *
         * ThreadMXBean（JMX 编程式）：
         *    ThreadMXBean tb = ManagementFactory.getThreadMXBean();
         *    tb.findDeadlockedThreads()：找死锁（锁死锁）。
         *    tb.findMonitorDeadlockedThreads()：找 monitor 死锁。
         *    tb.getThreadInfo(ids)：线程栈和状态。
         *
         * CPU 飙高排查（jstack）：
         *    1. top 找占 CPU 高的 Java 进程 PID。
         *    2. top -Hp <PID> 找该进程内占 CPU 高的线程 TID。
         *    3. printf "%x\n" <TID> 转十六进制（jstack 线程 ID 是十六进制 nid）。
         *    4. jstack <PID> | grep <十六进制TID> -A 30 找该线程栈。
         *    5. 看栈定位代码（死循环、频繁计算等）。
         *
         * 常见 CPU 飙高原因：
         *    - 死循环/低效算法
         *    - 频繁 Full GC（GC 线程占 CPU）
         *    - 锁竞争（线程自旋等锁）
         *    - 序列化/正则等 CPU 密集
         *
         * ⚠️ jstack 是某一瞬间快照，CPU 飙高建议多次 jstack（如每秒一次，连续几次），
         *    看哪个线程反复出现在 RUNNABLE 状态（真正吃 CPU 的）。
         *
         * 💡 Arthas 更强大：thread -n 3 直接看 CPU 最高的3个线程及栈。
         *    生产环境用 Arthas 在线诊断，比 jstack 方便。
         *
         * 扩展：线程状态见 23 课（NEW/RUNNABLE/BLOCKED/WAITING/TIMED_WAITING/TERMINATED）。
         */


        // ==================== 练习5：堆转储 ====================
        System.out.println("\n========== 练习5 ==========");

        /*
         * 📚 堆转储与内存泄漏排查：
         *
         * 生成堆转储（.hprof）：
         *    1. 手动：jmap -dump:format=b,file=heap.hprof <PID>
         *       或 jcmd <PID> GC.heap_dump heap.hprof
         *    2. 自动：-XX:+HeapDumpOnOutOfMemoryError
         *       -XX:HeapDumpPath=/tmp/heap.hprof
         *       OOM 时自动生成转储（生产必加）。
         *
         * MAT（Eclipse Memory Analyzer）分析：
         *    - 概览：堆大小、对象数、类数。
         *    - 支配树（Dominator Tree）：哪些对象"支配"最多内存。
         *    - 泄漏嫌疑（Leak Suspects）：自动报告疑似泄漏。
         *    - GC Roots 路径：某对象为什么没被回收（被谁引用）。
         *
         * 什么现象提示内存泄漏？
         *    1. 内存持续增长，GC 后不回落。
         *    2. Full GC 越来越频繁，停顿越来越长。
         *    3. 最终 OOM。
         *    4. jstat -gc 看老年代持续增长不降。
         *
         * 排查步骤：
         *    1. 监控发现内存异常增长。
         *    2. jmap 生成堆转储（或 OOM 自动转储）。
         *    3. MAT 打开 .hprof。
         *    4. 看 Leak Suspects 报告 + 支配树找大对象。
         *    5. 找 GC Roots 路径，定位是谁持有大对象（泄漏源）。
         *    6. 修复（清理集合/注销监听器/用弱引用/限制缓存）。
         *
         * 常见泄漏源（见 35/36 课）：
         *    - static 集合持有对象
         *    - 未关闭资源（流/连接）
         *    - 监听器/回调未注销
         *    - ThreadLocal 未 remove
         *    - 缓存无淘汰策略
         *
         * ⚠️ 注意：
         *    - 堆转储是完整堆快照，文件大（与堆同量级），注意磁盘空间。
         *    - 生成转储时 STW（暂停应用），生产避开高峰或用在线工具。
         *    - 转储含对象数据，注意敏感信息。
         *
         * 💡 预防：
         *    - 生产加 -XX:+HeapDumpOnOutOfMemoryError。
         *    - 监控内存曲线，设置告警（如老年代 > 80%）。
         *    - 压测发现泄漏（长时间运行观察内存）。
         *
         * 扩展：在线分析工具（不用下载大文件）
         *    Arthas：dashboard 看实时，heapdump 生成转储。
         *    在线 MAT 或 jprofiler 远程连接。
         */


        // ==================== 练习6：综合 - 性能排查 ====================
        System.out.println("\n========== 练习6 ==========");

        /*
         * 📚 综合：性能问题排查
         *
         * 场景：应用 CPU 飙高 + 内存增长
         *
         * 排查步骤（CPU 问题）：
         *    1. top：找占 CPU 高的进程 PID。
         *    2. top -Hp <PID>：找进程内高 CPU 线程 TID。
         *    3. printf "%x\n" <TID>：转十六进制。
         *    4. jstack <PID> | grep <hex> -A 30：定位线程栈。
         *    5. 看栈定位代码（死循环/频繁计算/GC 线程）。
         *
         * 排查步骤（内存问题）：
         *    1. jstat -gc <PID> 1s：看堆各代增长趋势。
         *    2. 老年代持续增长不降 → 泄漏可能。
         *    3. jmap -dump 生成转储。
         *    4. MAT 分析找大对象/泄漏源。
         *
         * 如何区分 CPU 问题 vs 内存问题？
         *    CPU 飙高但内存稳定 → CPU 问题（死循环、锁竞争、频繁 GC）。
         *       top 看 CPU、jstack 看线程。
         *    内存持续增长但 CPU 不高 → 内存问题（泄漏）。
         *       jstat 看堆、jmap 转储分析。
         *    两者都高 → 可能频繁 GC（内存不足导致 GC 占 CPU）。
         *       先查内存（加堆或修泄漏），GC 降了 CPU 也降。
         *
         * 频繁 GC 导致 CPU 飙高：
         *    堆不足 → 频繁 GC → GC 线程占 CPU → 应用 CPU 高。
         *    jstat 看 GC 频率/耗时，jstack 看 GC 线程。
         *    解法：加堆、换收集器、修泄漏。
         *
         * 调优原则：
         *    1. 先测量再优化（用工具定位瓶颈）。
         *    2. 优先应用层（算法/数据结构），再 JVM 调参。
         *    3. 改一个参数测一次。
         *    4. 监控 + 告警。
         *
         * 工具速查：
         *    - CPU：top/top -Hp/jstack/Arthas thread
         *    - 内存：jstat -gc/jmap/MAT
         *    - GC：-Xlog:gc* 与 GCViewer
         *    - 综合：Arthas（dashboard/thread/trace/watch）
         *    - 微基准：JMH
         *
         * 💡 性能优化是系统工程：
         *    - 定位瓶颈（CPU/内存/IO/网络/锁）
         *    - 针对性优化
         *    - 验证效果（前后对比测量）
         *    别盲目调参，用数据驱动。
         *
         * 扩展：分布式追踪
         *    微服务性能问题用 SkyWalking/Pinpoint/Zipkin 追踪调用链，
         *    定位慢接口、跨服务瓶颈。
         */

        System.out.println("\n✅ 所有答案与讲解完成！");
    }

    static long timeCompute(int iterations) {
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < iterations; i++) {
            sum += i * i;   // CPU 计算
        }
        long elapsed = System.nanoTime() - start;
        // 防止 JIT 死代码消除（用 sum）
        if (sum == Long.MIN_VALUE) System.out.println("never");
        return elapsed;
    }
}
